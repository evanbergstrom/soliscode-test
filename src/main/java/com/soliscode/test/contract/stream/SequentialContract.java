/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static org.junit.jupiter.api.Assertions.assertFalse;

/// Contract for the [sequential()][java.util.stream.BaseStream#sequential()] method of a [java.util.stream.Stream]: it
/// returns "an equivalent stream that is sequential": one with the same elements, whose `isParallel()` is `false`.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.BaseStream#sequential()
public interface SequentialContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `parallel().sequential().isParallel()` is `false`.
    @Test
    @DisplayName("sequential() makes the stream sequential")
    default void sequentialIsSequential() {
        assertFalse(stream().parallel().sequential().isParallel(), "parallel().sequential().isParallel()");
    }

    /// Tests that `sequential()` keeps the elements.
    @Test
    @DisplayName("sequential() keeps the elements")
    default void sequentialKeepsTheElements() {
        assertSameElements(elements(), stream().sequential().toList(), ordered(), "sequential()");
    }
}
