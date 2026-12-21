package com.adrian.infoservice.exception;

import org.springframework.http.HttpStatus;

public class WikipediaUnavailableException extends InfoServiceException {

    private static final String MESSAGE = "Wikipedia is temporarily unavailable";

    public WikipediaUnavailableException(Throwable cause) {
        super(HttpStatus.SERVICE_UNAVAILABLE, MESSAGE, cause);
    }
}
