/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.assertions.collection;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import com.soliscode.test.interfaces.IterableOnly;

import static com.soliscode.test.assertions.collection.CollectionAssertions.assertContains;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test Suite for assertContains Collection Assertion
 *
 * <p>This test class validates the behavior of the {@code assertContains} assertion,
 * ensuring it correctly identifies when a collection contains a specific element,
 * while handling various edge cases like empty collections and null inputs.
 *
 * @author evanbergstrom
 * @since 1.0.0
 */
@DisplayName("Tests for assertContains")
public class AssertContainsTest {

    private static final String TEST_MESSAGE = "Test message";

    private static final String MISSING_REASON = "missing element: 4, expected: <4> but was: <[1, 2, 3]>";

    /// Default constructor.
    public AssertContainsTest() {}

    /**
     * Verifies that {@code assertContains} correctly identifies elements within an {@link Iterable}.
     *
     * <p>It ensures that elements present in the iterable are correctly identified,
     * including tests with custom failure messages and message suppliers, and that
     * elements not present in the iterable cause an {@link AssertionFailedError}.
     */
    @DisplayName("Test assertContains with an iterable")
    @Test
    void testAssertContainsOnIterable() {
        Iterable<Integer> iterable = IterableOnly.of(1,2,3);
        assertContains(1, iterable);
        assertContains(1, iterable, TEST_MESSAGE);
        assertContains(1, iterable, () -> TEST_MESSAGE);

        assertContains(2, iterable);
        assertContains(3, iterable);

        assertThrows(AssertionFailedError.class, () -> assertContains(4, iterable));
    }

    /**
     * Verifies that {@code assertContains} correctly identifies elements within a {@link java.util.Collection}.
     *
     * <p>It ensures that elements present in the collection are correctly identified,
     * including tests with custom failure messages and message suppliers, and that
     * elements not present in the collection cause an {@link AssertionFailedError}.
     */
    @DisplayName("Test assertContains with a collection")
    @Test
    void testAssertContainsOnCollection() {
        Iterable<Integer> collection = List.of(1, 2, 3);
        assertContains(1, collection);
        assertContains(1, collection, TEST_MESSAGE);
        assertContains(1, collection, () -> TEST_MESSAGE);

        assertContains(2, collection);
        assertContains(3, collection);

        assertThrows(AssertionFailedError.class, () -> assertContains(4, collection));
    }

    /// Without a message, the failure names the missing element and gives the expected element and the iterable.
    @DisplayName("assertContains fails with a message that names the missing element")
    @Test
    void assertContainsFailureMessage() {
        AssertionFailedError error = assertThrows(AssertionFailedError.class,
                () -> assertContains(4, List.of(1, 2, 3)));
        assertEquals(MISSING_REASON, error.getMessage());
        assertEquals(4, error.getExpected().getValue());
        assertEquals(List.of(1, 2, 3), error.getActual().getValue());
    }

    /// The message overload puts its message before the reason, for a collection and for an iterable that is not one.
    @DisplayName("assertContains with a message fails with that message")
    @Test
    void assertContainsWithMessageFails() {
        AssertionFailedError onCollection = assertThrows(AssertionFailedError.class,
                () -> assertContains(4, List.of(1, 2, 3), TEST_MESSAGE));
        assertEquals(TEST_MESSAGE + " ==> " + MISSING_REASON, onCollection.getMessage());

        AssertionFailedError onIterable = assertThrows(AssertionFailedError.class,
                () -> assertContains(4, IterableOnly.of(1, 2, 3), TEST_MESSAGE));
        assertEquals(TEST_MESSAGE + " ==> " + MISSING_REASON, onIterable.getMessage());
    }

    /// The message-supplier overload puts the supplied message before the reason, for a collection and for an
    /// iterable that is not one.
    @DisplayName("assertContains with a message supplier fails with the supplied message")
    @Test
    void assertContainsWithMessageSupplierFails() {
        AssertionFailedError onCollection = assertThrows(AssertionFailedError.class,
                () -> assertContains(4, List.of(1, 2, 3), () -> TEST_MESSAGE));
        assertEquals(TEST_MESSAGE + " ==> " + MISSING_REASON, onCollection.getMessage());

        AssertionFailedError onIterable = assertThrows(AssertionFailedError.class,
                () -> assertContains(4, IterableOnly.of(1, 2, 3), () -> TEST_MESSAGE));
        assertEquals(TEST_MESSAGE + " ==> " + MISSING_REASON, onIterable.getMessage());
    }

    /// An iterable that is not a collection may hold null elements; the search passes over them, as
    /// `Collection.contains` does.
    @DisplayName("assertContains passes over null elements of an iterable")
    @Test
    void assertContainsOnIterableWithNullElements() {
        Iterable<@Nullable Integer> iterable = new IterableOnly<>(Arrays.asList(null, 1, null));
        assertContains(1, iterable);
        assertThrows(AssertionFailedError.class, () -> assertContains(2, iterable));
    }

    /**
     * Verifies that {@code assertContains} throws {@link AssertionFailedError} when
     * searching for any element within an empty collection.
     */
    @DisplayName("Test assertContains with an empty collection")
    @Test
    public void testAssertContainsOnEmptyCollection() {

        Iterable<Integer> iterable = Collections.emptyList();
        assertThrows(AssertionFailedError.class, () -> CollectionAssertions.assertContains(1, iterable));
    }

    /**
     * Verifies that {@code assertContains} throws {@link NullPointerException} when
     * the collection argument is null.
     */
    @DisplayName("Test assertContains with a null collection")
    @Test
    public void testAssertContainsOnNullCollection() {

        assertThrows(NullPointerException.class, () -> CollectionAssertions.assertContains(1, null));
    }
}
