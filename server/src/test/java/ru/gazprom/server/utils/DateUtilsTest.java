package ru.gazprom.server.utils;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DateUtilsTest {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final ZoneId KHABAROVSK = ZoneId.of("Asia/Vladivostok");

    @Test
    void toMoscow() {
        LocalDateTime result = DateUtils.toMoscowTime("2026-11-10T15:00:00+10:00");
        //15-10+3
        assertEquals(LocalDateTime.of(2026, 11, 10, 8, 0), result);
    }

}
