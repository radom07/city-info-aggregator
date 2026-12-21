package com.adrian.gatewayservice.exception;

import org.springframework.http.HttpStatus;

public class CityServiceUnavailableException extends GatewayException {

    private static final String MESSAGE = "City service is temporarily unavailable";

    public CityServiceUnavailableException(Throwable cause) {
        super(HttpStatus.SERVICE_UNAVAILABLE, MESSAGE, cause);
    }
}
