package ru.gazprom.server.exception;

import org.springframework.http.HttpStatus;

public class BadGatewayError extends  ValidationError {
    public BadGatewayError(String message) {
        super("Не удалось получить " + message, HttpStatus.BAD_GATEWAY);
    }
}
