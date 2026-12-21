package com.adrian.cityservice.exception;

import org.springframework.http.HttpStatus;

public class CityNotFoundException extends CityServiceException {

    private static final String MESSAGE = "City \"%s\" not found";
    private static final String GEOCODING_MESSAGE = "City not found";

    public CityNotFoundException(String query) {
        super(HttpStatus.NOT_FOUND, MESSAGE.formatted(query));
    }

    public CityNotFoundException() {
        super(HttpStatus.NOT_FOUND, GEOCODING_MESSAGE);
    }
}
