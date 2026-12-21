package com.adrian.gatewayservice.exception;

import org.springframework.http.HttpStatus;

public class CityNotFoundException extends GatewayException {

    private static final String MESSAGE = "City not found";

    public CityNotFoundException() {
        super(HttpStatus.NOT_FOUND, MESSAGE);
    }
}
