package com.courseorchard.user.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.courseorchard.common.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EmailTest {

    @Test
    void isStoredTrimmedAndInLowerCase() {
        assertEquals("sara@example.com", new Email("  Sara@Example.COM ").value());
    }

    @ParameterizedTest
    @ValueSource(strings = {"sara.courseorchard.example.com", "sara@", "@example.com", "sara @example.com", "sara@courseorchard"})
    void refusesInvalidAddresses(String text) {
        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> new Email(text));
        assertEquals("invalid email: " + text.strip().toLowerCase(), e.getMessage());
    }

    @Test
    void refusesNull() {
        assertThrows(BusinessRuleException.class, () -> new Email(null));
    }
}
