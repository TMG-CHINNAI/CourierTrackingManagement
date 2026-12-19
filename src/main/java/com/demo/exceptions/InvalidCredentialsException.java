package com.demo.exceptions;

public class InvalidCredentialsException extends CourierException {
  private static final long serialVersionUID = 1L;

  public InvalidCredentialsException(String message) {
    super(message);
  }
}
