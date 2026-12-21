package com.adrian.infoservice.exception;

import org.springframework.http.HttpStatus;

public class CurrencyNotSupportedException extends InfoServiceException {

  private static final String MESSAGE = "Currency is not supported by Frankfurter";

  public CurrencyNotSupportedException() {
    super(HttpStatus.NOT_FOUND, MESSAGE);
  }
}
