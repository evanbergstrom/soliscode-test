/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.collector;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.annotations.ConcurrencyTest;
import com.soliscode.test.annotations.VerySlow;
import com.soliscode.test.contract.support.CollectorContractSupport;

/// Contract for the [characteristics()][java.util.stream.Collector#characteristics()] method of a
/// [java.util.stream.Collector]: the set is immutable, and each characteristic it reports holds. A test of a
/// characteristic that is not reported returns at once: not reporting one that holds is no fault.
///
/// - **The set** "should be immutable". The contract reads "should" strictly: `add` of each characteristic throws
///   `UnsupportedOperationException`. Only `add` is tested, since `Collections.emptySet()`, which `Collectors` returns
///   for no characteristics, does nothing on `clear` or `remove`.
/// - **`IDENTITY_FINISH`**: "the finisher function is the identity function and can be elided". The finisher must
///   return its argument itself.
/// - **`UNORDERED`**: "the collection operation does not commit to preserving the encounter order of input
///   elements". The contract reads the permission it gives the stream as a promise the collector must keep: the
///   elements reversed, and rotated by one, give a result equivalent, ignoring order, to the elements in order.
/// - **`CONCURRENT`**: "the result container can support the accumulator function being called concurrently with
///   the same result container from multiple threads". Threads accumulating into one container must give a result
///   equivalent, ignoring order, to one thread's. Order is ignored even for a collector that is not `UNORDERED`,
///   since the Javadoc lets such a collector be evaluated concurrently only on an unordered source.
///
/// The concurrency test is the one in a contract that is not a `ThreadSafe*Contract`: a collector claims thread
/// safety only through a characteristic, which this contract tests beside the other two.
///
/// It is not `contract.spliterator.CharacteristicsContract`, which tests a spliterator's.
///
/// @param <T> the type of the elements
/// @param <R> the type of the result
/// @since 0.1.8
/// @see java.util.stream.Collector.Characteristics
public interface CharacteristicsContract<T extends @Nullable Object, R extends @Nullable Object>
        extends CollectorContractSupport<T, R> {

    /// Tests that `add` of each characteristic to `characteristics()` throws `UnsupportedOperationException`.
    @Test
    @DisplayName("characteristics() is unmodifiable")
    default void characteristicsAreUnmodifiable() {
        CollectorChecks.characteristicsAreUnmodifiable(collector());
    }

    /// Tests that the finisher returns its argument, where the collector reports `IDENTITY_FINISH`.
    @Test
    @DisplayName("IDENTITY_FINISH holds where it is reported")
    default void identityFinishHoldsWhereReported() {
        CollectorChecks.identityFinish(this, collector());
    }

    /// Tests that the result ignores the encounter order, where the collector reports `UNORDERED`.
    @Test
    @DisplayName("UNORDERED holds where it is reported")
    default void unorderedHoldsWhereReported() {
        CollectorChecks.unordered(this, collector());
    }

    /// Tests that threads accumulating into one container give one thread's result, ignoring order, where the
    /// collector reports `CONCURRENT`. It runs [CollectorContractSupport#concurrentElements()] through a
    /// [com.soliscode.test.safety.ContentionCoordinator], bounded in time, on two to four threads; each element is
    /// accumulated exactly once.
    @DisplayName("CONCURRENT holds where it is reported")
    @VerySlow
    @ConcurrencyTest
    default void concurrentHoldsWhereReported() {
        CollectorChecks.concurrent(this, collector());
    }
}
