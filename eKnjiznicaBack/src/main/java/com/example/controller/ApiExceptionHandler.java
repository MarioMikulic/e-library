package com.example.controller;

import com.example.exception.ResursNijePronadenException;
import com.example.exception.SukobStanjaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.charset.StandardCharsets;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final MediaType TEXT_PLAIN_UTF8 = new MediaType(MediaType.TEXT_PLAIN, StandardCharsets.UTF_8);

    @ExceptionHandler(SukobStanjaException.class)
    public ResponseEntity<String> handleConflict(SukobStanjaException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).contentType(TEXT_PLAIN_UTF8).body(exception.getMessage());
    }

    @ExceptionHandler(ResursNijePronadenException.class)
    public ResponseEntity<String> handleNotFound(ResursNijePronadenException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).contentType(TEXT_PLAIN_UTF8).body(exception.getMessage());
    }
}
