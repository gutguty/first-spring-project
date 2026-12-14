package ru.gazprom.server.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.gazprom.server.dto.MailRequest;
import ru.gazprom.server.exception.Response;
import ru.gazprom.server.service.MailService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class MailController {

    private final MailService mailService;

    @PostMapping("/mail")
    public Response<Void> sendEmail(@RequestBody MailRequest mailRequest) {
        return mailService.sendEmail(mailRequest);
    }
}

