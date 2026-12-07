/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertEnds;
import static com.soliscode.test.contract.stream.StreamChecks.assertSelectsAMember;
import static com.soliscode.test.contract.stream.StreamChecks.assertSelectsFirst;
import static com.soliscode.test.contract.stream.StreamChecks.infinite;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the [findFirst()][java.util.stream.Stream#findFirst()] method of a [java.util.stream.Stream]: the first
/// element of an ordered stream (any element of an unordered one), a `NullPointerException` where the element selected
/// is `null`, nothing for an empty stream; and, as a short-circuiting operation, it ends on an infinite stream, which
/// reads the Javadoc's "may" more strictly, as [LimitContract] says.
///
/// It reads the Javadoc more loosely in one place, and says so: where the stream is parallel and the elements hold
/// `null`, a `NullPointerException` is accepted in place of the first element, since JDK 25's parallel `findFirst`
/// throws it when an element other than the one selected is `null`.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#findFirst()
public interface FindFirstContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `findFirst()` gives the first element, or, unordered, some element.
    @Test
    @DisplayName("findFirst() gives the first element")
    default void findFirstGivesTheFirstElement() {
        List<T> elements = elements();
        if (ordered()) {
            assertSelectsFirst(elements, elements.getFirst(), stream(), "findFirst()");
        } else {
            assertSelectsAMember(elements, () -> stream().findFirst(), "findFirst()");
        }
    }

    /// Tests that `findFirst()` of an empty stream is empty.
    @Test
    @DisplayName("findFirst() of an empty stream is empty")
    default void findFirstOfAnEmptyStreamIsEmpty() {
        assertEquals(Optional.empty(), stream().filter(e -> false).findFirst(), "findFirst() of an empty stream");
    }

    /// Tests that `findFirst()` of an infinite stream ends.
    @Test
    @DisplayName("findFirst() ends on an infinite stream")
    default void findFirstEndsOnAnInfiniteStream() {
        assertEnds(() -> assertTrue(infinite(stream(), "findFirst()").findFirst().isPresent(),
                "findFirst() of an infinite stream"), elements());
    }
}
