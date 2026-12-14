package ru.gazprom.server.dto;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import ru.gazprom.server.enums.MailType;

import java.util.Map;

@Component
@Data
@ConfigurationProperties(prefix = "app.mail")
public class MailProperties {
    private Map<MailType, String> senders;
    private String errorRecipient;
    private String orderRecipient;
}
