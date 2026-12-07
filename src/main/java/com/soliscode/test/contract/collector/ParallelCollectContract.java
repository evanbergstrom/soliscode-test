/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.collector;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.CollectorContractSupport;

/// Contract for a [java.util.stream.Collector] used by a sequential and a parallel stream: the Javadoc gives its
/// constraints "to ensure that sequential and parallel executions produce equivalent results".
///
/// It collects the provider's elements with `stream()` and `parallelStream()` and compares the results as the Javadoc
/// says (by `equals`, or ignoring order for an `UNORDERED` collector). It relies on JDK 25's streams splitting a
/// parallel stream of a list of two or more elements, so that the combiner is used, which the Javadoc does not
/// promise. The stream runs the collector on the common `ForkJoinPool`.
///
/// @param <T> the type of the elements
/// @param <R> the type of the result
/// @since 0.1.8
/// @see java.util.stream.Stream#collect(java.util.stream.Collector)
public interface ParallelCollectContract<T extends @Nullable Object, R extends @Nullable Object>
        extends CollectorContractSupport<T, R> {

    /// Tests that a sequential and a parallel stream of the elements collect equivalent results.
    @Test
    @DisplayName("collect gives the same result sequentially and in parallel")
    default void collectGivesTheSameResultSequentiallyAndInParallel() {
        CollectorChecks.parallel(this, collector());
    }
}
