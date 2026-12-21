package com.adrian.infoservice.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public abstract class InfoServiceException extends RuntimeException {

    private final HttpStatus status;

    public InfoServiceException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    protected InfoServiceException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }
}
