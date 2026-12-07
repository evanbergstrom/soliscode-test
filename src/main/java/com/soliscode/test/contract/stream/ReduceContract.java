/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static com.soliscode.test.contract.stream.StreamChecks.assertSelects;
import static com.soliscode.test.contract.stream.StreamChecks.assertSelectsAMember;
import static com.soliscode.test.contract.stream.StreamChecks.highestRanked;
import static com.soliscode.test.contract.stream.StreamChecks.rank;
import static org.junit.jupiter.api.Assertions.assertEquals;

/// Contract for the three `reduce` methods of a [java.util.stream.Stream]: `reduce(accumulator)`,
/// `reduce(identity, accumulator)` and `reduce(identity, accumulator, combiner)`.
///
/// Each is given an associative function: `(a, b) -> a`, which keeps the first element of an ordered stream; the lesser
/// by rank, with the highest-ranked element as its identity; and appending to a list, with the empty list as its
/// identity and concatenation as its combiner, sequentially and in parallel.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#reduce(java.util.function.BinaryOperator)
public interface ReduceContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `reduce((a, b) -> a)` selects the first element of an ordered stream, or some element.
    @Test
    @DisplayName("reduce(BinaryOperator) reduces in encounter order")
    default void reduceWithoutAnIdentity() {
        List<T> elements = elements();
        if (ordered()) {
            assertSelects(elements.getFirst(), () -> stream().reduce((a, b) -> a), "reduce((a, b) -> a)");
        } else {
            assertSelectsAMember(elements, () -> stream().reduce((a, b) -> a), "reduce((a, b) -> a)");
        }
    }

    /// Tests that `reduce(BinaryOperator)` of an empty stream is empty.
    @Test
    @DisplayName("reduce(BinaryOperator) of an empty stream is empty")
    default void reduceOfAnEmptyStreamIsEmpty() {
        assertEquals(Optional.empty(), stream().filter(e -> false).reduce((a, b) -> a),
                "reduce((a, b) -> a) of an empty stream");
    }

    /// Tests that `reduce(identity, lesser by rank)` gives the lowest-ranked element, and the identity when empty.
    @Test
    @DisplayName("reduce(identity, BinaryOperator) reduces from the identity")
    default void reduceWithAnIdentity() {
        List<T> elements = elements();
        T identity = highestRanked(elements);
        BinaryOperator<T> lesser = (a, b) -> rank(elements, a) <= rank(elements, b) ? a : b;
        assertEquals(elements.getFirst(), stream().reduce(identity, lesser), "reduce(highest, lesser by rank)");
        assertEquals(identity, stream().filter(e -> false).reduce(identity, lesser),
                "reduce(identity, lesser by rank) of an empty stream");
    }

    /// Tests that `reduce` appending to lists gives the elements, sequentially.
    @Test
    @DisplayName("reduce(identity, BiFunction, BinaryOperator) reduces each element")
    default void reduceWithACombiner() {
        assertSameElements(elements(), appended(stream()), ordered(), "reduce(List.of(), append, concat)");
    }

    /// Tests that `reduce` appending to lists gives the elements, in parallel, where the combiner runs.
    @Test
    @DisplayName("reduce(identity, BiFunction, BinaryOperator) combines in parallel")
    default void reduceWithACombinerInParallel() {
        assertSameElements(elements(), appended(stream().parallel()), ordered(),
                "parallel().reduce(List.of(), append, concat)");
    }

    /// Reduces a stream to a list of its elements, by appending, without changing a list it is given.
    private static <T extends @Nullable Object> List<T> appended(final Stream<T> stream) {
        BiFunction<List<T>, T, List<T>> append = (list, e) -> {
            List<T> copy = new ArrayList<>(list);
            copy.add(e);
            return copy;
        };
        BinaryOperator<List<T>> concat = (a, b) -> {
            List<T> copy = new ArrayList<>(a);
            copy.addAll(b);
            return copy;
        };
        return stream.reduce(List.of(), append, concat);
    }
}
