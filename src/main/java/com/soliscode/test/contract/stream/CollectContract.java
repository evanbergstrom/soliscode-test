/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;

/// Contract for the two `collect` methods of a [java.util.stream.Stream], `collect(supplier, accumulator, combiner)`
/// and [collect(Collector)][java.util.stream.Stream#collect(java.util.stream.Collector)]: each collects the elements,
/// in encounter order where the stream is ordered, sequentially and in parallel, where the combiner runs.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#collect(java.util.stream.Collector)
public interface CollectContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `collect(ArrayList::new, add, addAll)` gives the elements.
    @Test
    @DisplayName("collect(Supplier, BiConsumer, BiConsumer) collects each element")
    default void collect() {
        assertSameElements(elements(), stream().collect(ArrayList::new, ArrayList::add, ArrayList::addAll), ordered(),
                "collect(ArrayList::new, add, addAll)");
    }

    /// Tests that `collect(ArrayList::new, add, addAll)` gives the elements in parallel.
    @Test
    @DisplayName("collect(Supplier, BiConsumer, BiConsumer) combines in parallel")
    default void collectInParallel() {
        assertSameElements(elements(), stream().parallel().collect(ArrayList::new, ArrayList::add, ArrayList::addAll),
                ordered(), "parallel().collect(ArrayList::new, add, addAll)");
    }

    /// Tests that `collect(Collectors.toList())` gives the elements.
    @Test
    @DisplayName("collect(Collector) collects each element")
    default void collectWithACollector() {
        assertSameElements(elements(), stream().collect(Collectors.toList()), ordered(), "collect(toList())");
    }

    /// Tests that `collect(Collectors.toList())` gives the elements in parallel.
    @Test
    @DisplayName("collect(Collector) combines in parallel")
    default void collectWithACollectorInParallel() {
        assertSameElements(elements(), stream().parallel().collect(Collectors.toList()), ordered(),
                "parallel().collect(toList())");
    }
}
