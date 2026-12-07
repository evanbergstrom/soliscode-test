/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.collector;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.CollectorContractSupport;

/// Contract for the [combiner()][java.util.stream.Collector#combiner()] method of a [java.util.stream.Collector]:
/// the identity and associativity constraints of the Javadoc.
///
/// - **Identity:** "for a partially accumulated result `a` that is the result of any series of accumulator and
///   combiner invocations, `a` must be equivalent to `combiner.apply(a, supplier.get())`". It is tested for every
///   prefix of the provider's elements, and for every combination of a prefix and its suffix.
/// - **Associativity:** "splitting the computation must produce an equivalent result". The Javadoc shows it with two
///   non-empty parts; the contract reads it more strictly, at every split of the elements, the empty prefix and
///   suffix included.
///
/// Results are compared as the Javadoc says: by `equals`, or, for an `UNORDERED` collector, by
/// [CollectorContractSupport#resultsAreEquivalentIgnoringOrder]. Two results that are compared are built from
/// containers made alike, so that a combiner that changes its first argument, as the JDK's do, hides no fault.
///
/// @param <T> the type of the elements
/// @param <R> the type of the result
/// @since 0.1.8
/// @see java.util.stream.Collector#combiner()
public interface CombinerContract<T extends @Nullable Object, R extends @Nullable Object>
        extends CollectorContractSupport<T, R> {

    /// Tests the identity constraint: a result combined with an empty container is equivalent to the result.
    @Test
    @DisplayName("combiner() with an empty container keeps the result")
    default void combinerWithAnEmptyContainerKeepsTheResult() {
        CollectorChecks.identity(this, collector());
    }

    /// Tests the associativity constraint: the elements accumulated in two parts and combined give a result
    /// equivalent to the elements accumulated into one container, at every split.
    @Test
    @DisplayName("combiner() of split results gives the unsplit result")
    default void combinerOfSplitResultsGivesTheUnsplitResult() {
        CollectorChecks.associativity(this, collector());
    }
}
