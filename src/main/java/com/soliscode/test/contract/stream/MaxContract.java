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
import static com.soliscode.test.contract.stream.StreamChecks.highestRanked;
import static com.soliscode.test.contract.stream.StreamChecks.rank;
import static org.junit.jupiter.api.Assertions.assertEquals;

/// Contract for the [max(Comparator)][java.util.stream.Stream#max(java.util.Comparator)] method of a
/// [java.util.stream.Stream]: it gives the greatest element by the comparator, a `NullPointerException` where that is
/// `null`, and nothing for an empty stream.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#max(java.util.Comparator)
public interface MaxContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `max(by rank)` gives the highest-ranked element.
    @Test
    @DisplayName("max() gives the greatest element")
    default void maxIsTheGreatest() {
        List<T> elements = elements();
        assertSelects(highestRanked(elements), () -> stream().max(Comparator.comparingInt(e -> rank(elements, e))),
                "max(by rank)");
    }

    /// Tests that `max` of an empty stream is empty.
    @Test
    @DisplayName("max() of an empty stream is empty")
    default void maxOfAnEmptyStreamIsEmpty() {
        assertEquals(Optional.empty(), stream().filter(e -> false).max(Comparator.comparingInt(e -> 0)),
                "max() of an empty stream");
    }
}
