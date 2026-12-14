package ru.gazprom.server.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import ru.gazprom.server.dto.StockDTO;
import ru.gazprom.server.dto.StockRequest;
import ru.gazprom.server.exception.Response;
import ru.gazprom.server.jms.StockCommandPublisher;
import ru.gazprom.server.jms.StockJmsClient;


import static ru.gazprom.server.utils.ResponseUtils.responseSuccess;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Profile({
        "jms-template",
        "jms-context",
        "jms-classic",
        "jms-client"
})
public class StockJmsController {

    private final StockCommandPublisher publisher;
    private final StockJmsClient stockJmsClient;

    @PostMapping("/jms/cards/{id}/stock")
    public Response<Void> create(@PathVariable Long id, @RequestBody StockRequest request, @RequestHeader("User-Auth") String user) {
        request.setCardId(id);
        publisher.createStock(request, user);
        return responseSuccess("create stock jms", null);
    }

    @GetMapping("/jms/cards/{id}/stock")
    public Response<StockDTO> getStockByCardIdJms(
            @PathVariable Long id,
            @RequestHeader("User-Auth") String user
    ) {
        return stockJmsClient.requestStock(id, user);
    }
}
