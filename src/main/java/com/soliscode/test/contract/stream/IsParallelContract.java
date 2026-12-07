/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the [isParallel()][java.util.stream.BaseStream#isParallel()] method of a [java.util.stream.Stream]. It
/// is read only after `parallel()` (here) and `sequential()` ([SequentialContract]): `Collection.parallelStream()`
/// returns "a possibly parallel" stream, so what the provider's stream answers is not tested.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.BaseStream#isParallel()
public interface IsParallelContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `parallel().isParallel()` is `true`.
    @Test
    @DisplayName("isParallel() is true after parallel()")
    default void isParallelAfterParallel() {
        assertTrue(stream().parallel().isParallel(), "parallel().isParallel()");
    }
}
