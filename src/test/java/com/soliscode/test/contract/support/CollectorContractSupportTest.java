/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.support;

import java.util.List;
import java.util.Set;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import com.soliscode.test.breakable.BreakableCollector;
import com.soliscode.test.contract.collector.CollectorContract;
import com.soliscode.test.provider.CollectorProvider;
import com.soliscode.test.provider.CollectorProviders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Tests for `CollectorContractSupport`: its checks of a hand-written provider, and the equivalence it picks by the
/// collector's characteristics.
///
/// @see CollectorContractSupport
@DisplayName("Tests for CollectorContractSupport")
public class CollectorContractSupportTest {

    /// Default constructor.
    public CollectorContractSupportTest() {
        super();
    }

    /// A contract on a provider, with the support's defaults.
    private static <T, R> CollectorContract<T, R> bare(final CollectorProvider<T, R> provider) {
        return () -> provider;
    }

    /// A provider of a collector, which may be null, and lists, which may be bad.
    private static CollectorProvider<Integer, List<Integer>> handWritten(
            final @Nullable Collector<Integer, ?, List<Integer>> collector, final @Nullable List<Integer> elements,
            final @Nullable List<Integer> concurrentElements) {
        return new CollectorProvider<>() {
            @Override
            public Collector<Integer, ?, List<Integer>> collector() {
                return collector;
            }

            @Override
            public List<Integer> elements() {
                return elements;
            }

            @Override
            public List<Integer> concurrentElements() {
                return concurrentElements;
            }
        };
    }

    private static void assertProviderAtFault(final Runnable call) {
        AssertionFailedError error = assertThrows(AssertionFailedError.class, call::run);
        assertTrue(error.getMessage().contains("the collector provider is at fault"), error.getMessage());
    }

    @Test
    @DisplayName("A provider that gives no collector, no list or fewer than two elements is blamed")
    void badProvidersAreBlamed() {
        List<Integer> two = List.of(1, 2);
        assertProviderAtFault(() -> bare(handWritten(null, two, two)).collector());
        assertProviderAtFault(() -> bare(handWritten(Collectors.toList(), null, two)).elements());
        assertProviderAtFault(() -> bare(handWritten(Collectors.toList(), List.of(1), two)).elements());
        assertProviderAtFault(() -> bare(handWritten(Collectors.toList(), two, null)).concurrentElements());
        assertProviderAtFault(() -> bare(handWritten(Collectors.toList(), two, List.of())).concurrentElements());
    }

    @Test
    @DisplayName("A good provider's collector and lists are returned as given")
    void goodProviderPasses() {
        CollectorContract<Integer, List<Integer>> contract = bare(handWritten(Collectors.toList(), List.of(1, 2),
                List.of(3, 4, 5)));
        assertEquals(List.of(1, 2), contract.elements());
        assertEquals(List.of(3, 4, 5), contract.concurrentElements());
    }

    @Test
    @DisplayName("By default, results are compared with equals, even ignoring order")
    void defaultEquivalenceIsEquals() {
        CollectorContract<Integer, List<Integer>> contract = bare(CollectorProviders.of(Collectors.toList(),
                List.of(1, 2)));
        assertTrue(contract.resultsAreEquivalentIgnoringOrder(List.of(1, 2), List.of(1, 2)));
        assertFalse(contract.resultsAreEquivalentIgnoringOrder(List.of(1, 2), List.of(2, 1)));
    }

    @Test
    @DisplayName("resultsAreEquivalent uses the relaxed equivalence only for an UNORDERED collector")
    void equivalenceFollowsUnordered() {
        CollectorContract<Integer, List<Integer>> contract = new CollectorContract<>() {
            @Override
            public CollectorProvider<Integer, List<Integer>> collectorProvider() {
                return CollectorProviders.of(Collectors.toList(), List.of(1, 2));
            }

            @Override
            public boolean resultsAreEquivalentIgnoringOrder(final List<Integer> a, final List<Integer> b) {
                return Set.copyOf(a).equals(Set.copyOf(b));
            }
        };
        Collector<Integer, ?, List<Integer>> ordered = Collectors.toList();
        Collector<Integer, ?, List<Integer>> unordered = new BreakableCollector<>(Collectors.<Integer>toList(),
                Set.of(BreakableCollector.CHARACTERISTICS_REPORT_UNORDERED));
        assertFalse(contract.resultsAreEquivalent(ordered, List.of(1, 2), List.of(2, 1)));
        assertTrue(contract.resultsAreEquivalent(unordered, List.of(1, 2), List.of(2, 1)));
    }
}
