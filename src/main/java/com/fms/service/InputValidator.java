package com.fms.service;

import java.time.LocalDate;

final class InputValidator {
    private InputValidator() {
    }

    static String requiredText(String field, String value, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(field + " must be at most " + maxLength + " characters.");
        }
        return trimmed;
    }

    static int positiveId(String field, int value) {
        if (value <= 0) throw new IllegalArgumentException(field + " must be positive.");
        return value;
    }

    static int nonNegative(String field, int value) {
        if (value < 0) throw new IllegalArgumentException(field + " cannot be negative.");
        return value;
    }

    static void player(String name, int age, String position, int jerseyNo, int teamId) {
        requiredText("Name", name, 100);
        if (age < 16 || age > 50) throw new IllegalArgumentException("Age must be between 16 and 50.");
        requiredText("Position", position, 30);
        if (jerseyNo < 1 || jerseyNo > 99) {
            throw new IllegalArgumentException("Jersey number must be between 1 and 99.");
        }
        positiveId("Team ID", teamId);
    }

    static void match(int homeTeamId, int awayTeamId, LocalDate date) {
        positiveId("Home team ID", homeTeamId);
        positiveId("Away team ID", awayTeamId);
        if (homeTeamId == awayTeamId) throw new IllegalArgumentException("A team cannot play against itself.");
        if (date == null) throw new IllegalArgumentException("Match date is required.");
    }
}
