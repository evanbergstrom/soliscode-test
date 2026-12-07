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

import static com.soliscode.test.assertions.string.AssertStringContainsInOrder.assertStringContainsInOrder;
import static com.soliscode.test.assertions.string.AssertStringContainsInOrder.assertStringContainsInOrderIgnoreCase;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/// Tests of [AssertStringContainsInOrder]: each method passing and failing, and its failure message, with and
/// without a message or a message supplier.
public class AssertStringContainsInOrderTest {

    private static final String TEST_MESSAGE = "Test message";

    private static final String ACTUAL = "start, load, run, stop";

    private static final List<String> OUT_OF_ORDER = List.of("load", "start");

    private static final String OUT_OF_ORDER_REASON =
            "expected strings [load, start] in string \"start, load, run, stop\" in the correct order, "
                    + "expected: <[load, start]> but was: <start, load, run, stop>";

    /// Default constructor.
    public AssertStringContainsInOrderTest() {}

    /// The case-sensitive form passes when the strings appear in the given order, gaps allowed, and for none.
    @Test
    @DisplayName("assertStringContainsInOrder passes when the strings appear in order")
    void assertStringContainsInOrderPasses() {
        assertStringContainsInOrder(List.of("start", "run", "stop"), ACTUAL);
        assertStringContainsInOrder(List.of(), ACTUAL);
        assertStringContainsInOrder(List.of("load", "load"), "load, load");
        assertStringContainsInOrder(List.of("start", "stop"), ACTUAL, TEST_MESSAGE);
        assertStringContainsInOrder(List.of("start", "stop"), ACTUAL, () -> TEST_MESSAGE);
    }

    /// The case-sensitive form fails for strings out of order, a missing string, a string that differs in case, and
    /// a string that occurs only once but is expected twice.
    @Test
    @DisplayName("assertStringContainsInOrder fails for strings out of order or missing and names them in its message")
    void assertStringContainsInOrderFails() {
        AssertionFailedError error = assertThrows(AssertionFailedError.class,
                () -> assertStringContainsInOrder(OUT_OF_ORDER, ACTUAL));
        assertEquals(OUT_OF_ORDER_REASON, error.getMessage());
        assertEquals(OUT_OF_ORDER, error.getExpected().getValue());
        assertEquals(ACTUAL, error.getActual().getValue());

        assertThrows(AssertionFailedError.class, () -> assertStringContainsInOrder(List.of("start", "pause"), ACTUAL));
        assertThrows(AssertionFailedError.class, () -> assertStringContainsInOrder(List.of("Start"), ACTUAL));
        assertThrows(AssertionFailedError.class, () -> assertStringContainsInOrder(List.of("run", "run"), ACTUAL));
    }

    /// A string that overlaps the one before it is not counted as following it.
    @Test
    @DisplayName("assertStringContainsInOrder fails when a string only overlaps the one before it")
    void assertStringContainsInOrderFailsForOverlap() {
        assertThrows(AssertionFailedError.class, () -> assertStringContainsInOrder(List.of("abc", "cd"), "abcd"));
    }

    /// The case-sensitive form with a message puts it before the reason.
    @Test
    @DisplayName("assertStringContainsInOrder with a message fails with that message")
    void assertStringContainsInOrderWithMessageFails() {
        AssertionFailedError error = assertThrows(AssertionFailedError.class,
                () -> assertStringContainsInOrder(OUT_OF_ORDER, ACTUAL, TEST_MESSAGE));
        assertEquals(TEST_MESSAGE + " ==> " + OUT_OF_ORDER_REASON, error.getMessage());
    }

    /// The case-sensitive form with a message supplier puts the supplied message before the reason.
    @Test
    @DisplayName("assertStringContainsInOrder with a message supplier fails with the supplied message")
    void assertStringContainsInOrderWithMessageSupplierFails() {
        AssertionFailedError error = assertThrows(AssertionFailedError.class,
                () -> assertStringContainsInOrder(OUT_OF_ORDER, ACTUAL, () -> TEST_MESSAGE));
        assertEquals(TEST_MESSAGE + " ==> " + OUT_OF_ORDER_REASON, error.getMessage());
    }

