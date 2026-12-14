package ru.gazprom.server.validator;

import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import ru.gazprom.server.dto.MailRequest;
import ru.gazprom.server.exception.Response;
import ru.gazprom.server.exception.ValidationError;

import java.util.ArrayList;
import java.util.List;

import static ru.gazprom.server.utils.ResponseUtils.responseError;
import static ru.gazprom.server.utils.ResponseUtils.responseSuccess;

@Component
public class MailRequestValidator {

    public Response<MailRequest> validate(MailRequest request) {
        List<ValidationError> errors = new ArrayList<>();

        if (request == null) {
            errors.add(new ValidationError("Письмо не задано", HttpStatus.BAD_REQUEST));
        }

        String recipient = request.getRecipient();
        if (recipient == null || recipient.isBlank()) {
            errors.add(new ValidationError("Получатель не указан", HttpStatus.BAD_REQUEST));
        } else if (recipient.contains("\r") || recipient.contains("\n")) {
            errors.add(new ValidationError("Некорректный email", HttpStatus.BAD_REQUEST));
        } else {
            try {
                InternetAddress address = new InternetAddress(recipient, true);
                address.validate();
            } catch (AddressException exception) {
                errors.add(new ValidationError("Некорректный email", HttpStatus.BAD_REQUEST));
            }
        }

        String subject = request.getSubject();
        if (subject == null || subject.isBlank()) {
            errors.add(new ValidationError("Тема не указана", HttpStatus.BAD_REQUEST));
        } else {
            if (subject.contains("\r") || subject.contains("\n")) {
                errors.add(new ValidationError("Тема не должна содержать переносы строк", HttpStatus.BAD_REQUEST));
            }
            if (subject.length() > 200) {
                errors.add(new ValidationError("Тема не должна превышать 200 символов", HttpStatus.BAD_REQUEST));
            }
        }

        String body = request.getBody();
        if (body == null || body.isBlank()) {
            errors.add(new ValidationError("Текст письма не указан", HttpStatus.BAD_REQUEST));
        } else if (body.length() > 10_000) {
            errors.add(new ValidationError("Текст не должен превышать 10000 символов", HttpStatus.BAD_REQUEST));
        }

        if (request.getMailType() == null) {
            errors.add(new ValidationError("Тип письма не указан", HttpStatus.BAD_REQUEST));
        }

        if (!errors.isEmpty()) {
            return responseError("validateMail", errors);
        }
        return responseSuccess("validateMail", request);
    }

}
