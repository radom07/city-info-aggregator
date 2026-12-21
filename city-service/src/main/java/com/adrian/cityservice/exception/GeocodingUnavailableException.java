package com.adrian.cityservice.exception;

import org.springframework.http.HttpStatus;

public class GeocodingUnavailableException extends CityServiceException {

    private static final String MESSAGE = "Geocoding service is temporarily unavailable";

    public GeocodingUnavailableException(Throwable cause) {
        super(HttpStatus.SERVICE_UNAVAILABLE, MESSAGE, cause);
    }
}
