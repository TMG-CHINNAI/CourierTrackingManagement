package com.demo.model;

public class Shipment {
  private int id;

  public int getId() {
    return id;
  }

  public void setId(int value) {
    id = value;
  }

  private int customerId;

  public int getCustomerId() {
    return customerId;
  }

  public void setCustomerId(int value) {
    customerId = value;
  }

  private int version;

  public int getVersion() {
    return version;
  }

  public void setVersion(int value) {
    version = value;
  }

  private String trackingNumber;

  public String getTrackingNumber() {
    return trackingNumber;
  }

  public void setTrackingNumber(String value) {
    trackingNumber = value;
  }

  private String senderName;

  public String getSenderName() {
    return senderName;
  }

  public void setSenderName(String value) {
    senderName = value;
  }

  private String senderPhone;

  public String getSenderPhone() {
    return senderPhone;
  }

  public void setSenderPhone(String value) {
    senderPhone = value;
  }

  private String senderAddress;

  public String getSenderAddress() {
    return senderAddress;
  }

  public void setSenderAddress(String value) {
    senderAddress = value;
  }

  private String receiverName;

  public String getReceiverName() {
    return receiverName;
  }

  public void setReceiverName(String value) {
    receiverName = value;
  }

  private String receiverPhone;

  public String getReceiverPhone() {
    return receiverPhone;
  }

  public void setReceiverPhone(String value) {
    receiverPhone = value;
  }

  private String receiverAddress;

  public String getReceiverAddress() {
    return receiverAddress;
  }

  public void setReceiverAddress(String value) {
    receiverAddress = value;
  }

  private String status;

  public String getStatus() {
    return status;
  }

  public void setStatus(String value) {
    status = value;
  }

  private String currentLocation;

  public String getCurrentLocation() {
    return currentLocation;
  }

  public void setCurrentLocation(String value) {
    currentLocation = value;
  }

  private java.math.BigDecimal weight;

  public java.math.BigDecimal getWeight() {
    return weight;
  }

  public void setWeight(java.math.BigDecimal value) {
    weight = value;
  }

  private java.math.BigDecimal charge;

  public java.math.BigDecimal getCharge() {
    return charge;
  }

  public void setCharge(java.math.BigDecimal value) {
    charge = value;
  }

  private java.time.LocalDate expectedDate;

  public java.time.LocalDate getExpectedDate() {
    return expectedDate;
  }

  public void setExpectedDate(java.time.LocalDate value) {
    expectedDate = value;
  }

  private java.sql.Timestamp createdAt;

  public java.sql.Timestamp getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(java.sql.Timestamp value) {
    createdAt = value;
  }
}
