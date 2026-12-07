/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.assertions.string;

import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.opentest4j.AssertionFailedError;

import static com.soliscode.test.assertions.string.AssertStringContains.assertStringContains;
import static com.soliscode.test.assertions.string.AssertStringContains.assertStringContainsIgnoreCase;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/// Tests of [AssertStringContains]: each method passing and failing, and its failure message, with and without a
/// message or a message supplier.
public class AssertStringContainsTest {

    private static final String TEST_MESSAGE = "Test message";

    private static final String ACTUAL = "The Quick Brown Fox";

    private static final String MISSING_REASON = "missing string \"lazy\" in string \"The Quick Brown Fox\", "
            + "expected: <lazy> but was: <The Quick Brown Fox>";

    /// Default constructor.
    public AssertStringContainsTest() {}

    /// The case-sensitive form passes when every string is in the actual string, in any order, and for none.
    @Test
    @DisplayName("assertStringContains passes when the string contains every expected string")
    void assertStringContainsPasses() {
        assertStringContains(List.of("Fox", "Quick"), ACTUAL);
        assertStringContains(List.of(), ACTUAL);
        assertStringContains(List.of(""), ACTUAL);
        assertStringContains(List.of("Brown"), ACTUAL, TEST_MESSAGE);
        assertStringContains(List.of("Brown"), ACTUAL, () -> TEST_MESSAGE);
    }

    /// The case-sensitive form fails when a string is missing, or differs only in case, and names the first missing
    /// string in its message.
    @Test
    @DisplayName("assertStringContains fails for a missing string and names it in its message")
    void assertStringContainsFails() {
        AssertionFailedError error = assertThrows(AssertionFailedError.class,
                () -> assertStringContains(List.of("Quick", "lazy", "dog"), ACTUAL));
        assertEquals(MISSING_REASON, error.getMessage());
        assertEquals("lazy", error.getExpected().getValue());
        assertEquals(ACTUAL, error.getActual().getValue());

        assertThrows(AssertionFailedError.class, () -> assertStringContains(List.of("quick"), ACTUAL));
    }

    /// The case-sensitive form with a message puts it before the reason.
    @Test
    @DisplayName("assertStringContains with a message fails with that message")
    void assertStringContainsWithMessageFails() {
        AssertionFailedError error = assertThrows(AssertionFailedError.class,
                () -> assertStringContains(List.of("lazy"), ACTUAL, TEST_MESSAGE));
        assertEquals(TEST_MESSAGE + " ==> " + MISSING_REASON, error.getMessage());
    }

    /// The case-sensitive form with a message supplier puts the supplied message before the reason.
    @Test
    @DisplayName("assertStringContains with a message supplier fails with the supplied message")
    void assertStringContainsWithMessageSupplierFails() {
        AssertionFailedError error = assertThrows(AssertionFailedError.class,
                () -> assertStringContains(List.of("lazy"), ACTUAL, () -> TEST_MESSAGE));
        assertEquals(TEST_MESSAGE + " ==> " + MISSING_REASON, error.getMessage());
    }

    /// The ignore-case form passes when every string is in the actual string in any case.
    @Test
    @DisplayName("assertStringContainsIgnoreCase passes when the string contains every expected string in any case")
    void assertStringContainsIgnoreCasePasses() {
        assertStringContainsIgnoreCase(List.of("FOX", "quick"), ACTUAL);
        assertStringContainsIgnoreCase(List.of(), ACTUAL);
        assertStringContainsIgnoreCase(List.of("bRoWn"), ACTUAL, TEST_MESSAGE);
        assertStringContainsIgnoreCase(List.of("bRoWn"), ACTUAL, () -> TEST_MESSAGE);
    }

    /// The ignore-case form fails when a string is missing in every case, and its message names the string as it
    /// was given.
    @Test
    @DisplayName("assertStringContainsIgnoreCase fails for a missing string and names it in its message")
    void assertStringContainsIgnoreCaseFails() {
        AssertionFailedError error = assertThrows(AssertionFailedError.class,
                () -> assertStringContainsIgnoreCase(List.of("QUICK", "LAZY"), ACTUAL));
        assertEquals("missing string \"LAZY\" in string \"The Quick Brown Fox\", "
                + "expected: <LAZY> but was: <The Quick Brown Fox>", error.getMessage());
    }

    /// The ignore-case form with a message puts it before the reason.
    @Test
    @DisplayName("assertStringContainsIgnoreCase with a message fails with that message")
    void assertStringContainsIgnoreCaseWithMessageFails() {
        AssertionFailedError error = assertThrows(AssertionFailedError.class,
                () -> assertStringContainsIgnoreCase(List.of("lazy"), ACTUAL, TEST_MESSAGE));
        assertEquals(TEST_MESSAGE + " ==> " + MISSING_REASON, error.getMessage());
    }

    /// The ignore-case form with a message supplier puts the supplied message before the reason.
    @Test
    @DisplayName("assertStringContainsIgnoreCase with a message supplier fails with the supplied message")
    void assertStringContainsIgnoreCaseWithMessageSupplierFails() {
        AssertionFailedError error = assertThrows(AssertionFailedError.class,
                () -> assertStringContainsIgnoreCase(List.of("lazy"), ACTUAL, () -> TEST_MESSAGE));
        assertEquals(TEST_MESSAGE + " ==> " + MISSING_REASON, error.getMessage());
    }

    /// The ignore-case form does not depend on the default locale: in Turkish, `"I"` lower-cases to a dotless `ı`,
    /// so a comparison in the default locale would find no `"title"` in `"TITLE"`.
    @ResourceLock(Resources.LOCALE)
    @Test
    @DisplayName("assertStringContainsIgnoreCase ignores case the same in every default locale")
    void assertStringContainsIgnoreCaseIsLocaleIndependent() {
        Locale saved = Locale.getDefault();
        Locale savedFormat = Locale.getDefault(Locale.Category.FORMAT);
        Locale savedDisplay = Locale.getDefault(Locale.Category.DISPLAY);
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertStringContainsIgnoreCase(List.of("title"), "A TITLE");
            assertStringContainsIgnoreCase(List.of("TITLE"), "a title");
        } finally {
            Locale.setDefault(saved);
            Locale.setDefault(Locale.Category.FORMAT, savedFormat);
            Locale.setDefault(Locale.Category.DISPLAY, savedDisplay);
        }
    }
}
