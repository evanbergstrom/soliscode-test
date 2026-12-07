/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertSelects;
import static com.soliscode.test.contract.stream.StreamChecks.rank;
import static org.junit.jupiter.api.Assertions.assertEquals;

/// Contract for the [min(Comparator)][java.util.stream.Stream#min(java.util.Comparator)] method of a
/// [java.util.stream.Stream]: it gives the least element by the comparator, a `NullPointerException` where that is
/// `null`, and nothing for an empty stream.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#min(java.util.Comparator)
public interface MinContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `min(by rank)` gives the lowest-ranked element.
    @Test
    @DisplayName("min() gives the least element")
    default void minIsTheLeast() {
        List<T> elements = elements();
        assertSelects(elements.getFirst(), () -> stream().min(Comparator.comparingInt(e -> rank(elements, e))),
                "min(by rank)");
    }

    /// Tests that `min` of an empty stream is empty.
    @Test
    @DisplayName("min() of an empty stream is empty")
    default void minOfAnEmptyStreamIsEmpty() {
        assertEquals(Optional.empty(), stream().filter(e -> false).min(Comparator.comparingInt(e -> 0)),
                "min() of an empty stream");
    }
}
