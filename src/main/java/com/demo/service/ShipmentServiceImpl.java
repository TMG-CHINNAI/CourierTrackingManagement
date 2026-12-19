package com.demo.service;

import com.demo.dao.*;
import com.demo.exceptions.CourierException;
import com.demo.model.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class ShipmentServiceImpl implements ShipmentService {
  public static final List<String> STATUSES =
      List.of("Booked", "Picked up", "In transit", "Out for delivery", "Delivered", "Cancelled");
  private final ShipmentDao dao = new ShipmentDaoImpl();

  public List<Shipment> list(String q, Integer owner) throws CourierException {
    try {
      return dao.list(q == null ? "" : q.trim(), owner);
    } catch (SQLException e) {
      throw failure(e);
    }
  }

  public Shipment get(int id, Integer owner) throws CourierException {
    try {
      Shipment s = dao.find(id);
      if (s == null || (owner != null && s.getCustomerId() != owner))
        throw new NoSuchElementException("Shipment not found.");
      return s;
    } catch (SQLException e) {
      throw failure(e);
    }
  }

  public List<TrackingEvent> history(int id, Integer owner) throws CourierException {
    get(id, owner);
    try {
      return dao.history(id);
    } catch (SQLException e) {
      throw failure(e);
    }
  }

  public static String required(String s, int max, String field) {
    if (s == null || s.isBlank() || s.trim().length() > max)
      throw new IllegalArgumentException(field + " is required (maximum " + max + " characters).");
    return s.trim();
  }

  private static String phone(String s) {
    s = required(s, 10, "Phone");
    if (!s.matches("[0-9]{10}")) throw new IllegalArgumentException("Phone must have 10 digits.");
    return s;
  }

  public void save(Shipment s, boolean edit, int actor, String note) throws CourierException {
    s.setSenderName(required(s.getSenderName(), 100, "Sender name"));
    s.setReceiverName(required(s.getReceiverName(), 100, "Receiver name"));
    s.setSenderPhone(phone(s.getSenderPhone()));
    s.setReceiverPhone(phone(s.getReceiverPhone()));
    s.setSenderAddress(required(s.getSenderAddress(), 300, "Sender address"));
    s.setReceiverAddress(required(s.getReceiverAddress(), 300, "Receiver address"));
    s.setCurrentLocation(required(s.getCurrentLocation(), 120, "Current location"));
    if (s.getWeight() == null
        || s.getWeight().compareTo(new BigDecimal("0.01")) < 0
        || s.getWeight().compareTo(new BigDecimal("1000")) > 0
        || s.getWeight().stripTrailingZeros().scale() > 2)
      throw new IllegalArgumentException(
          "Weight must be 0.01 to 1000 kg, with at most two decimal places.");
    if (s.getCharge() == null
        || s.getCharge().signum() < 0
        || s.getCharge().compareTo(new BigDecimal("999999.99")) > 0
        || s.getCharge().stripTrailingZeros().scale() > 2)
      throw new IllegalArgumentException(
          "Charge must be 0 to 999999.99, with at most two decimal places.");
    if (s.getExpectedDate() == null
        || s.getExpectedDate().getYear() < 1000
        || s.getExpectedDate().getYear() > 9999
        || (!edit && s.getExpectedDate().isBefore(LocalDate.now())))
      throw new IllegalArgumentException(
          "Choose a valid delivery date, today or later for new bookings.");
    if (!STATUSES.contains(s.getStatus()))
      throw new IllegalArgumentException("Invalid shipment status.");
    note = required(note, 300, "Tracking note");
    try {
      User u = new UserDaoImpl().getUserById(s.getCustomerId());
      if (u == null || !"USER".equals(u.getRole()))
        throw new IllegalArgumentException("Select a registered customer.");
      if (edit) {
        Shipment old = get(s.getId(), null);
        int from = STATUSES.indexOf(old.getStatus()), to = STATUSES.indexOf(s.getStatus());
        if ((from >= 4 && from != to) || (from < 4 && to < from))
          throw new IllegalArgumentException(
              "Status cannot move backwards or change after delivery/cancellation.");
        if (!dao.update(s, actor, note))
          throw new ConcurrentModificationException("This shipment changed. Reload before saving.");
      } else {
        if (!"Booked".equals(s.getStatus()))
          throw new IllegalArgumentException("New shipments must start as Booked.");
        s.setTrackingNumber(
            "CT-" + UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT));
        dao.create(s, actor, note);
      }
    } catch (SQLException e) {
      throw failure(e);
    }
  }

  public void delete(int id, int version) throws CourierException {
    try {
      if (!dao.delete(id, version))
        throw new ConcurrentModificationException(
            "Shipment changed or was deleted. Reload the list.");
    } catch (SQLException e) {
      throw failure(e);
    }
  }

  private CourierException failure(SQLException e) {
    return new CourierException(
        "Unable to complete the request. Check the database connection.", e);
  }
}
