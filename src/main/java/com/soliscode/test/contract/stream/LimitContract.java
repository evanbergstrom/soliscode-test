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
import static com.soliscode.test.contract.stream.StreamChecks.infinite;
import static com.soliscode.test.contract.stream.StreamChecks.isSubMultiset;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the [limit(long)][java.util.stream.Stream#limit(long)] method of a [java.util.stream.Stream]: it is
/// lazy, it keeps the first `maxSize` elements of an ordered stream (any `maxSize` of an unordered one), it refuses a
/// negative size, and, as a short-circuiting operation, it ends on an infinite stream.
///
/// It reads the Javadoc more strictly in one place, and says so: the Javadoc says a short-circuiting operation "may"
/// produce a finite stream from infinite input; the contract requires it of `limit`, on an infinite stream made by the
/// stream's own `flatMap`, made sequential first, since JDK 25's `limit` on a parallel unordered stream reads a whole
/// mapped stream before it gives an element. It reads it more loosely in another: a negative size may be refused when
/// `limit` is called or by the terminal operation.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#limit(long)
public interface LimitContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `limit` reads nothing before a terminal operation runs: a `peek` before it is not called.
    @Test
    @DisplayName("limit() is lazy")
    default void limitIsLazy() {
        assertLazy(stream(), (s, called) -> s.peek(e -> called.run()).limit(2), "limit");
    }

    /// Tests `limit(n)` for `n` of 0, 1, the size less one, the size and the size plus one.
    @Test
    @DisplayName("limit() keeps the first elements")
    default void limitKeepsTheFirstElements() {
        List<T> elements = elements();
        int size = elements.size();
        for (final int n : new int[] {0, 1, size - 1, size, size + 1}) {
            List<T> limited = stream().limit(n).toList();
            if (ordered()) {
                assertEquals(elements.subList(0, Math.min(n, size)), limited, () -> "limit(" + n + ")");
            } else {
                assertEquals(Math.min(n, size), limited.size(), () -> "limit(" + n + ") gave " + limited);
                assertTrue(isSubMultiset(limited, elements), () -> "limit(" + n + ") gave " + limited
                        + ", which is not among " + elements);
            }
        }
    }

    /// Tests that `limit(-1)` throws `IllegalArgumentException`, by the terminal operation at the latest.
    @Test
    @DisplayName("limit() refuses a negative size")
    default void limitRefusesANegativeSize() {
        assertThrows(IllegalArgumentException.class, () -> stream().limit(-1).toList(), "limit(-1)");
    }

    /// Tests that `limit(3)` of an infinite stream, made sequential, ends with three elements.
    @Test
    @DisplayName("limit() ends on an infinite stream")
    default void limitEndsOnAnInfiniteStream() {
        assertEquals(3, infinite(stream().sequential(), "limit(3)").limit(3).toList().size(),
                "limit(3) of an infinite stream");
    }
}