    /// The ignore-case form passes when the strings appear in order in any case.
    @Test
    @DisplayName("assertStringContainsInOrderIgnoreCase passes when the strings appear in order in any case")
    void assertStringContainsInOrderIgnoreCasePasses() {
        assertStringContainsInOrderIgnoreCase(List.of("START", "Run", "sToP"), ACTUAL);
        assertStringContainsInOrderIgnoreCase(List.of(), ACTUAL);
        assertStringContainsInOrderIgnoreCase(List.of("START", "STOP"), ACTUAL, TEST_MESSAGE);
        assertStringContainsInOrderIgnoreCase(List.of("START", "STOP"), ACTUAL, () -> TEST_MESSAGE);
    }

    /// The ignore-case form fails for strings out of order or missing, and its message names them as given.
    @Test
    @DisplayName("assertStringContainsInOrderIgnoreCase fails for strings out of order and names them in its message")
    void assertStringContainsInOrderIgnoreCaseFails() {
        AssertionFailedError error = assertThrows(AssertionFailedError.class,
                () -> assertStringContainsInOrderIgnoreCase(List.of("LOAD", "Start"), ACTUAL));
        assertEquals("expected strings [LOAD, Start] in string \"start, load, run, stop\" in the correct order, "
                + "expected: <[LOAD, Start]> but was: <start, load, run, stop>", error.getMessage());

        assertThrows(AssertionFailedError.class,
                () -> assertStringContainsInOrderIgnoreCase(List.of("START", "PAUSE"), ACTUAL));
    }

    /// The ignore-case form with a message puts it before the reason.
    @Test
    @DisplayName("assertStringContainsInOrderIgnoreCase with a message fails with that message")
    void assertStringContainsInOrderIgnoreCaseWithMessageFails() {
        AssertionFailedError error = assertThrows(AssertionFailedError.class,
                () -> assertStringContainsInOrderIgnoreCase(OUT_OF_ORDER, ACTUAL, TEST_MESSAGE));
        assertEquals(TEST_MESSAGE + " ==> " + OUT_OF_ORDER_REASON, error.getMessage());
    }

    /// The ignore-case form with a message supplier puts the supplied message before the reason.
    @Test
    @DisplayName("assertStringContainsInOrderIgnoreCase with a message supplier fails with the supplied message")
    void assertStringContainsInOrderIgnoreCaseWithMessageSupplierFails() {
        AssertionFailedError error = assertThrows(AssertionFailedError.class,
                () -> assertStringContainsInOrderIgnoreCase(OUT_OF_ORDER, ACTUAL, () -> TEST_MESSAGE));
        assertEquals(TEST_MESSAGE + " ==> " + OUT_OF_ORDER_REASON, error.getMessage());
    }

    /// The ignore-case form does not depend on the default locale: in Turkish, `"I"` lower-cases to a dotless `ı`,
    /// so a comparison in the default locale would find no `"title"` in `"TITLE"`.
    @ResourceLock(Resources.LOCALE)
    @Test
    @DisplayName("assertStringContainsInOrderIgnoreCase ignores case the same in every default locale")
    void assertStringContainsInOrderIgnoreCaseIsLocaleIndependent() {
        Locale saved = Locale.getDefault();
        Locale savedFormat = Locale.getDefault(Locale.Category.FORMAT);
        Locale savedDisplay = Locale.getDefault(Locale.Category.DISPLAY);
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertStringContainsInOrderIgnoreCase(List.of("title", "body"), "A TITLE AND A BODY");
        } finally {
            Locale.setDefault(saved);
            Locale.setDefault(Locale.Category.FORMAT, savedFormat);
            Locale.setDefault(Locale.Category.DISPLAY, savedDisplay);
        }
    }

    /// The ignore-case form resumes its search after the whole of the lower-cased match. `"İ"` (U+0130) lower-cases
    /// to two characters, `"i"` and a combining dot (U+0307), so a search that resumed one character after the
    /// match would find the dot a second time.
    @Test
    @DisplayName("assertStringContainsInOrderIgnoreCase resumes after a match that lower-casing lengthened")
    void assertStringContainsInOrderIgnoreCaseResumesAfterLengthenedMatch() {
        assertThrows(AssertionFailedError.class,
                () -> assertStringContainsInOrderIgnoreCase(List.of("\u0130", "\u0307"), "\u0130")); // İ, dot, İ
        assertStringContainsInOrderIgnoreCase(List.of("\u0130", "\u0307"), "\u0130\u0307"); // İ, dot, İ and dot
    }
}
