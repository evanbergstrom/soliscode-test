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

/// Contract for the [allMatch(Predicate)][java.util.stream.Stream#allMatch(java.util.function.Predicate)] method of a
/// [java.util.stream.Stream]: whether every element matches; `true` for an empty stream; and, as a short-circuiting
/// operation, it ends on an infinite stream, which reads the Javadoc's "may" more strictly, as [LimitContract] says.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#allMatch(java.util.function.Predicate)
public interface AllMatchContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests `allMatch` with a predicate every element matches, and with one some do not.
    @Test
    @DisplayName("allMatch() is whether every element matches")
    default void allMatchIsWhetherAllMatch() {
        List<T> elements = elements();
        assertTrue(stream().allMatch(e -> rank(elements, e) >= 0), "allMatch(rank is not negative)");
        assertFalse(stream().allMatch(e -> rank(elements, e) != 1), "allMatch(rank is not 1)");
    }

    /// Tests that `allMatch` of an empty stream is `true`.
    @Test
    @DisplayName("allMatch() of an empty stream is true")
    default void allMatchOfAnEmptyStreamIsTrue() {
        assertTrue(stream().filter(e -> false).allMatch(e -> false), "allMatch(e -> false) of an empty stream");
    }

    /// Tests that `allMatch(e -> false)` of an infinite stream ends, `false`.
    @Test
    @DisplayName("allMatch() ends on an infinite stream")
    default void allMatchEndsOnAnInfiniteStream() {
        assertFalse(infinite(stream(), "allMatch(e -> false)").allMatch(e -> false),
                "allMatch(e -> false) of an infinite stream");
    }
}
