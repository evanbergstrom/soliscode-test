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

/// Contract for the [mapToInt(ToIntFunction)][java.util.stream.Stream#mapToInt(java.util.function.ToIntFunction)]
/// method of a [java.util.stream.Stream]: it gives the function's result for each element, in encounter order where the
/// stream is ordered, read through the `IntStream`'s `toArray()`. The primitive streams are not tested, so neither is
/// its laziness.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#mapToInt(java.util.function.ToIntFunction)
public interface MapToIntContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `mapToInt` gives each element's rank.
    @Test
    @DisplayName("mapToInt() applies the function to each element")
    default void mapToIntAppliesTheFunction() {
        List<T> elements = elements();
        List<Integer> ranks = new ArrayList<>();
        for (final T e : elements) {
            ranks.add(rank(elements, e));
        }
        assertSameElements(ranks, Arrays.stream(stream().mapToInt(e -> rank(elements, e)).toArray()).boxed().toList(),
                ordered(), "mapToInt(rank)");
    }
}
