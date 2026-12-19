package com.demo.dao;

import com.demo.model.*;
import java.sql.SQLException;
import java.util.List;

public interface ShipmentDao {
  List<Shipment> list(String q, Integer customerId) throws SQLException;

  Shipment find(int id) throws SQLException;

  List<TrackingEvent> history(int id) throws SQLException;

  void create(Shipment s, int actor, String note) throws SQLException;

  boolean update(Shipment s, int actor, String note) throws SQLException;

  boolean delete(int id, int version) throws SQLException;
}
