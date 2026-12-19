package com.demo.model;

import java.sql.Timestamp;

public class TrackingEvent {
  private final String status, location, note;
  private final Timestamp createdAt;

  public TrackingEvent(String s, String l, String n, Timestamp t) {
    status = s;
    location = l;
    note = n;
    createdAt = t;
  }

  public String getStatus() {
    return status;
  }

  public String getLocation() {
    return location;
  }

  public String getNote() {
    return note;
  }

  public Timestamp getCreatedAt() {
    return createdAt;
  }
}
