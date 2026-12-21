package com.adrian.infoservice.exception;

import org.springframework.http.HttpStatus;

public class UnsupportedLanguageException extends InfoServiceException {

    private static final String MESSAGE = "Unsupported lang: %s";

    public UnsupportedLanguageException(String lang) {
        super(HttpStatus.BAD_REQUEST, MESSAGE.formatted(lang));
    }
}
