package ru.gazprom.server.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import ru.gazprom.server.dto.StockDTO;
import ru.gazprom.server.dto.StockRequest;
import ru.gazprom.server.exception.Response;
import ru.gazprom.server.jms.StockJmsClient;
import ru.gazprom.server.service.StockFeignService;
import ru.gazprom.server.service.StockService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class StockController {

    private final StockService stockService;
    private final StockFeignService stockFeignService;

    @GetMapping("/feign/cards/stocks")
    public Response<List<StockDTO>> getAllStocks() {
        return stockFeignService.getAllStocks();
    }

    @GetMapping("/cards/{id}/stock")
    public Mono<Response<StockDTO>> getCardByCardId(@PathVariable Long id, @RequestHeader("User-Auth") String user) {
        return stockService.getStockByCardId(id, user);
    }

    @PostMapping("/cards/{id}/stock")
    public Mono<Response<StockDTO>> createCardById(@PathVariable Long id, @RequestHeader("User-Auth") String user, @RequestBody StockRequest request) {
        request.setCardId(id);
        return stockService.createStockById(request, user);
    }

    @GetMapping("/cards/stocks")
    public Mono<List<StockDTO>> getStocks(@RequestParam List<Long> ids) {
        return stockService.getStocksByCardIds(ids);
    }
}