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
import static com.soliscode.test.contract.stream.StreamChecks.isSubMultiset;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the [skip(long)][java.util.stream.Stream#skip(long)] method of a [java.util.stream.Stream]: it is lazy,
/// it drops the first `n` elements of an ordered stream (any `n` of an unordered one), and it refuses a negative count.
///
/// It reads the Javadoc more loosely in one place, and says so: a negative count may be refused when `skip` is called
/// or by the terminal operation.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#skip(long)
public interface SkipContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `skip` reads nothing before a terminal operation runs: a `peek` before it is not called.
    @Test
    @DisplayName("skip() is lazy")
    default void skipIsLazy() {
        assertLazy(stream(), (s, called) -> s.peek(e -> called.run()).skip(1), "skip");
    }

    /// Tests `skip(n)` for `n` of 0, 1, the size less one, the size and the size plus one.
    @Test
    @DisplayName("skip() drops the first elements")
    default void skipDropsTheFirstElements() {
        List<T> elements = elements();
        int size = elements.size();
        for (final int n : new int[] {0, 1, size - 1, size, size + 1}) {
            List<T> skipped = stream().skip(n).toList();
            if (ordered()) {
                assertEquals(elements.subList(Math.min(n, size), size), skipped, () -> "skip(" + n + ")");
            } else {
                assertEquals(Math.max(0, size - n), skipped.size(), () -> "skip(" + n + ") gave " + skipped);
                assertTrue(isSubMultiset(skipped, elements), () -> "skip(" + n + ") gave " + skipped
                        + ", which is not among " + elements);
            }
        }
    }

    /// Tests that `skip(-1)` throws `IllegalArgumentException`, by the terminal operation at the latest.
    @Test
    @DisplayName("skip() refuses a negative count")
    default void skipRefusesANegativeCount() {
        assertThrows(IllegalArgumentException.class, () -> stream().skip(-1).toList(), "skip(-1)");
    }
}
