package com.adrian.weatherservice.exception;

import org.springframework.http.HttpStatus;

public class WeatherUnavailableException extends WeatherServiceException {

    private static final String MESSAGE = "Weather service is temporarily unavailable";

    public WeatherUnavailableException(Throwable cause) {
        super(HttpStatus.SERVICE_UNAVAILABLE, MESSAGE, cause);
    }
}
