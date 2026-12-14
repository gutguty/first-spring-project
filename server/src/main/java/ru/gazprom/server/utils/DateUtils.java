package ru.gazprom.server.utils;

import lombok.extern.slf4j.Slf4j;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

@Slf4j
public class DateUtils {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final ZoneId MOSCOW = ZoneId.of("Europe/Moscow");

    public static LocalDateTime toMoscowTime(String clientDateTime) {
        Instant instant = OffsetDateTime.parse(clientDateTime).toInstant();
        log.info("toMoscowTime {}", instant);
        return LocalDateTime.ofInstant(instant, MOSCOW);
    }

    public static String toMoscowTimeString(LocalDateTime clientDateTime) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("d.M.y HH mm ss");
        //11.11.2026T16:14:10 vs 11.11.2026T16:15:08 (clientDateTime.format(dateTimeFormatter))
        return dateTimeFormatter.format(clientDateTime);
    }

    public static boolean isMonthPassed(String dateStr) {
        LocalDate localDate = LocalDate.parse(dateStr, FORMATTER);
        log.info("isMonthPassed {}", localDate);
        LocalDate deadline = localDate.plusMonths(1);
        log.info("isMonthPassed {}", deadline);
        return !LocalDate.now().isBefore(deadline);
    }

    public static boolean isDayPassed(String clientDateTime) {
        Instant instant = OffsetDateTime.parse(clientDateTime).toInstant();
        log.info("isDayPassed {}", instant);
        Instant day = Instant.now().minus(1, ChronoUnit.DAYS);
        log.info("isDayPassed {}", day);
        return instant.isBefore(day);
    }

    public static void main(String[] args) {
        ZoneId khabarovsk = ZoneId.of("Asia/Vladivostok");
        System.out.println("HERE " + toMoscowTimeString(LocalDateTime.now()));
        System.out.println(toMoscowTime("2026-11-10T17:00:00+10:00"));
        System.out.println(isMonthPassed("10.10.2026"));
        System.out.println(isMonthPassed(LocalDate.now().minusMonths(2).format(FORMATTER)));
        System.out.println(isDayPassed("2026-11-09T17:00:00+10:00"));
        System.out.println(isDayPassed(OffsetDateTime.now(khabarovsk).minusHours(23).toString()));

        try {
            toMoscowTime("2026-11-10T17:00:00");
        } catch (DateTimeParseException e) {
            System.out.println("toMoscowTime: " + e.getMessage());
        }
        try {
            isMonthPassed("2026-11-10");
        } catch (DateTimeParseException e) {
            System.out.println("isMonthPassed: " + e.getMessage());
        }
    }
}
