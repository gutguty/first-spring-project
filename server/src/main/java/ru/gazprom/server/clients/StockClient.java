package ru.gazprom.server.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import ru.gazprom.server.dto.StockDTO;
import ru.gazprom.server.exception.Response;

import java.util.List;

@FeignClient(name = "stock-service")
public interface StockClient {

    @GetMapping("/api/stock")
    Response<List<StockDTO>> getAllStocks();
}
