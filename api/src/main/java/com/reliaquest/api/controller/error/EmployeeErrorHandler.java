package com.reliaquest.api.controller.error;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;

@RestControllerAdvice
public class EmployeeErrorHandler {

    @ExceptionHandler(HttpClientErrorException.TooManyRequests.class)
    public ResponseEntity<String> handleRateLimitError(HttpClientErrorException exception) {
        return new ResponseEntity<>("Downstream service has reached its request limit.", HttpStatus.TOO_MANY_REQUESTS);
    }

    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    public ResponseEntity<String> handleNotFoundError(HttpClientErrorException exception) {
        return new ResponseEntity<>("Employee not found.", HttpStatus.NOT_FOUND);
    }
}
