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
import static com.soliscode.test.contract.stream.StreamChecks.distinct;
import static com.soliscode.test.contract.stream.StreamChecks.frequency;
import static com.soliscode.test.contract.stream.StreamChecks.isSubMultiset;
import static com.soliscode.test.contract.stream.StreamChecks.rank;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the [dropWhile(Predicate)][java.util.stream.Stream#dropWhile(java.util.function.Predicate)] method of a
/// [java.util.stream.Stream]: it is lazy; for an ordered stream it drops the longest prefix of elements that match and
/// keeps the rest; for an unordered one, it drops only elements that match, as the Javadoc allows, so every element
/// that does not match is kept.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#dropWhile(java.util.function.Predicate)
public interface DropWhileContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `dropWhile` calls its predicate only once a terminal operation runs.
    @Test
    @DisplayName("dropWhile() is lazy")
    default void dropWhileIsLazy() {
        assertLazy(stream(), (s, called) -> s.dropWhile(e -> {
            called.run();
            return false;
        }), "dropWhile");
    }

    /// Tests `dropWhile(rank is not 1)`: the elements from the first of rank 1, where ordered.
    @Test
    @DisplayName("dropWhile() drops the longest prefix that matches")
    default void dropWhileDropsThePrefix() {
        List<T> elements = elements();
        List<T> kept = stream().dropWhile(e -> rank(elements, e) != 1).toList();
        if (ordered()) {
            int first = 0;
            while (rank(elements, elements.get(first)) != 1) {
                first++;
            }
            assertEquals(new ArrayList<>(elements.subList(first, elements.size())), kept,
                    "dropWhile(rank is not 1)");
        } else {
            T one = distinct(elements).get(1);
            assertTrue(isSubMultiset(kept, elements) && frequency(kept, one) == frequency(elements, one),
                    () -> "dropWhile(rank is not 1) gave " + kept + ", which drops an element that does not match");
        }
    }

    /// Tests that `dropWhile(e -> true)` drops every element and `dropWhile(e -> false)` none, as the Javadoc says
    /// of any stream, ordered or not: on the stream and on its `unordered()`.
    @Test
    @DisplayName("dropWhile() drops all when all match and none when none do")
    default void dropWhileWhenAllOrNoneMatch() {
        List<T> elements = elements();
        assertEquals(List.of(), stream().dropWhile(e -> true).toList(), "dropWhile(e -> true)");
        assertEquals(List.of(), stream().unordered().dropWhile(e -> true).toList(),
                "unordered().dropWhile(e -> true)");
        assertSameElements(elements, stream().dropWhile(e -> false).toList(), ordered(), "dropWhile(e -> false)");
        assertSameElements(elements, stream().unordered().dropWhile(e -> false).toList(), false,
                "unordered().dropWhile(e -> false)");
    }
}
