package com.adrian.cityservice.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class CityServiceException extends RuntimeException {

    private final HttpStatus status;

    public CityServiceException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    protected CityServiceException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }
}
