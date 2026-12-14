package ru.gazprom.server.jms;

import ru.gazprom.server.dto.StockRequest;

public interface StockCommandPublisher {
    void createStock(StockRequest request, String user);
}
