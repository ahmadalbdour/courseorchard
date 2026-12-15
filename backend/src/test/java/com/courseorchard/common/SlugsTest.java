package com.courseorchard.common;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SlugsTest {

    @Test
    void turnsATitleIntoLowerCaseWordsJoinedByDashes() {
        // Arrange
        String title = "Java from Zero";
        // Act
        String slug = Slugs.slugify(title);
        // Assert
        assertEquals("java-from-zero", slug);
    }

    @ParameterizedTest(name = "\"{0}\" -> \"{1}\"")
    @CsvSource({
            "'Java for Beginners!',         java-for-beginners",
            "'  SQL & Databases  ',          sql-databases",
            "'Spring Boot: REST APIs',       spring-boot-rest-apis",
            "'C++ -- the hard way',          c-the-hard-way",
            "'2026 Edition',                 2026-edition"
    })
    void cleansSymbolsAndSpaces(String title, String expected) {
        assertEquals(expected, Slugs.slugify(title));
    }
}
