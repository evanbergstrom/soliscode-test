/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertLazy;
import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static com.soliscode.test.contract.stream.StreamChecks.rank;

/// Contract for the [map(Function)][java.util.stream.Stream#map(java.util.function.Function)] method of a
/// [java.util.stream.Stream]: it is lazy, and gives the function's result for each element, in encounter order where
/// the stream is ordered.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#map(java.util.function.Function)
public interface MapContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `map` calls its function only once a terminal operation runs.
    @Test
    @DisplayName("map() is lazy")
    default void mapIsLazy() {
        assertLazy(stream(), (s, called) -> s.map(e -> {
            called.run();
            return e;
        }), "map");
    }

    /// Tests that `map` gives each element's rank.
    @Test
    @DisplayName("map() applies the function to each element")
    default void mapAppliesTheFunction() {
        List<T> elements = elements();
        List<Integer> ranks = new ArrayList<>();
        for (final T e : elements) {
            ranks.add(rank(elements, e));
        }
        assertSameElements(ranks, stream().map(e -> rank(elements, e)).toList(), ordered(), "map(rank)");
    }
}
