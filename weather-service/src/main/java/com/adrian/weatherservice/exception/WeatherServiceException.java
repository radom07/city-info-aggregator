package com.adrian.weatherservice.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public abstract class WeatherServiceException extends RuntimeException {

    private final HttpStatus status;

    public WeatherServiceException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    protected WeatherServiceException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }
}
