/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.navigableset;

import java.util.List;
import java.util.NavigableSet;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.SortedSetContractSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;

/// Contract for the [ceiling(E)][NavigableSet#ceiling(Object)] method of [NavigableSet].
///
/// It reads the Javadoc more loosely in two ways, neither of which it tests: the [NullPointerException] for a `null`
/// element and the [ClassCastException] for one that cannot be compared.
///
/// For an element the set holds, `floor` and `ceiling` both return it, so a `floor` that answers as `ceiling` does (or
/// the other way round) shows only for an element the set does not hold: the test relies on the two absent elements
/// [SortedSetContractSupport#probes(List)] adds.
///
/// @param <S> the type of navigable set
/// @param <E> the type of elements
/// @see java.util.NavigableSet#ceiling(Object)
/// @since 0.1.2
public interface CeilingContract<S extends NavigableSet<E>,
        E extends @Nullable Object> extends SortedSetContractSupport<S, E> {

    /// Tests that [ceiling(E)][NavigableSet#ceiling(Object)] returns the least element equal to or after the element,
    /// or `null` if there is none, as a [TreeSet][java.util.TreeSet] with the same elements and comparator does, for
    /// each element and two the set does not hold.
    @Test
    @DisplayName("ceiling(E) returns the least element equal to or after the element")
    default void ceilingWhenCalledReturnsLeastElementAtOrAbove() {
        List<E> values = elementProvider().createUniqueInstances(DEFAULT_SIZE);
        S set = provider().createInstance(values);
        NavigableSet<E> expected = sortedReference(set, values);
        for (final E element : probes(values)) {
            assertEquals(expected.ceiling(element), set.ceiling(element), () -> "ceiling(" + element + ")");
        }
    }
}
