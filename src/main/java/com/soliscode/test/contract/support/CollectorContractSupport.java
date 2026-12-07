/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.support;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collector;

import org.jspecify.annotations.Nullable;
import org.opentest4j.AssertionFailedError;

/// The base interface of the collector contracts: it gives them the collector under test and its elements, checked,
/// and the equivalence of two results that `Collector`'s Javadoc defines.
///
/// @param <T> the type of the elements
/// @param <R> the type of the result
/// @since 0.1.8
public interface CollectorContractSupport<T extends @Nullable Object, R extends @Nullable Object>
        extends CollectorProviderSupport<T, R> {

    /// The fewest elements a provider may give: two, so that there is a split with two non-empty parts.
    int MINIMUM_ELEMENTS = 2;

    /// Whether two results of the collector under test are equivalent when order is ignored: the relaxed equivalence
    /// that [Collector]'s Javadoc allows a collector that reports [Collector.Characteristics#UNORDERED] ("relaxed to
    /// allow for non-equality related to differences in order"). The contracts use it for such a collector, and for
    /// a result accumulated by several threads at once into a [Collector.Characteristics#CONCURRENT] collector's
    /// container; every other result is compared with `equals`.
    ///
    /// A test class overrides it where a result's `equals` sees order the collector does not promise: for
    /// `Collectors.groupingByConcurrent(classifier)`, whose groups are lists, it compares each group as a multiset; for
    /// a `CONCURRENT` collector to a list, it compares the lists as multisets, since threads accumulating into one
    /// container do not keep the elements' order.
    ///
    /// @param a one result
    /// @param b the other
    /// @return `Objects.equals(a, b)` unless overridden
    default boolean resultsAreEquivalentIgnoringOrder(final R a, final R b) {
        return Objects.equals(a, b);
    }

    /// Returns the provider's collector, checked: a provider that gives none fails the test with a message that says
    /// the provider, not the collector, is at fault.
    ///
    /// @return the collector under test
    default Collector<T, ?, R> collector() {
        @Nullable Collector<T, ?, R> collector = collectorProvider().collector();
        if (collector == null) {
            throw new AssertionFailedError("the collector provider is at fault: it gave no collector");
        }
        return collector;
    }

    /// Returns the provider's elements, checked: at least [#MINIMUM_ELEMENTS].
    ///
    /// @return the elements
    default List<T> elements() {
        return checkedElements(collectorProvider().elements(), "elements()");
    }

    /// Returns the provider's elements of the concurrency test, checked: at least [#MINIMUM_ELEMENTS].
    ///
    /// @return the elements
    default List<T> concurrentElements() {
        return checkedElements(collectorProvider().concurrentElements(), "concurrentElements()");
    }

    /// Whether two results of a collector are equivalent, as [Collector]'s Javadoc defines it: by `equals`, or, for a
    /// collector that reports [Collector.Characteristics#UNORDERED], by [#resultsAreEquivalentIgnoringOrder].
    ///
    /// @param collector the collector that gave them
    /// @param a one result
    /// @param b the other
    /// @return whether they are equivalent
    default boolean resultsAreEquivalent(final Collector<T, ?, R> collector, final R a, final R b) {
        return collector.characteristics().contains(Collector.Characteristics.UNORDERED)
                ? resultsAreEquivalentIgnoringOrder(a, b)
                : Objects.equals(a, b);
    }

    private static <T extends @Nullable Object> List<T> checkedElements(final @Nullable List<T> elements,
                                                                        final String name) {
        if (elements == null) {
            throw new AssertionFailedError("the collector provider is at fault: its " + name + " gave no list");
        }
        if (elements.size() < MINIMUM_ELEMENTS) {
            throw new AssertionFailedError("the collector provider is at fault: its " + name + " gave "
                    + elements.size() + " elements, and a collector contract needs at least " + MINIMUM_ELEMENTS);
        }
        return elements;
    }
}
