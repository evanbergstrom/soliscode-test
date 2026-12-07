/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static com.soliscode.test.contract.stream.StreamChecks.assertSelects;
import static com.soliscode.test.contract.stream.StreamChecks.assertSelectsFirst;
import static com.soliscode.test.contract.stream.StreamChecks.distinct;
import static com.soliscode.test.contract.stream.StreamChecks.highestRanked;
import static com.soliscode.test.contract.stream.StreamChecks.rank;
import static com.soliscode.test.contract.stream.StreamChecks.sorted;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the [parallel()][java.util.stream.BaseStream#parallel()] method of a [java.util.stream.Stream]: it
/// returns "an equivalent stream that is parallel": one with the same elements, whose `isParallel()` is `true`, and
/// whose operations that do not depend on order give what they give sequentially. Each parallel result is compared with
/// the result the contract computes from the provider's elements, not with the stream's own sequential result. A
/// parallel stream runs on the common `ForkJoinPool`, the JDK's threads; which threads is not tested. `findFirst` is
/// read as [FindFirstContract] reads it.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.BaseStream#parallel()
public interface ParallelContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `sequential().parallel().isParallel()` is `true`.
    @Test
    @DisplayName("parallel() makes the stream parallel")
    default void parallelIsParallel() {
        assertTrue(stream().sequential().parallel().isParallel(), "sequential().parallel().isParallel()");
    }

    /// Tests that `parallel()` keeps the elements.
    @Test
    @DisplayName("parallel() keeps the elements")
    default void parallelKeepsTheElements() {
        assertSameElements(elements(), stream().parallel().toList(), ordered(), "parallel()");
    }

    /// Tests that a parallel stream's `count`, `collect(toList())`, `distinct`, `sorted`, `min`, `max`, matches and
    /// `findFirst` give the results the contract expects of them.
    @Test
    @DisplayName("parallel() gives the results a sequential stream gives")
    default void parallelGivesTheExpectedResults() {
        List<T> elements = elements();
        Comparator<T> byRank = Comparator.comparingInt(e -> rank(elements, e));
        assertEquals(elements.size(), parallel().count(), "parallel().count()");
        assertSameElements(elements, parallel().collect(Collectors.toList()), ordered(),
                "parallel().collect(toList())");
        assertSameElements(distinct(elements), parallel().flatMap(e -> Stream.of(e, e)).distinct().toList(),
                ordered(), "parallel().flatMap(e -> Stream.of(e, e)).distinct()");
        assertSameElements(sorted(elements, byRank.reversed()), parallel().sorted(byRank.reversed()).toList(), true,
                "parallel().sorted(by descending rank)");
        assertSelects(elements.getFirst(), () -> parallel().min(byRank), "parallel().min(by rank)");
        assertSelects(highestRanked(elements), () -> parallel().max(byRank), "parallel().max(by rank)");
        assertTrue(parallel().anyMatch(e -> rank(elements, e) == 1), "parallel().anyMatch(rank is 1)");
        assertFalse(parallel().allMatch(e -> rank(elements, e) != 1), "parallel().allMatch(rank is not 1)");
        assertFalse(parallel().noneMatch(e -> rank(elements, e) == 1), "parallel().noneMatch(rank is 1)");
        if (ordered()) {
            assertSelectsFirst(elements, elements.getFirst(), parallel(), "parallel().findFirst()");
        }
    }

    /// A new stream under test, made parallel.
    ///
    /// @return the stream
    private Stream<T> parallel() {
        return stream().parallel();
    }
}
