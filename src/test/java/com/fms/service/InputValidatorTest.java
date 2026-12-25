package com.fms.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InputValidatorTest {
    @Test
    void acceptsValidPlayerInput() {
        assertDoesNotThrow(() -> InputValidator.player("Deepak", 19, "GK", 1, 2));
    }

    @Test
    void rejectsBlankOrTooLongPlayerText() {
        assertThrows(IllegalArgumentException.class, () -> InputValidator.player(" ", 19, "GK", 1, 2));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.player("a".repeat(101), 19, "GK", 1, 2));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.player("Deepak", 19, " ", 1, 2));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.player("Deepak", 19, "G".repeat(31), 1, 2));
    }

    @Test
    void rejectsInvalidPlayerNumbers() {
        assertThrows(IllegalArgumentException.class, () -> InputValidator.player("Deepak", 15, "GK", 1, 2));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.player("Deepak", 51, "GK", 1, 2));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.player("Deepak", 19, "GK", 0, 2));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.player("Deepak", 19, "GK", 100, 2));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.player("Deepak", 19, "GK", 1, 0));
    }

    @Test
    void acceptsAndRejectsTeamInput() {
        assertEquals("Mumbai FC", InputValidator.requiredText("Team name", " Mumbai FC ", 100));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.requiredText("Team name", "", 100));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.requiredText("City", "c".repeat(101), 100));
    }

    @Test
    void acceptsValidMatchInput() {
        assertDoesNotThrow(() -> InputValidator.match(1, 2, LocalDate.of(2026, 12, 25)));
    }

    @Test
    void rejectsInvalidMatchInput() {
        assertThrows(IllegalArgumentException.class, () -> InputValidator.match(0, 2, LocalDate.now()));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.match(1, 0, LocalDate.now()));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.match(1, 1, LocalDate.now()));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.match(1, 2, null));
    }

    @Test
    void rejectsNegativeScoresAndCards() {
        assertThrows(IllegalArgumentException.class, () -> InputValidator.nonNegative("Goals", -1));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.nonNegative("Assists", -1));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.nonNegative("Yellow cards", -1));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.nonNegative("Red cards", -1));
    }
}
