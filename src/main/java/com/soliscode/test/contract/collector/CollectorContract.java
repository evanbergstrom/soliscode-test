/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.collector;

import org.jspecify.annotations.Nullable;

/// **Contract for the [java.util.stream.Collector] interface.**
///
/// A test class implements it with a [com.soliscode.test.provider.CollectorProvider] of the collector under test and
/// the elements it collects; JUnit runs its test methods as the class's own. Where the collector reports `UNORDERED`
/// or `CONCURRENT` and its result's `equals` sees an order it does not promise, as `Collectors.groupingByConcurrent`'s
/// lists do, or as a list from a `CONCURRENT` collector that is not `UNORDERED` does, the class overrides
/// [com.soliscode.test.contract.support.CollectorContractSupport#resultsAreEquivalentIgnoringOrder(Object, Object)]:
/// threads accumulating into one container do not keep the elements' order.
///
/// It tests `supplier()` ([SupplierContract]), the identity and associativity constraints on `combiner()`
/// ([CombinerContract]), `characteristics()` and the characteristics it reports ([CharacteristicsContract], whose
/// test of `CONCURRENT` is a `@ConcurrencyTest`), and that a sequential and a parallel stream collect equivalent
/// results ([ParallelCollectContract]); each says how it reads the Javadoc.
///
/// It reads the Javadoc more loosely in three places:
/// - The constraints on libraries that reduce with a collector (a result passed only to the collector's own
///   functions, never used after it is passed to the combiner or finisher, thread confinement for a collector that is
///   not concurrent) are not tested: they bind `Stream`, not the collector.
/// - Nulls are not tested: the Javadoc says nothing of null elements. A provider may give null elements where its
///   collector permits them.
/// - `Collector.of(...)`, a static method, is not tested: it consults no collector under test.
///
/// ## Usage Examples
/// ```java
/// class ToListTest extends AbstractTest implements CollectorContract<Integer, List<Integer>> {
///     @Override
///     public CollectorProvider<Integer, List<Integer>> collectorProvider() {
///         return CollectorProviders.of(Collectors.toList(), List.of(3, 1, 4, 5, 9, 2, 6, 8));
///     }
/// }
/// ```
///
/// @param <T> the type of the elements
/// @param <R> the type of the result
/// @since 0.1.8
/// @see java.util.stream.Collector
public interface CollectorContract<T extends @Nullable Object, R extends @Nullable Object>
        extends SupplierContract<T, R>, CombinerContract<T, R>, CharacteristicsContract<T, R>,
        ParallelCollectContract<T, R> {
}
