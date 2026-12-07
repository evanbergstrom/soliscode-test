/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.collector;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;

import com.soliscode.test.AbstractTest;
import com.soliscode.test.provider.CollectorProvider;
import com.soliscode.test.provider.CollectorProviders;

/// `CollectorContract` run by JUnit on `Collectors.groupingByConcurrent(i -> i % 3)`, as a user's test class runs it.
/// The collector is `UNORDERED` and `CONCURRENT`, and its groups are lists, whose `equals` sees order: so the class
/// compares the groups as multisets.
@DisplayName("CollectorContract on Collectors.groupingByConcurrent(i -> i % 3)")
public class GroupingByConcurrentCollectorTest extends AbstractTest
        implements CollectorContract<Integer, ConcurrentMap<Integer, List<Integer>>> {

    /// The elements of the concurrency test: 0 to 9,999.
    static final List<Integer> CONCURRENT_ELEMENTS = IntStream.range(0, 10_000).boxed().toList();

    /// Default constructor.
    public GroupingByConcurrentCollectorTest() {
        super();
    }

    @Override
    public CollectorProvider<Integer, ConcurrentMap<Integer, List<Integer>>> collectorProvider() {
        return CollectorProviders.of(Collectors.groupingByConcurrent(i -> i % 3), ToListCollectorTest.ELEMENTS,
                CONCURRENT_ELEMENTS);
    }

    @Override
    public boolean resultsAreEquivalentIgnoringOrder(final ConcurrentMap<Integer, List<Integer>> a,
                                                     final ConcurrentMap<Integer, List<Integer>> b) {
        return groupsAreEqualAsMultisets(a, b);
    }

    /// Whether two maps of groups have the same keys, and each key's two groups the same elements, each as many
    /// times, in any order.
    ///
    /// @param a one map
    /// @param b the other
    /// @param <K> the type of the keys
    /// @param <V> the type of the elements
    /// @return whether they are equal as multisets
    static <K, V> boolean groupsAreEqualAsMultisets(final Map<K, List<V>> a, final Map<K, List<V>> b) {
        if (!a.keySet().equals(b.keySet())) {
            return false;
        }
        for (final Map.Entry<K, List<V>> e : a.entrySet()) {
            if (!Objects.equals(counts(e.getValue()), counts(b.get(e.getKey())))) {
                return false;
            }
        }
        return true;
    }

    private static <V> Map<V, Integer> counts(final List<V> elements) {
        Map<V, Integer> counts = new HashMap<>();
        for (final V v : elements) {
            counts.merge(v, 1, Integer::sum);
        }
        return counts;
    }
}
