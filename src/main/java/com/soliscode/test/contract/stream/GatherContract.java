/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Gatherer;
import java.util.stream.Gatherers;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertLazy;
import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the [gather(Gatherer)][java.util.stream.Stream#gather(java.util.stream.Gatherer)] method of a
/// [java.util.stream.Stream]: it is lazy, and gives the gatherer's results for the elements, in encounter order where
/// the stream is ordered; for an unordered one, the windows' elements are the stream's in any order, and the windows
/// are pairs but, for an odd number of elements, one.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#gather(java.util.stream.Gatherer)
public interface GatherContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `gather` calls its gatherer only once a terminal operation runs.
    @Test
    @DisplayName("gather() is lazy")
    default void gatherIsLazy() {
        assertLazy(stream(), (s, called) -> s.gather(Gatherer.<T, T>of((state, e, downstream) -> {
            called.run();
            return downstream.push(e);
        })), "gather");
    }

    /// Tests that `gather(Gatherers.windowFixed(2))` gives the elements in pairs, the last alone if their number is
    /// odd; for an unordered stream, the pairs' elements are the stream's, in any order.
    @Test
    @DisplayName("gather() applies the gatherer")
    default void gatherAppliesTheGatherer() {
        List<T> elements = elements();
        List<List<T>> windows = stream().gather(Gatherers.<T>windowFixed(2)).toList();
        if (ordered()) {
            List<List<T>> pairs = new ArrayList<>();
            for (int i = 0; i < elements.size(); i += 2) {
                pairs.add(new ArrayList<>(elements.subList(i, Math.min(i + 2, elements.size()))));
            }
            assertEquals(pairs, windows, "gather(windowFixed(2))");
        } else {
            List<T> flat = new ArrayList<>();
            windows.forEach(flat::addAll);
            assertSameElements(elements, flat, false, "gather(windowFixed(2))");
            long singles = windows.stream().filter(w -> w.size() == 1).count();
            assertTrue(windows.stream().allMatch(w -> w.size() == 1 || w.size() == 2)
                    && singles == elements.size() % 2, () -> "gather(windowFixed(2)) gave windows " + windows
                    + ": all pairs but, for an odd number of elements, one");
        }
    }
}
