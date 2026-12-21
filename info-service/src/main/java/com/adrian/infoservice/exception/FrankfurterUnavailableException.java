package com.adrian.infoservice.exception;

import org.springframework.http.HttpStatus;

public class FrankfurterUnavailableException extends InfoServiceException {

    private static final String MESSAGE = "Frankfurter is temporarily unavailable";

    public FrankfurterUnavailableException(Throwable cause) {
        super(HttpStatus.SERVICE_UNAVAILABLE, MESSAGE, cause);
    }
}
