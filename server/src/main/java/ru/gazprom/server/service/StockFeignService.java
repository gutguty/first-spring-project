package ru.gazprom.server.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.gazprom.server.clients.StockClient;
import ru.gazprom.server.dto.StockDTO;
import ru.gazprom.server.exception.Response;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StockFeignService {
    private final StockClient stockClient;

    public Response<List<StockDTO>> getAllStocks() {
        return stockClient.getAllStocks();
    }
}
