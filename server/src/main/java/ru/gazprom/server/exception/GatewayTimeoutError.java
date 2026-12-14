package ru.gazprom.server.exception;

import org.springframework.http.HttpStatus;

public class GatewayTimeoutError extends ValidationError{
    public GatewayTimeoutError() {
        super("Ответ от stock-service не получен вовремя", HttpStatus.GATEWAY_TIMEOUT);
    }
}
