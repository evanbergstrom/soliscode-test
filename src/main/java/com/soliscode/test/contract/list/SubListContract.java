/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.list;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.CollectionContractSupport;

import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the [subList(int, int)][List#subList(int, int)] method of the [List] interface.
///
/// @param <L> The type of the list
/// @param <E> The element type for the list
/// @author evanbergstrom
/// @since 1.0
/// @see List#subList(int, int)
/// @see ListContract
public interface SubListContract<L extends List<E>, E extends @Nullable Object>
        extends CollectionContractSupport<L, E> {

    /// Tests that [subList(int, int)][List#subList(int, int)] returns the elements from the first index, included,
    /// to the second, excluded.
    @Test
    @DisplayName("subList(int, int) returns the elements in the range")
    default void subListWhenRangeIsValidReturnsElementsInRange() {
        List<E> initial = elementProvider().createUniqueInstances(DEFAULT_SIZE);
        L list = provider().createInstance(initial);
        assertIterableEquals(initial.subList(2, DEFAULT_SIZE - 2), list.subList(2, DEFAULT_SIZE - 2));
        assertIterableEquals(initial, list.subList(0, DEFAULT_SIZE));
        // Compared by its elements, as above, not by isEmpty(): a view has its list's method statuses (#52).
        assertIterableEquals(List.of(), list.subList(3, 3));
    }

    /// Tests that [subList(int, int)][List#subList(int, int)] throws [IndexOutOfBoundsException] for a range outside
    /// the list, and [IllegalArgumentException] or [IndexOutOfBoundsException] for a reversed range.
    @Test
    @DisplayName("subList(int, int) throws for a bad range")
    default void subListWhenRangeIsInvalidThrows() {
        L list = provider().createInstance(elementProvider().createUniqueInstances(DEFAULT_SIZE));
        assertThrows(IndexOutOfBoundsException.class, () -> list.subList(-1, 2));
        assertThrows(IndexOutOfBoundsException.class, () -> list.subList(0, DEFAULT_SIZE + 1));
        RuntimeException e = assertThrows(RuntimeException.class, () -> list.subList(3, 2));
        assertTrue(e instanceof IllegalArgumentException || e instanceof IndexOutOfBoundsException, e.toString());
    }
}
