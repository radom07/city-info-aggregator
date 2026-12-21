package com.adrian.infoservice.exception;

import com.adrian.infoservice.dto.ErrorDto;
import feign.FeignException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(InfoServiceException.class)
    public ErrorDto handleInfoServiceException(InfoServiceException e, HttpServletRequest request, HttpServletResponse response) {
        log.warn("Request {} failed with status {}: {}", request.getRequestURI(), e.getStatus().value(), e.getMessage());
        response.setStatus(e.getStatus().value());
        return ErrorDto.of(e.getStatus(), e.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(FeignException.class)
    public ErrorDto handleFeignException(FeignException e, HttpServletRequest request, HttpServletResponse response) {
        HttpStatus status = HttpStatus.resolve(e.status());
        if (status == null) {
            status = HttpStatus.BAD_GATEWAY;
        }
        log.error("External API error on request {} with status {}: {}", request.getRequestURI(), status.value(), e.getMessage(), e);
        response.setStatus(status.value());
        return ErrorDto.of(status, "Error while communicating with external API", request.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorDto handleUnknownError(Exception e, HttpServletRequest request) {
        log.error("Unexpected error on {}", request.getRequestURI(), e);
        return ErrorDto.of(HttpStatus.INTERNAL_SERVER_ERROR, "Unknown error", request.getRequestURI());
    }
}
