package ru.gazprom.server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import ru.gazprom.server.enums.MailType;

@Data
@AllArgsConstructor
public class MailRequest {
    private String recipient;
    private String subject;
    private String body;
    private MailType mailType;
}
