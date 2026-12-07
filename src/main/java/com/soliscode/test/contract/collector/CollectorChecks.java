/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.collector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import java.util.stream.Collector;

import org.jspecify.annotations.Nullable;

import com.soliscode.test.contract.support.CollectorContractSupport;
import com.soliscode.test.safety.ContentionCoordinator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// The checks the collector contracts share. Each takes the collector as a `Collector<T, A, R>`, so that the
/// container type the provider hides behind `?` is captured as `A`.
final class CollectorChecks {

    /// The most threads the concurrency test runs: a few are enough for a race to show, and more slow it.
    static final int MAX_THREADS = 4;

    /// The fewest threads the concurrency test runs, so that a one-core machine still runs two at once.
    static final int MIN_THREADS = 2;

    private CollectorChecks() { }

    /// Returns a new container, with the elements accumulated into it in order.
    static <T extends @Nullable Object, A, R extends @Nullable Object> A accumulate(final Collector<T, A, R> c,
                                                                                 final List<T> elements) {
        A container = c.supplier().get();
        BiConsumer<A, T> accumulator = c.accumulator();
        for (final T t : elements) {
            accumulator.accept(container, t);
        }
        return container;
    }

    /// Returns the container of the elements split at `k`: the first `k` accumulated into one container, the rest
    /// into another, the two combined.
    static <T extends @Nullable Object, A, R extends @Nullable Object> A split(final Collector<T, A, R> c,
                                                                            final List<T> elements, final int k) {
        A prefix = accumulate(c, elements.subList(0, k));
        A suffix = accumulate(c, elements.subList(k, elements.size()));
        return c.combiner().apply(prefix, suffix);
    }

    /// Checks that two `get()`s of one `supplier()` give two objects.
    static <T extends @Nullable Object, A, R extends @Nullable Object> void supplierReturnsANewContainer(
            final Collector<T, A, R> c) {
        Supplier<A> supplier = c.supplier();
        A first = supplier.get();
        A second = supplier.get();
        assertNotSame(first, second, () -> "two calls of supplier().get() returned the same container, " + first);
    }

    /// Checks the identity constraint, for results of the accumulator and for results of the combiner.
    static <T extends @Nullable Object, A, R extends @Nullable Object> void identity(
            final CollectorContractSupport<T, R> support, final Collector<T, A, R> c) {
        List<T> elements = support.elements();
        for (int k = 0; k <= elements.size(); k++) {
            List<T> prefix = elements.subList(0, k);
            R expected = c.finisher().apply(accumulate(c, prefix));
            R actual = c.finisher().apply(c.combiner().apply(accumulate(c, prefix), c.supplier().get()));
            assertEquivalent(support, c, expected, actual, "finisher(combiner(a, supplier().get())), where a holds "
                    + prefix + ", is not equivalent to finisher(a)");
        }
        for (int k = 0; k <= elements.size(); k++) {
            int split = k;
            R expected = c.finisher().apply(split(c, elements, split));
            R actual = c.finisher().apply(c.combiner().apply(split(c, elements, split), c.supplier().get()));
            assertEquivalent(support, c, expected, actual, "finisher(combiner(a, supplier().get())), where a is "
                    + "the combination of " + elements.subList(0, split) + " and "
                    + elements.subList(split, elements.size()) + ", is not equivalent to finisher(a)");
        }
    }

    /// Checks the associativity constraint, at every split of the elements.
    static <T extends @Nullable Object, A, R extends @Nullable Object> void associativity(
            final CollectorContractSupport<T, R> support, final Collector<T, A, R> c) {
        List<T> elements = support.elements();
        for (int k = 0; k <= elements.size(); k++) {
            R expected = c.finisher().apply(accumulate(c, elements));
            R actual = c.finisher().apply(split(c, elements, k));
            assertEquivalent(support, c, expected, actual, "the result of " + elements.subList(0, k) + " and "
                    + elements.subList(k, elements.size()) + ", accumulated apart and combined, is not equivalent to "
                    + "the result of " + elements + " accumulated into one container");
        }
    }

    /// Checks that `add` of each characteristic to `characteristics()` throws `UnsupportedOperationException`, and
    /// leaves the set as it was.
    static <T extends @Nullable Object, A, R extends @Nullable Object> void characteristicsAreUnmodifiable(
            final Collector<T, A, R> c) {
        Set<Collector.Characteristics> characteristics = c.characteristics();
        Set<Collector.Characteristics> before = EnumSet.noneOf(Collector.Characteristics.class);
        before.addAll(characteristics);
        for (final Collector.Characteristics ch : Collector.Characteristics.values()) {
            assertThrows(UnsupportedOperationException.class, () -> characteristics.add(ch),
                    () -> "characteristics().add(" + ch + ") did not throw UnsupportedOperationException: the set "
                            + "should be immutable");
        }
        assertEquals(before, characteristics, "characteristics() changed after the add calls");
    }

