package ru.gazprom.stockadapter.jms;

import jakarta.jms.JMSException;
import jakarta.jms.TextMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class StockQueueAdapter {

    private final JmsTemplate jmsTemplate;
    private final String outRQ;
    private final String outRS;

    public StockQueueAdapter(
            JmsTemplate jmsTemplate,
            @Value("${app.jms.outgoing-request-queue}") String outRQ,
            @Value("${app.jms.outgoing-response-queue}") String outRS
    ) {
        this.jmsTemplate = jmsTemplate;
        this.outRQ = outRQ;
        this.outRS = outRS;
    }

    @JmsListener(destination = "${app.jms.incoming-request-queue}")
    public void forwardRequest(TextMessage message) {
        jmsTemplate.send(outRQ, session -> {
            TextMessage messageResult = session.createTextMessage(message.getText());
            messageResult.setJMSCorrelationID(message.getJMSCorrelationID());
            messageResult.setStringProperty("user", message.getStringProperty("user"));
            messageResult.setStringProperty("requestQueue", message.getStringProperty("requestQueue"));
            messageResult.setStringProperty("responseQueue", message.getStringProperty("responseQueue"));
            return messageResult;
        });
    }

    @JmsListener(destination = "${app.jms.incoming-response-queue}")
    public void forwardResponse(TextMessage message) {
        jmsTemplate.send(outRS, session -> {
            TextMessage messageResult = session.createTextMessage(message.getText());
            messageResult.setJMSCorrelationID(message.getJMSCorrelationID());
            return messageResult;
        });
    }
}