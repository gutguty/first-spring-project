package ru.gazprom.server.jms;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.jms.core.JmsClient;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;
import ru.gazprom.server.dto.StockRequest;
import tools.jackson.databind.ObjectMapper;

@Component
@Profile("jms-client")
public class ClientStockPublisher implements StockCommandPublisher {
    private final JmsClient jmsClient;
    private final ObjectMapper objectMapper;
    private final String queueName;

    public ClientStockPublisher(JmsClient jmsClient, ObjectMapper objectMapper, @Value("${app.jms.stock-create-queue}") String queueName) {
        this.jmsClient = jmsClient;
        this.objectMapper = objectMapper;
        this.queueName = queueName;
    }


    @Override
    public void createStock(StockRequest request, String user) {
        String json = objectMapper.writeValueAsString(request);

        Message<String> message = MessageBuilder
                .withPayload(json)
                .setHeader("user", user)
                .build();

        jmsClient.destination(queueName).send(message);
    }
}
