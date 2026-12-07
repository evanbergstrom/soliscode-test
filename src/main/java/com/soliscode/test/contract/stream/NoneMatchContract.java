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

/// Contract for the [noneMatch(Predicate)][java.util.stream.Stream#noneMatch(java.util.function.Predicate)] method of a
/// [java.util.stream.Stream]: whether no element matches; `true` for an empty stream; and, as a short-circuiting
/// operation, it ends on an infinite stream, which reads the Javadoc's "may" more strictly, as [LimitContract] says.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#noneMatch(java.util.function.Predicate)
public interface NoneMatchContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests `noneMatch` with a predicate no element matches, and with one some but not all do.
    @Test
    @DisplayName("noneMatch() is whether no element matches")
    default void noneMatchIsWhetherNoneMatch() {
        List<T> elements = elements();
        assertTrue(stream().noneMatch(e -> rank(elements, e) < 0), "noneMatch(rank is negative)");
        assertFalse(stream().noneMatch(e -> rank(elements, e) == 1), "noneMatch(rank is 1)");
    }

    /// Tests that `noneMatch` of an empty stream is `true`.
    @Test
    @DisplayName("noneMatch() of an empty stream is true")
    default void noneMatchOfAnEmptyStreamIsTrue() {
        assertTrue(stream().filter(e -> false).noneMatch(e -> true), "noneMatch(e -> true) of an empty stream");
    }

    /// Tests that `noneMatch(e -> true)` of an infinite stream ends, `false`.
    @Test
    @DisplayName("noneMatch() ends on an infinite stream")
    default void noneMatchEndsOnAnInfiniteStream() {
        assertFalse(infinite(stream(), "noneMatch(e -> true)").noneMatch(e -> true),
                "noneMatch(e -> true) of an infinite stream");
    }
}
