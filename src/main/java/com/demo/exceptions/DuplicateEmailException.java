package com.demo.exceptions;

public class DuplicateEmailException extends CourierException {
  private static final long serialVersionUID = 1L;

  public DuplicateEmailException(String message) {
    super(message);
  }
}
