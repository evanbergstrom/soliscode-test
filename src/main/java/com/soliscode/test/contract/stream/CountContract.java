/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;

/// Contract for the [count()][java.util.stream.Stream#count()] method of a [java.util.stream.Stream]: it gives the
/// number of elements. Its API note lets it skip the pipeline, so no test counts calls through it.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#count()
public interface CountContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `count()` gives the number of elements.
    @Test
    @DisplayName("count() is the number of elements")
    default void countIsTheNumberOfElements() {
        assertEquals(elements().size(), stream().count(), "count()");
    }

    /// Tests that `count()` of an empty stream is 0.
    @Test
    @DisplayName("count() of an empty stream is zero")
    default void countOfAnEmptyStreamIsZero() {
        assertEquals(0, stream().filter(e -> false).count(), "count() of an empty stream");
    }
}
