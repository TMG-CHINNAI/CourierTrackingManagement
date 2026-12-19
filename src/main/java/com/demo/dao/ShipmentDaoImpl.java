package com.demo.dao;

import com.demo.model.*;
import com.demo.util.DBConnection;
import java.sql.*;
import java.util.*;

/** Each shipment change and its tracking event commit together. */
public class ShipmentDaoImpl implements ShipmentDao {
  private Shipment map(ResultSet r) throws SQLException {
    Shipment s = new Shipment();
    s.setId(r.getInt("id"));
    s.setCustomerId(r.getInt("customer_id"));
    s.setVersion(r.getInt("version"));
    s.setTrackingNumber(r.getString("tracking_number"));
    s.setSenderName(r.getString("sender_name"));
    s.setSenderPhone(r.getString("sender_phone"));
    s.setSenderAddress(r.getString("sender_address"));
    s.setReceiverName(r.getString("receiver_name"));
    s.setReceiverPhone(r.getString("receiver_phone"));
    s.setReceiverAddress(r.getString("receiver_address"));
    s.setWeight(r.getBigDecimal("weight"));
    s.setCharge(r.getBigDecimal("charge"));
    s.setStatus(r.getString("status"));
    s.setCurrentLocation(r.getString("current_location"));
    s.setExpectedDate(r.getDate("expected_date").toLocalDate());
    s.setCreatedAt(r.getTimestamp("created_at"));
    return s;
  }

  public List<Shipment> list(String q, Integer user) throws SQLException {
    String sql =
        "SELECT * FROM shipments WHERE (?='' OR LOCATE(LOWER(?),LOWER(tracking_number))>0 OR"
            + " LOCATE(LOWER(?),LOWER(receiver_name))>0)"
            + (user == null ? "" : " AND customer_id=?")
            + " ORDER BY id DESC";
    try (Connection c = DBConnection.getConnection();
        PreparedStatement p = c.prepareStatement(sql)) {
      p.setString(1, q);
      p.setString(2, q);
      p.setString(3, q);
      if (user != null) p.setInt(4, user);
      try (ResultSet r = p.executeQuery()) {
        List<Shipment> a = new ArrayList<>();
        while (r.next()) a.add(map(r));
        return a;
      }
    }
  }

  public Shipment find(int id) throws SQLException {
    try (Connection c = DBConnection.getConnection();
        PreparedStatement p = c.prepareStatement("SELECT * FROM shipments WHERE id=?")) {
      p.setInt(1, id);
      try (ResultSet r = p.executeQuery()) {
        return r.next() ? map(r) : null;
      }
    }
  }

  public List<TrackingEvent> history(int id) throws SQLException {
    try (Connection c = DBConnection.getConnection();
        PreparedStatement p =
            c.prepareStatement(
                "SELECT * FROM tracking_events WHERE shipment_id=? ORDER BY id DESC")) {
      p.setInt(1, id);
      try (ResultSet r = p.executeQuery()) {
        List<TrackingEvent> a = new ArrayList<>();
        while (r.next())
          a.add(
              new TrackingEvent(
                  r.getString("status"),
                  r.getString("location"),
                  r.getString("note"),
                  r.getTimestamp("created_at")));
        return a;
      }
    }
  }

  private int bind(PreparedStatement p, Shipment s) throws SQLException {
    int i = 1;
    p.setInt(i++, s.getCustomerId());
    p.setString(i++, s.getSenderName());
    p.setString(i++, s.getSenderPhone());
    p.setString(i++, s.getSenderAddress());
    p.setString(i++, s.getReceiverName());
    p.setString(i++, s.getReceiverPhone());
    p.setString(i++, s.getReceiverAddress());
    p.setBigDecimal(i++, s.getWeight());
    p.setBigDecimal(i++, s.getCharge());
    p.setString(i++, s.getStatus());
    p.setString(i++, s.getCurrentLocation());
    p.setDate(i++, java.sql.Date.valueOf(s.getExpectedDate()));
    return i;
  }

  private void event(Connection c, Shipment s, int actor, String note) throws SQLException {
    try (PreparedStatement p =
        c.prepareStatement(
            "INSERT INTO tracking_events(shipment_id,status,location,note,updated_by)"
                + " VALUES(?,?,?,?,?)")) {
      p.setInt(1, s.getId());
      p.setString(2, s.getStatus());
      p.setString(3, s.getCurrentLocation());
      p.setString(4, note);
      p.setInt(5, actor);
      p.executeUpdate();
    }
  }

  public void create(Shipment s, int actor, String note) throws SQLException {
    try (Connection c = DBConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        String sql =
            "INSERT INTO"
                + " shipments(customer_id,sender_name,sender_phone,sender_address,receiver_name,receiver_phone,receiver_address,weight,charge,status,current_location,expected_date,tracking_number)"
                + " VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
          int i = bind(p, s);
          p.setString(i, s.getTrackingNumber());
          p.executeUpdate();
          try (ResultSet r = p.getGeneratedKeys()) {
            if (!r.next()) throw new SQLException("Missing generated ID");
            s.setId(r.getInt(1));
          }
        }
        event(c, s, actor, note);
        c.commit();
      } catch (SQLException e) {
        c.rollback();
        throw e;
      }
    }
  }

  public boolean update(Shipment s, int actor, String note) throws SQLException {
    try (Connection c = DBConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        String sql =
            "UPDATE shipments SET"
                + " customer_id=?,sender_name=?,sender_phone=?,sender_address=?,receiver_name=?,receiver_phone=?,receiver_address=?,weight=?,charge=?,status=?,current_location=?,expected_date=?,version=version+1"
                + " WHERE id=? AND version=?";
        try (PreparedStatement p = c.prepareStatement(sql)) {
          int i = bind(p, s);
          p.setInt(i++, s.getId());
          p.setInt(i, s.getVersion());
          if (p.executeUpdate() != 1) {
            c.rollback();
            return false;
          }
        }
        event(c, s, actor, note);
        c.commit();
        return true;
      } catch (SQLException e) {
        c.rollback();
        throw e;
      }
    }
  }

  public boolean delete(int id, int version) throws SQLException {
    try (Connection c = DBConnection.getConnection();
        PreparedStatement p =
            c.prepareStatement("DELETE FROM shipments WHERE id=? AND version=?")) {
      p.setInt(1, id);
      p.setInt(2, version);
      return p.executeUpdate() == 1;
    }
  }
}
