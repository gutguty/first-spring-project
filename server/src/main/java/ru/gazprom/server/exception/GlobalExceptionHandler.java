package ru.gazprom.server.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.gazprom.server.dto.MailProperties;
import ru.gazprom.server.dto.MailRequest;
import ru.gazprom.server.enums.MailType;
import ru.gazprom.server.service.MailService;

import java.time.LocalDateTime;
import java.util.List;

import static ru.gazprom.server.utils.ResponseUtils.responseError;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MailService mailService;
    private final MailProperties mailProperties;

    public GlobalExceptionHandler(MailService mailService, MailProperties mailProperties) {
        this.mailService = mailService;
        this.mailProperties = mailProperties;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Response<?>> handleAll(Exception exception, HttpServletRequest request) {
        log.error("EXCEPTION ",exception);

        try {
            mailService.sendEmail(new MailRequest(
                    mailProperties.getErrorRecipient(),
                    "Ошибка 500 в приложении",
                    """
                          Метод %s
                          Исключение %s""".formatted(request.getMethod(), exception.getClass()),
                    MailType.SUPPORT

            ));
        } catch (Exception mailException) {
            log.error("Не удалось отправить уведомление об ошибке", mailException);
        }

        ServerInternalError serverInternalError = new ServerInternalError(exception.getMessage());
        Response<?> response = responseError("Server internal error " + exception.getMessage(), serverInternalError);
        return new ResponseEntity<>(response, serverInternalError.getHttpStatus());
    }
}
