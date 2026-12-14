package ru.gazprom.server.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.gazprom.server.service.NotificationService;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(
        name = "app.notification.enabled",
        havingValue = "true"
)
@Profile("!test")
public class NotificationScheduler {
    private final NotificationService notificationService;

    @Scheduled(fixedDelayString = "${app.notification.delay}")
    public void sendNotification() {
        try {
            notificationService.sendNotification();
            log.info("Плановое письмо отправлено");
        } catch (Exception exception) {
            log.error("Не удалось отправить плановое письмо", exception);
        }
    }

}
