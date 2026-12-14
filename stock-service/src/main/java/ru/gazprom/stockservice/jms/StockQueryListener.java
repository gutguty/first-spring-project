package ru.gazprom.stockservice.jms;

import jakarta.jms.JMSException;
import jakarta.jms.TextMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;
import org.w3c.dom.Text;
import ru.gazprom.stockservice.dto.StockByCardId;
import ru.gazprom.stockservice.exception.Response;
import ru.gazprom.stockservice.model.Stock;
import ru.gazprom.stockservice.service.StockService;
import tools.jackson.databind.ObjectMapper;

@Component
public class StockQueryListener {
    private final StockService stockService;
    private final ObjectMapper objectMapper;
    private final JmsTemplate jmsTemplate;
    private final String responseQueue;

    public StockQueryListener(
            StockService stockService,
            ObjectMapper objectMapper,
            JmsTemplate jmsTemplate,
            @Value("${app.jms.stock-query.response-queue}") String responseQueue
    ) {
        this.stockService = stockService;
        this.objectMapper = objectMapper;
        this.jmsTemplate = jmsTemplate;
        this.responseQueue = responseQueue;
    }

    @JmsListener(destination = "${app.jms.stock-query.request-queue}")
    public void handle(TextMessage message) throws JMSException {
        StockByCardId request = objectMapper.readValue(message.getText(), StockByCardId.class);
        String user = message.getStringProperty("user");
        String requestId = message.getJMSCorrelationID();
        Response<Stock> result = stockService.getStockByCardId(request.getCardId(), user);
        String json = objectMapper.writeValueAsString(result);

        jmsTemplate.send(responseQueue, session -> {
            TextMessage reply = session.createTextMessage(json);
            reply.setJMSCorrelationID(requestId);

            return reply;
        });
    }
}
