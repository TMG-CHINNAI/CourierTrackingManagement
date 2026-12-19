package com.demo.exceptions;

public class CourierException extends Exception {
  private static final long serialVersionUID = 1L;

  public CourierException(String message) {
    super(message);
  }

  public CourierException(String message, Throwable cause) {
    super(message, cause);
  }
}