    /// Checks that the finisher returns its argument, where the collector reports `IDENTITY_FINISH`.
    static <T extends @Nullable Object, A, R extends @Nullable Object> void identityFinish(
            final CollectorContractSupport<T, R> support, final Collector<T, A, R> c) {
        if (!c.characteristics().contains(Collector.Characteristics.IDENTITY_FINISH)) {
            return;
        }
        A empty = c.supplier().get();
        assertSame(empty, c.finisher().apply(empty),
                "the collector reports IDENTITY_FINISH, but finisher().apply(a) is not a, for an empty container");
        A full = accumulate(c, support.elements());
        assertSame(full, c.finisher().apply(full), "the collector reports IDENTITY_FINISH, but finisher().apply(a) "
                + "is not a, for a container that holds " + support.elements());
    }

    /// Checks that the elements reversed, and rotated by one, give a result equivalent to the elements in order,
    /// where the collector reports `UNORDERED`.
    static <T extends @Nullable Object, A, R extends @Nullable Object> void unordered(
            final CollectorContractSupport<T, R> support, final Collector<T, A, R> c) {
        if (!c.characteristics().contains(Collector.Characteristics.UNORDERED)) {
            return;
        }
        List<T> elements = support.elements();
        R expected = c.finisher().apply(accumulate(c, elements));
        List<T> reversed = new ArrayList<>(elements);
        Collections.reverse(reversed);
        List<T> rotated = new ArrayList<>(elements);
        Collections.rotate(rotated, -1);
        for (final List<T> order : List.of(reversed, rotated)) {
            R actual = c.finisher().apply(accumulate(c, order));
            assertTrue(support.resultsAreEquivalentIgnoringOrder(expected, actual), () -> "the collector reports "
                    + "UNORDERED, but the result of " + order + ", " + actual + ", is not equivalent, ignoring "
                    + "order, to the result of " + elements + ", " + expected);
        }
    }

    /// Checks that several threads accumulating into one container give a result equivalent, ignoring order, to one
    /// thread accumulating the same elements, where the collector reports `CONCURRENT`. Each element is accumulated
    /// exactly once: each call takes the next index from a shared counter, and a call past the end does nothing.
    static <T extends @Nullable Object, A, R extends @Nullable Object> void concurrent(
            final CollectorContractSupport<T, R> support, final Collector<T, A, R> c) {
        if (!c.characteristics().contains(Collector.Characteristics.CONCURRENT)) {
            return;
        }
        List<T> elements = support.concurrentElements();
        int n = elements.size();
        int threads = Math.max(MIN_THREADS, Math.min(ContentionCoordinator.NUMBER_OF_CORES, MAX_THREADS));
        A container = c.supplier().get();
        BiConsumer<A, T> accumulator = c.accumulator();
        AtomicInteger next = new AtomicInteger();
        ContentionCoordinator<A> coordinator = new ContentionCoordinator<>();
        coordinator.add(threads, n, a -> {
            int i = next.getAndIncrement();
            if (i < n) {
                accumulator.accept(a, elements.get(i));
            }
        });
        coordinator.execute(container);
        R actual = c.finisher().apply(container);
        R expected = c.finisher().apply(accumulate(c, elements));
        assertTrue(support.resultsAreEquivalentIgnoringOrder(expected, actual), () -> "the collector reports "
                + "CONCURRENT, but " + threads + " threads accumulating the " + n + " elements into one container "
                + "gave a result that resultsAreEquivalentIgnoringOrder (Objects.equals unless overridden) does not "
                + "find equivalent to one thread's");
    }

    /// Checks that a sequential and a parallel stream of the elements collect equivalent results.
    static <T extends @Nullable Object, A, R extends @Nullable Object> void parallel(
            final CollectorContractSupport<T, R> support, final Collector<T, A, R> c) {
        List<T> elements = support.elements();
        R sequential = elements.stream().collect(c);
        R parallel = elements.parallelStream().collect(c);
        assertEquivalent(support, c, sequential, parallel, "the parallel stream of " + elements
                + " collected a result not equivalent to the sequential stream's");
    }

    private static <T extends @Nullable Object, A, R extends @Nullable Object> void assertEquivalent(
            final CollectorContractSupport<T, R> support, final Collector<T, A, R> c, final R expected,
            final R actual, final String message) {
        assertTrue(support.resultsAreEquivalent(c, expected, actual),
                () -> message + ": expected " + expected + ", was " + actual);
    }
}
