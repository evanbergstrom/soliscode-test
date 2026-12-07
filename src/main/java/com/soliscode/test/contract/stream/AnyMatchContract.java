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

import static com.soliscode.test.contract.stream.StreamChecks.infinite;
import static com.soliscode.test.contract.stream.StreamChecks.rank;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the [anyMatch(Predicate)][java.util.stream.Stream#anyMatch(java.util.function.Predicate)] method of a
/// [java.util.stream.Stream]: whether some element matches; `false` for an empty stream; and, as a short-circuiting
/// operation, it ends on an infinite stream, which reads the Javadoc's "may" more strictly, as [LimitContract] says.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#anyMatch(java.util.function.Predicate)
public interface AnyMatchContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests `anyMatch` with a predicate some elements match, and with one none do.
    @Test
    @DisplayName("anyMatch() is whether some element matches")
    default void anyMatchIsWhetherSomeMatch() {
        List<T> elements = elements();
        assertTrue(stream().anyMatch(e -> rank(elements, e) == 1), "anyMatch(rank is 1)");
        assertFalse(stream().anyMatch(e -> rank(elements, e) < 0), "anyMatch(rank is negative)");
    }

    /// Tests that `anyMatch` of an empty stream is `false`.
    @Test
    @DisplayName("anyMatch() of an empty stream is false")
    default void anyMatchOfAnEmptyStreamIsFalse() {
        assertFalse(stream().filter(e -> false).anyMatch(e -> true), "anyMatch(e -> true) of an empty stream");
    }

    /// Tests that `anyMatch(e -> true)` of an infinite stream ends, `true`.
    @Test
    @DisplayName("anyMatch() ends on an infinite stream")
    default void anyMatchEndsOnAnInfiniteStream() {
        assertTrue(infinite(stream(), "anyMatch(e -> true)").anyMatch(e -> true),
                "anyMatch(e -> true) of an infinite stream");
    }
}
