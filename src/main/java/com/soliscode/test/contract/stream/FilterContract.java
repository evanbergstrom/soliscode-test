/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertLazy;
import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static com.soliscode.test.contract.stream.StreamChecks.matching;
import static com.soliscode.test.contract.stream.StreamChecks.rank;

/// Contract for the [filter(Predicate)][java.util.stream.Stream#filter(java.util.function.Predicate)] method of a
/// [java.util.stream.Stream]: it is lazy, as every intermediate operation is (the `java.util.stream` package summary),
/// and keeps the elements that match, in encounter order where the stream is ordered.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#filter(java.util.function.Predicate)
public interface FilterContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `filter` calls its predicate only once a terminal operation runs.
    @Test
    @DisplayName("filter() is lazy")
    default void filterIsLazy() {
        assertLazy(stream(), (s, called) -> s.filter(e -> {
            called.run();
            return true;
        }), "filter");
    }

    /// Tests that `filter` keeps the elements whose rank is even, and only those.
    @Test
    @DisplayName("filter() keeps the elements that match")
    default void filterKeepsTheMatchingElements() {
        List<T> elements = elements();
        assertSameElements(matching(elements, e -> rank(elements, e) % 2 == 0),
                stream().filter(e -> rank(elements, e) % 2 == 0).toList(), ordered(), "filter(rank is even)");
    }
}
