package ru.gazprom.server.dto;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.notification")
public class NotificationProperties {
    private boolean enabled;
    private String recipient;
    private String delay;
}