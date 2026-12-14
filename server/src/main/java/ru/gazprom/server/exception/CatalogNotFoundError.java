package ru.gazprom.server.exception;

import org.springframework.http.HttpStatus;

public class CatalogNotFoundError extends ValidationError {
    public CatalogNotFoundError(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}