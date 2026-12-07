/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertLazy;
import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static com.soliscode.test.contract.stream.StreamChecks.infinite;
import static com.soliscode.test.contract.stream.StreamChecks.isSubMultiset;
import static com.soliscode.test.contract.stream.StreamChecks.matching;
import static com.soliscode.test.contract.stream.StreamChecks.rank;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the [takeWhile(Predicate)][java.util.stream.Stream#takeWhile(java.util.function.Predicate)] method of a
/// [java.util.stream.Stream]: it is lazy; for an ordered stream it gives the longest prefix of elements that match; for
/// an unordered one, some of the elements that match, as the Javadoc allows; and, as a short-circuiting operation, it
/// ends on an infinite stream, made sequential, which reads the Javadoc's "may" more strictly, as [LimitContract]
/// says, and for the same reason made sequential.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#takeWhile(java.util.function.Predicate)
public interface TakeWhileContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `takeWhile` calls its predicate only once a terminal operation runs.
    @Test
    @DisplayName("takeWhile() is lazy")
    default void takeWhileIsLazy() {
        assertLazy(stream(), (s, called) -> s.takeWhile(e -> {
            called.run();
            return true;
        }), "takeWhile");
    }

    /// Tests `takeWhile(rank is not 1)`: the elements before the first of rank 1, where ordered.
    @Test
    @DisplayName("takeWhile() keeps the longest prefix that matches")
    default void takeWhileKeepsThePrefix() {
        List<T> elements = elements();
        List<T> taken = stream().takeWhile(e -> rank(elements, e) != 1).toList();
        if (ordered()) {
            List<T> prefix = new ArrayList<>();
            for (final T e : elements) {
                if (rank(elements, e) == 1) {
                    break;
                }
                prefix.add(e);
            }
            assertEquals(prefix, taken, "takeWhile(rank is not 1)");
        } else {
            assertTrue(isSubMultiset(taken, matching(elements, e -> rank(elements, e) != 1)),
                    () -> "takeWhile(rank is not 1) gave " + taken + ", not only elements that match");
        }
    }

    /// Tests that `takeWhile(e -> false)` of an infinite stream, made sequential, ends, with nothing.
    @Test
    @DisplayName("takeWhile() ends on an infinite stream")
    default void takeWhileEndsOnAnInfiniteStream() {
        assertEquals(List.of(), infinite(stream().sequential(), "takeWhile(e -> false)").takeWhile(e -> false)
                .toList(), "takeWhile(e -> false) of an infinite stream");
    }

    /// Tests that `takeWhile(e -> true)` takes every element and `takeWhile(e -> false)` none, as the Javadoc says
    /// of any stream, ordered or not: on the stream and on its `unordered()`.
    @Test
    @DisplayName("takeWhile() takes all when all match and none when none do")
    default void takeWhileWhenAllOrNoneMatch() {
        List<T> elements = elements();
        assertSameElements(elements, stream().takeWhile(e -> true).toList(), ordered(), "takeWhile(e -> true)");
        assertSameElements(elements, stream().unordered().takeWhile(e -> true).toList(), false,
                "unordered().takeWhile(e -> true)");
        assertEquals(List.of(), stream().takeWhile(e -> false).toList(), "takeWhile(e -> false)");
        assertEquals(List.of(), stream().unordered().takeWhile(e -> false).toList(),
                "unordered().takeWhile(e -> false)");
    }
}
