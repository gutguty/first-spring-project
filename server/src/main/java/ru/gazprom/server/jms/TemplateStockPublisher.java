package ru.gazprom.server.jms;

import jakarta.jms.TextMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;
import ru.gazprom.server.dto.StockRequest;
import tools.jackson.databind.ObjectMapper;

@Component
@Profile("jms-template")
public class TemplateStockPublisher implements StockCommandPublisher{
    public TemplateStockPublisher(JmsTemplate jmsTemplate, ObjectMapper objectMapper, @Value("${app.jms.stock-query.response-queue}") String queueName) {
        this.jmsTemplate = jmsTemplate;
        this.objectMapper = objectMapper;
        this.queueName = queueName;
    }

    private final JmsTemplate jmsTemplate;
    private final ObjectMapper objectMapper;
    private final String queueName;

    @Override
    public void createStock(StockRequest request, String user) {
        String json = objectMapper.writeValueAsString(request);

        jmsTemplate.send(queueName, session -> {
            TextMessage message = session.createTextMessage(json);
            message.setStringProperty("user", user);
            return message;
        });
    }
}
