package ru.gazprom.server.jms;

import jakarta.jms.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import ru.gazprom.server.dto.StockRequest;
import tools.jackson.databind.ObjectMapper;

@Component
@Profile("jms-classic")
public class ClassicStockPublisher implements StockCommandPublisher {

    private final ConnectionFactory connectionFactory;
    private final ObjectMapper objectMapper;
    private final String queueName;

    public ClassicStockPublisher(
            ConnectionFactory connectionFactory,
            ObjectMapper objectMapper,
            @Value("${app.jms.stock-create-queue}") String queueName
    ) {
        this.connectionFactory = connectionFactory;
        this.objectMapper = objectMapper;
        this.queueName = queueName;
    }


    @Override
    public void createStock(StockRequest request, String user) {
        String json = objectMapper.writeValueAsString(request);

        try(Connection connection = connectionFactory.createConnection();) {
            Session session = connection.createSession(
                    false,
                    Session.AUTO_ACKNOWLEDGE
            );
            MessageProducer producer = session.createProducer(session.createQueue(queueName));
            TextMessage message = session.createTextMessage(json);
            message.setStringProperty("user", user);
            producer.send(message);
        } catch (JMSException e) {
            throw new RuntimeException("Не удалось отправить сообщение в " + queueName, e);
        }
    }
}
