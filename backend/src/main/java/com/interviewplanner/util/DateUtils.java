package com.interviewplanner.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Utility methods for date parsing and arithmetic.
 * All dates use ISO-8601 format: yyyy-MM-dd.
 */
public class DateUtils {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private DateUtils() {}

    /**
     * Parse an ISO-8601 date string into a LocalDate.
     *
     * @param dateStr yyyy-MM-dd string
     * @return parsed LocalDate
     * @throws IllegalArgumentException if the format is invalid
     */
    public static LocalDate parse(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) {
            throw new IllegalArgumentException("interviewDate must not be empty.");
        }
        try {
            return LocalDate.parse(dateStr.trim(), FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid date format '" + dateStr +
                    "'. Expected yyyy-MM-dd (e.g. 2026-04-30).");
        }
    }

    /**
     * Calculate how many days remain from today (inclusive) until the target date.
     *
     * @param targetDate the interview date
     * @return positive number of days
     * @throws IllegalArgumentException if the date is in the past
     */
    public static int daysUntil(LocalDate targetDate) {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), targetDate);
        if (days <= 0) {
            throw new IllegalArgumentException(
                    "interviewDate must be in the future. Got: " + targetDate);
        }
        return (int) days;
    }
}
