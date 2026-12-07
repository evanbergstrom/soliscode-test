/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertLazy;
import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static com.soliscode.test.contract.stream.StreamChecks.distinct;

/// Contract for the [distinct()][java.util.stream.Stream#distinct()] method of a [java.util.stream.Stream]: it is lazy,
/// and keeps one of each group of equal elements, in first-occurrence order where the stream is ordered.
///
/// It reads the Javadoc more loosely in one place, and says so: which of two equal elements is kept (the Javadoc's
/// stability for ordered streams) is not tested, since only identity could tell them apart.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#distinct()
public interface DistinctContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `distinct` reads nothing before a terminal operation runs: a `peek` before it is not called.
    @Test
    @DisplayName("distinct() is lazy")
    default void distinctIsLazy() {
        assertLazy(stream(), (s, called) -> s.peek(e -> called.run()).distinct(), "distinct");
    }

    /// Tests that `distinct` of each element doubled (`flatMap(e -> Stream.of(e, e))`) gives each element once.
    @Test
    @DisplayName("distinct() removes duplicates")
    default void distinctRemovesDuplicates() {
        assertSameElements(distinct(elements()), stream().flatMap(e -> Stream.of(e, e)).distinct().toList(),
                ordered(), "flatMap(e -> Stream.of(e, e)).distinct()");
    }
}
