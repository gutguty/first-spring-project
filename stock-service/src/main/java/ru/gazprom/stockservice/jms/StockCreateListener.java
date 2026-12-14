package ru.gazprom.stockservice.jms;

import jakarta.jms.JMSException;
import jakarta.jms.TextMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import ru.gazprom.stockservice.exception.Response;
import ru.gazprom.stockservice.model.Stock;
import ru.gazprom.stockservice.service.StockService;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class StockCreateListener {
    private final ObjectMapper objectMapper;
    private final StockService stockService;

    @JmsListener(destination = "${app.jms.stock-create-queue}")
    public void handle(TextMessage message) throws JMSException {
      
        Stock stock = objectMapper.readValue(
                message.getText(),
                Stock.class
        );

        String user = message.getStringProperty("user");
        Response<Stock> result = stockService.createStockById(stock, user);

        if (!result.isSuccess()) {
            log.info("Создание остатка отклонено {}",result.getListErrors());
            return;
        }

        log.info("Остаток создан");
    }
}
