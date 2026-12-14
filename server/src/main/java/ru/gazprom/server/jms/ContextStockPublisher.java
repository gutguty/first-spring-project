package ru.gazprom.server.jms;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSContext;
import jakarta.jms.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import ru.gazprom.server.dto.StockRequest;
import tools.jackson.databind.ObjectMapper;

@Component
@Profile("jms-context")
public class ContextStockPublisher implements StockCommandPublisher{
    private final ConnectionFactory connectionFactory;
    private final ObjectMapper objectMapper;
    private final String queueName;

    public ContextStockPublisher(ConnectionFactory connectionFactory, ObjectMapper objectMapper, @Value("${app.jms.stock-create-queue}") String queueName) {
        this.connectionFactory = connectionFactory;
        this.objectMapper = objectMapper;
        this.queueName = queueName;
    }

    @Override
    public void createStock(StockRequest request, String user) {
        String json = objectMapper.writeValueAsString(request);

        try (JMSContext jmsContext = connectionFactory.createContext()) {
            Queue queue = jmsContext.createQueue(queueName);

            jmsContext.createProducer()
                    .setProperty("user", user)
                    .send(queue, json);
        }

    }
}
