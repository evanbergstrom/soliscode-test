/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static com.soliscode.test.contract.stream.StreamChecks.rank;

/// Contract for the
/// [mapToDouble(ToDoubleFunction)][java.util.stream.Stream#mapToDouble(java.util.function.ToDoubleFunction)] method of
/// a [java.util.stream.Stream]: it gives the function's result for each element, in encounter order where the stream is
/// ordered, read through the `DoubleStream`'s `toArray()`. The primitive streams are not tested, so neither is its
/// laziness.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#mapToDouble(java.util.function.ToDoubleFunction)
public interface MapToDoubleContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `mapToDouble` gives each element's rank.
    @Test
    @DisplayName("mapToDouble() applies the function to each element")
    default void mapToDoubleAppliesTheFunction() {
        List<T> elements = elements();
        List<Double> ranks = new ArrayList<>();
        for (final T e : elements) {
            ranks.add((double) rank(elements, e));
        }
        assertSameElements(ranks, Arrays.stream(stream().mapToDouble(e -> rank(elements, e)).toArray()).boxed()
                .toList(), ordered(), "mapToDouble(rank)");
    }
}
