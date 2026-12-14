package ru.gazprom.server.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.gazprom.server.dto.MailRequest;
import ru.gazprom.server.dto.NotificationProperties;
import ru.gazprom.server.enums.MailType;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final MailService mailService;
    private final NotificationProperties properties;

    public void sendNotification() {
        mailService.sendEmail(new MailRequest(
                properties.getRecipient(),
                "Новости проекта",
                "Уведомление по расписанию с дилеем %s".formatted(properties.getDelay()),
                MailType.NOTIFICATION
        ));
    }
}