/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertEnds;
import static com.soliscode.test.contract.stream.StreamChecks.assertSelectsAMember;
import static com.soliscode.test.contract.stream.StreamChecks.infinite;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the [findAny()][java.util.stream.Stream#findAny()] method of a [java.util.stream.Stream]: some element,
/// which one being "explicitly nondeterministic", a `NullPointerException` where the element selected is `null`,
/// nothing for an empty stream; and, as a short-circuiting operation, it ends on an infinite stream, which reads the
/// Javadoc's "may" more strictly, as [LimitContract] says.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#findAny()
public interface FindAnyContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `findAny()` gives an element of the stream.
    @Test
    @DisplayName("findAny() gives some element")
    default void findAnyGivesSomeElement() {
        assertSelectsAMember(elements(), () -> stream().findAny(), "findAny()");
    }

    /// Tests that `findAny()` of an empty stream is empty.
    @Test
    @DisplayName("findAny() of an empty stream is empty")
    default void findAnyOfAnEmptyStreamIsEmpty() {
        assertEquals(Optional.empty(), stream().filter(e -> false).findAny(), "findAny() of an empty stream");
    }

    /// Tests that `findAny()` of an infinite stream ends.
    @Test
    @DisplayName("findAny() ends on an infinite stream")
    default void findAnyEndsOnAnInfiniteStream() {
        assertEnds(() -> assertTrue(infinite(stream(), "findAny()").findAny().isPresent(),
                "findAny() of an infinite stream"), elements());
    }
}
