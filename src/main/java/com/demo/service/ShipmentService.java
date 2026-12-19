package com.demo.service;

import com.demo.exceptions.CourierException;
import com.demo.model.*;
import java.util.List;

public interface ShipmentService {
  List<Shipment> list(String q, Integer owner) throws CourierException;

  Shipment get(int id, Integer owner) throws CourierException;

  List<TrackingEvent> history(int id, Integer owner) throws CourierException;

  void save(Shipment s, boolean edit, int actor, String note) throws CourierException;

  void delete(int id, int version) throws CourierException;
}
