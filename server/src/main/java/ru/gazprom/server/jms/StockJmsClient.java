package ru.gazprom.server.jms;

import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;
import ru.gazprom.server.dto.StockByCardId;
import ru.gazprom.server.dto.StockDTO;
import ru.gazprom.server.exception.BadGatewayError;
import ru.gazprom.server.exception.GatewayTimeoutError;
import ru.gazprom.server.exception.Response;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static ru.gazprom.server.utils.ResponseUtils.responseError;

@Slf4j
@Component
public class StockJmsClient {

    private static final String METHOD_NAME = "requestStock";
    private static final TypeReference<Response<StockDTO>> STOCK_RESPONSE_TYPE =
            new TypeReference<Response<StockDTO>>() {};

    private final JmsTemplate jmsTemplate;
    private final ObjectMapper objectMapper;
    private final String requestQueue;
    private final String responseQueue;

    public StockJmsClient(JmsTemplate jmsTemplate, ObjectMapper objectMapper,
                          @Value("${app.jms.stock-query.request-queue}") String requestQueue,
                          @Value("${app.jms.stock-query.response-queue}") String responseQueue) {
        this.jmsTemplate = jmsTemplate;
        this.objectMapper = objectMapper;
        this.requestQueue = requestQueue;
        this.responseQueue = responseQueue;
    }

    public Response<StockDTO> requestStock(Long cardId, String user) {
        String requestId = UUID.randomUUID().toString();

        try {
            String json = objectMapper.writeValueAsString(new StockByCardId(cardId));
            jmsTemplate.send(requestQueue, session -> {
                TextMessage textMessage = session.createTextMessage(json);
                textMessage.setStringProperty("user", user);
                textMessage.setStringProperty("requestQueue", requestQueue);
                textMessage.setStringProperty("responseQueue", responseQueue);
                textMessage.setJMSCorrelationID(requestId);
                return textMessage;
            });

            Message reply = jmsTemplate.receiveSelected(
                    responseQueue,
                    "JMSCorrelationID = '" + requestId + "'"
            );

            if (reply == null) {
                return responseError(METHOD_NAME, new GatewayTimeoutError());
            }

            return objectMapper.readValue(
                    reply.getBody(String.class),
                    STOCK_RESPONSE_TYPE
            );
        } catch (JMSException | RuntimeException exception) {
            log.error("Ошибка JMS-запроса остатка для cardId={}", cardId, exception);

            return responseError(METHOD_NAME, new BadGatewayError(
                    "остаток через JMS"
            ));
        }
    }
}
