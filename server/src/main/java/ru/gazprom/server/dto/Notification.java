package ru.gazprom.server.dto;

import lombok.Data;

@Data
public class Notification {
    private boolean enabled;
    private String recipient;
    private String delay = "PT5M";
}
