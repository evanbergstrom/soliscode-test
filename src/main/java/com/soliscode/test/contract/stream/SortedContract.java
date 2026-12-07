/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertLazy;
import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static com.soliscode.test.contract.stream.StreamChecks.rank;
import static com.soliscode.test.contract.stream.StreamChecks.sorted;

/// Contract for the [sorted()][java.util.stream.Stream#sorted()] and
/// [sorted(Comparator)][java.util.stream.Stream#sorted(java.util.Comparator)] methods of a [java.util.stream.Stream]:
/// they are lazy, they sort by natural order and by the comparator, and, for an ordered stream, stably, as the Javadoc
/// says. The natural order is tested on the elements' ranks, negated, so that the contract needs no `Comparable`
/// elements.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#sorted()
public interface SortedContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that both forms read nothing before a terminal operation runs: a `peek` before them is not called.
    @Test
    @DisplayName("sorted() is lazy")
    default void sortedIsLazy() {
        assertLazy(stream(), (s, called) -> s.peek(e -> called.run()).sorted(Comparator.comparingInt(e -> 0)),
                "sorted(Comparator)");
        assertLazy(stream(), (s, called) -> s.peek(e -> called.run()).map(e -> 0).sorted(), "sorted()");
    }

    /// Tests that `sorted` by descending rank gives the elements in that order.
    @Test
    @DisplayName("sorted(Comparator) sorts by the comparator")
    default void sortedWithAComparator() {
        List<T> elements = elements();
        Comparator<T> descending = Comparator.comparingInt((T e) -> rank(elements, e)).reversed();
        assertSameElements(sorted(elements, descending), stream().sorted(descending).toList(), true,
                "sorted(by descending rank)");
    }

    /// Tests that `sorted()` of the negated ranks gives them in ascending order.
    @Test
    @DisplayName("sorted() sorts in natural order")
    default void sortedInNaturalOrder() {
        List<T> elements = elements();
        List<Integer> negated = new ArrayList<>();
        for (final T e : elements) {
            negated.add(-rank(elements, e));
        }
        negated.sort(Comparator.naturalOrder());
        assertSameElements(negated, stream().map(e -> -rank(elements, e)).sorted().toList(), true,
                "map(-rank).sorted()");
    }

    /// Tests that, for an ordered stream, `sorted` by `rank / 2`, which ties distinct elements, keeps their encounter
    /// order. An unordered stream promises no order among ties, and is not tested.
    @Test
    @DisplayName("sorted() of an ordered stream is stable")
    default void sortedIsStable() {
        if (!ordered()) {
            return;
        }
        List<T> elements = elements();
        Comparator<T> halves = Comparator.comparingInt((T e) -> rank(elements, e) / 2);
        assertSameElements(sorted(elements, halves), stream().sorted(halves).toList(), true, "sorted(by rank / 2)");
    }
}
