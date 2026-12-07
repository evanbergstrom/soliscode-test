/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static com.soliscode.test.contract.stream.StreamChecks.rank;

/// Contract for the [flatMapToInt(Function)][java.util.stream.Stream#flatMapToInt(java.util.function.Function)] method
/// of a [java.util.stream.Stream]: it replaces each element with the values of its mapped stream, in encounter order
/// where the stream is ordered, read through the `IntStream`'s `toArray()`. The primitive streams are not tested, so
/// neither is its laziness, nor that it closes each mapped stream.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#flatMapToInt(java.util.function.Function)
public interface FlatMapToIntContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `flatMapToInt(e -> IntStream.of(rank, rank))` gives each rank twice.
    @Test
    @DisplayName("flatMapToInt() replaces each element with its mapped stream")
    default void flatMapToIntReplacesEachElement() {
        List<T> elements = elements();
        List<Integer> twice = new ArrayList<>();
        for (final T e : elements) {
            twice.add(rank(elements, e));
            twice.add(rank(elements, e));
        }
        assertSameElements(twice, Arrays.stream(stream().flatMapToInt(e -> IntStream.of(rank(elements, e),
                rank(elements, e))).toArray()).boxed().toList(), ordered(), "flatMapToInt(rank twice)");
    }
}
