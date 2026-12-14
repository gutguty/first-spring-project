package ru.gazprom.server.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import ru.gazprom.server.dto.MailProperties;
import ru.gazprom.server.dto.MailRequest;
import ru.gazprom.server.exception.Response;
import static ru.gazprom.server.utils.ResponseUtils.responseError;
import static ru.gazprom.server.utils.ResponseUtils.responseSuccess;
import ru.gazprom.server.validator.MailRequestValidator;


@Service
@RequiredArgsConstructor
public class MailService {
    private final JavaMailSender javaMailSender;
    private final MailProperties mailProperties;
    private final MailRequestValidator mailRequestValidator;

    public Response<Void> sendEmail(MailRequest request) {
        var validation = mailRequestValidator.validate(request);
        if (!validation.isSuccess()) {
            return responseError("sendEmail", validation.getListErrors());
        }
        String from = mailProperties.getSenders().get(request.getMailType());

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(from);
        message.setTo(request.getRecipient());
        message.setSubject(request.getSubject());
        message.setText(request.getBody());

        javaMailSender.send(message);
        return responseSuccess("sendEmail", null);
    }
}

