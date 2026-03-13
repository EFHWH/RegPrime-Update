package com.bayer.cp.agronomicprescription.controllers.rest.exceptions;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class RestExceptionHandler {
    
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @ExceptionHandler({ MethodArgumentTypeMismatchException.class, TypeMismatchException.class })
    public ResponseEntity<ApiError> handleException(MethodArgumentTypeMismatchException e) {
        String error = e.getName() + " should be of type " + e.getRequiredType().getName();
        logger.info("Invalid data type for query param in GET Request {}", error);
        ApiError ApiError = new ApiError(HttpStatus.BAD_REQUEST, e.getLocalizedMessage(), error);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiError);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleException(Exception e) throws IOException {
        ApiError ApiError = new ApiError(HttpStatus.INTERNAL_SERVER_ERROR, e.getLocalizedMessage(), e.getMessage());
        logger.error("An Exception occured", ApiError, e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiError);
    }
}
