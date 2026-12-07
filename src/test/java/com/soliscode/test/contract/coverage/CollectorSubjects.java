/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.coverage;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DynamicNode;

import com.soliscode.test.AbstractTest;
import com.soliscode.test.breakable.Break;
import com.soliscode.test.breakable.BreakableCollector;
import com.soliscode.test.contract.collector.CollectorContract;
import com.soliscode.test.provider.CollectorProvider;
import com.soliscode.test.provider.CollectorProviders;

import static com.soliscode.test.breakable.BreakableCollector.CHARACTERISTICS_ARE_MODIFIABLE;
import static com.soliscode.test.breakable.BreakableCollector.CHARACTERISTICS_REPORT_CONCURRENT;
import static com.soliscode.test.breakable.BreakableCollector.CHARACTERISTICS_REPORT_IDENTITY_FINISH;
import static com.soliscode.test.breakable.BreakableCollector.CHARACTERISTICS_REPORT_UNORDERED;
import static com.soliscode.test.breakable.BreakableCollector.COMBINER_DROPS_THE_FIRST;
import static com.soliscode.test.breakable.BreakableCollector.COMBINER_DROPS_THE_SECOND;
import static com.soliscode.test.breakable.BreakableCollector.COMBINER_SWAPS_ITS_ARGUMENTS;
import static com.soliscode.test.breakable.BreakableCollector.SUPPLIER_RETURNS_THE_SAME_CONTAINER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

/// The subjects `ContractCoverageTest` runs `CollectorContract` against (#47): `Collectors.toList()`, `joining()`,
/// `groupingByConcurrent(i -> i % 3)`, compared as multisets of each group, and
/// `toConcurrentMap(identity(), identity())`; and `BreakableCollector` over `Collectors.toUnmodifiableList()`, whose
/// container is an `ArrayList`, which reports no characteristic, and whose finisher copies.
///
/// Beyond the coverage test's own checks, it shows by name, for each break, that each test it targets fails, and that
/// every test it neither targets nor is known to fail as well passes; and that the targets cover every test method but
/// the concurrency test, which the `@VerySlow` [#concurrency()] checks run.
final class CollectorSubjects {

    private static final String SUPPLIER = "supplierReturnsANewContainer";
    private static final String IDENTITY = "combinerWithAnEmptyContainerKeepsTheResult";
    private static final String ASSOCIATIVITY = "combinerOfSplitResultsGivesTheUnsplitResult";
    private static final String UNMODIFIABLE = "characteristicsAreUnmodifiable";
    private static final String IDENTITY_FINISH = "identityFinishHoldsWhereReported";
    private static final String UNORDERED = "unorderedHoldsWhereReported";
    private static final String PARALLEL = "collectGivesTheSameResultSequentiallyAndInParallel";
    private static final String CONCURRENT = "concurrentHoldsWhereReported";

    /// The elements: distinct, so that a change of order shows.
    private static final List<Integer> ELEMENTS = List.of(3, 1, 4, 5, 9, 2, 6, 8);

    /// The elements of the concurrency test: 0 to 9,999.
    private static final List<Integer> CONCURRENT_ELEMENTS = IntStream.range(0, 10_000).boxed().toList();

    /// The tests each break targets: each must fail with it. `CHARACTERISTICS_REPORT_CONCURRENT` targets the
    /// concurrency test, which [#concurrency()] checks.
    private static final Map<Break, List<String>> TARGETS = Map.of(
            SUPPLIER_RETURNS_THE_SAME_CONTAINER, List.of(SUPPLIER),
            COMBINER_DROPS_THE_SECOND, List.of(ASSOCIATIVITY, PARALLEL),
            COMBINER_DROPS_THE_FIRST, List.of(IDENTITY, ASSOCIATIVITY, PARALLEL),
            COMBINER_SWAPS_ITS_ARGUMENTS, List.of(ASSOCIATIVITY, PARALLEL),
            CHARACTERISTICS_ARE_MODIFIABLE, List.of(UNMODIFIABLE),
            CHARACTERISTICS_REPORT_IDENTITY_FINISH, List.of(IDENTITY_FINISH),
            CHARACTERISTICS_REPORT_UNORDERED, List.of(UNORDERED));

    /// The tests a break also fails, beyond its targets, which are not checked. Every other test must pass with it.
    private static final Map<Break, List<String>> ALSO_FAILS = Map.of(
            SUPPLIER_RETURNS_THE_SAME_CONTAINER, List.of(IDENTITY, ASSOCIATIVITY, PARALLEL));

    private CollectorSubjects() { }

    /// `CollectorContract` on a provider, comparing results ignoring order with the given predicate, or with the
    /// contract's default.
    static class Subject<T, R> extends AbstractTest implements CollectorContract<T, R> {
        private final CollectorProvider<T, R> provider;
        private final @Nullable BiPredicate<R, R> ignoringOrder;

        Subject(final CollectorProvider<T, R> providerArg, final @Nullable BiPredicate<R, R> ignoringOrderArg) {
            this.provider = providerArg;
            this.ignoringOrder = ignoringOrderArg;
        }

        @Override
        public CollectorProvider<T, R> collectorProvider() {
            return provider;
        }

        @Override
        public boolean resultsAreEquivalentIgnoringOrder(final R a, final R b) {
            return ignoringOrder == null ? CollectorContract.super.resultsAreEquivalentIgnoringOrder(a, b)
                    : ignoringOrder.test(a, b);
        }
    }

    /// `CollectorContract` on `Collectors.toList()`.
    static Subject<Integer, List<Integer>> toList() {
        return new Subject<>(CollectorProviders.of(Collectors.toList(), ELEMENTS), null);
    }

    /// `CollectorContract` on `Collectors.groupingByConcurrent(i -> i % 3)`, comparing groups as multisets or not.
    static Subject<Integer, ConcurrentMap<Integer, List<Integer>>> groupingByConcurrent(final boolean asMultisets) {
        return new Subject<>(CollectorProviders.of(Collectors.groupingByConcurrent(i -> i % 3), ELEMENTS,
                CONCURRENT_ELEMENTS), asMultisets ? CollectorSubjects::groupsAreEqualAsMultisets : null);
    }

    /// `CollectorContract` on `Collectors.toConcurrentMap(identity(), identity())`.
    static Subject<Integer, ConcurrentMap<Integer, Integer>> toConcurrentMap() {
        return new Subject<>(CollectorProviders.of(Collectors.toConcurrentMap(Function.identity(),
                Function.identity()), ELEMENTS, CONCURRENT_ELEMENTS), null);
    }

    /// `CollectorContract` on a new `BreakableCollector` over `Collectors.toUnmodifiableList()`, with a break or none.
    static Subject<Integer, List<Integer>> broken(final @Nullable Break b) {
        Set<Break> breaks = b == null ? Set.of() : Set.of(b);
        Collector<Integer, ?, List<Integer>> collector =
                new BreakableCollector<>(Collectors.<Integer>toUnmodifiableList(), breaks);
        return new Subject<>(CollectorProviders.of(collector, ELEMENTS, CONCURRENT_ELEMENTS), null);
    }

    /// The JDK subjects beyond `toList()`, and the claim that makes one fail.
    ///
    /// @return the checks
    static Stream<DynamicNode> moreSubjects() {
        List<Method> methods = ContractRuns.testMethods(CollectorContract.class, false);
        return Stream.of(
                passes("joining()", () -> new Subject<>(CollectorProviders.of(Collectors.joining(),
                        List.of("a", "bc", "", "d", "ef")), null), methods),
                passes("groupingByConcurrent(i -> i % 3), its groups compared as multisets",
                        () -> groupingByConcurrent(true), methods),
                passes("toConcurrentMap(identity(), identity())", CollectorSubjects::toConcurrentMap, methods),
                fails("groupingByConcurrent(i -> i % 3), its groups compared by equals",
                        () -> groupingByConcurrent(false), methods));
    }

    /// The concurrency test, which the coverage test leaves out: it passes against the two `CONCURRENT` JDK subjects
    /// and the unbroken breakable, and fails against the breakable with `CHARACTERISTICS_REPORT_CONCURRENT`, within
    /// `ContractRuns`' attempts. The breakable's results are compared as multisets, so that a failure is a lost or
    /// doubled element or an exception, not a change of order; a control shows it: the same break over a synchronized
    /// list, which takes concurrent calls but not in order, passes.
    ///
    /// @return the checks
    static Stream<DynamicNode> concurrency() {
        List<Method> concurrent = named(ContractRuns.testMethods(CollectorContract.class, true), CONCURRENT);
        return Stream.of(
                passes("groupingByConcurrent(i -> i % 3), its groups compared as multisets",
                        () -> groupingByConcurrent(true), concurrent),
                passes("toConcurrentMap(identity(), identity())", CollectorSubjects::toConcurrentMap, concurrent),
                passes("unbroken breakable", () -> broken(null), concurrent),
                passes("a breakable over a synchronized list, with " + CHARACTERISTICS_REPORT_CONCURRENT.description()
                        + ", compared as a multiset", () -> concurrentOverSynchronizedList(), concurrent),
                fails(CHARACTERISTICS_REPORT_CONCURRENT.description() + ", compared as a multiset",
                        () -> brokenAsMultiset(CHARACTERISTICS_REPORT_CONCURRENT), concurrent));
    }

    /// `CollectorContract` on a new `BreakableCollector` over `Collectors.toUnmodifiableList()`, with a break, its
    /// results compared as multisets where order is ignored: so the concurrency test sees only a lost or doubled
    /// element or an exception. Not for the coverage, where it would hide `CHARACTERISTICS_REPORT_UNORDERED`.
    static Subject<Integer, List<Integer>> brokenAsMultiset(final Break b) {
        Collector<Integer, ?, List<Integer>> collector =
                new BreakableCollector<>(Collectors.<Integer>toUnmodifiableList(), Set.of(b));
        return new Subject<>(CollectorProviders.of(collector, ELEMENTS, CONCURRENT_ELEMENTS),
                CollectorSubjects::sortedAreEqual);
    }

    /// `CollectorContract` on a `BreakableCollector` with `CHARACTERISTICS_REPORT_CONCURRENT` over a collector to a
    /// synchronized list, which is a correct `CONCURRENT` collector that is not `UNORDERED`; compared as multisets.
    static Subject<Integer, List<Integer>> concurrentOverSynchronizedList() {
        Collector<Integer, List<Integer>, List<Integer>> synchronizedList = Collector.of(
                () -> Collections.synchronizedList(new ArrayList<>()), List::add, (a, b) -> {
                    a.addAll(b);
                    return a;
                }, List::copyOf);
        Collector<Integer, ?, List<Integer>> collector =
                new BreakableCollector<>(synchronizedList, Set.of(CHARACTERISTICS_REPORT_CONCURRENT));
        return new Subject<>(CollectorProviders.of(collector, ELEMENTS, CONCURRENT_ELEMENTS),
                CollectorSubjects::sortedAreEqual);
    }

    private static boolean sortedAreEqual(final List<Integer> a, final List<Integer> b) {
        return a.stream().sorted().toList().equals(b.stream().sorted().toList());
    }

    /// The checks by name: for each break but `CHARACTERISTICS_REPORT_CONCURRENT`, that each test it targets fails,
    /// and that every test it neither targets nor also fails passes. Every such break must have targets, and every
    /// test method but the concurrency test must be one.
    ///
    /// @param breaks the breakable's breaks, by key
    /// @return the checks
    static Stream<DynamicNode> namedChecks(final Map<String, Break> breaks) {
        List<Method> methods = ContractRuns.testMethods(CollectorContract.class, false);
        Set<String> names = methods.stream().map(Method::getName).collect(Collectors.toSet());
        Stream<DynamicNode> complete = Stream.of(dynamicTest("every break has targets, and every test is one", () -> {
            Set<Break> expected = new HashSet<>(breaks.values());
            expected.remove(CHARACTERISTICS_REPORT_CONCURRENT);
            assertEquals(expected, TARGETS.keySet(), "the breaks with targets");
            assertEquals(names, TARGETS.values().stream().flatMap(List::stream).collect(Collectors.toSet()),
                    "the tests some break targets");
        }));
        Stream<DynamicNode> targets = TARGETS.entrySet().stream().flatMap(e -> e.getValue().stream().map(test ->
                dynamicTest(test + " fails with " + e.getKey().description(), () ->
                        assertFalse(ContractRuns.failures(() -> broken(e.getKey()), named(methods, test)).isEmpty(),
                                () -> test + " passes with the break: it cannot see it"))));
        Stream<DynamicNode> kept = TARGETS.entrySet().stream().map(e -> {
            Set<String> mayFail = new HashSet<>(e.getValue());
            mayFail.addAll(ALSO_FAILS.getOrDefault(e.getKey(), List.of()));
            List<Method> rest = methods.stream().filter(m -> !mayFail.contains(m.getName())).toList();
            return dynamicTest("the other tests pass with " + e.getKey().description(), () -> {
                List<String> failures = ContractRuns.failures(() -> broken(e.getKey()), rest);
                assertTrue(failures.isEmpty(), () -> "the break should not reach them, but:\n  "
                        + String.join("\n  ", failures));
            });
        });
        return Stream.of(complete, targets, kept).flatMap(s -> s);
    }

    /// Whether two maps of groups have the same keys, and each key's groups the same elements, in any order.
    private static boolean groupsAreEqualAsMultisets(final ConcurrentMap<Integer, List<Integer>> a,
                                                     final ConcurrentMap<Integer, List<Integer>> b) {
        if (!a.keySet().equals(b.keySet())) {
            return false;
        }
        for (final Map.Entry<Integer, List<Integer>> e : a.entrySet()) {
            List<Integer> other = b.get(e.getKey());
            if (other == null || !e.getValue().stream().sorted().toList().equals(other.stream().sorted().toList())) {
                return false;
            }
        }
        return true;
    }

    private static DynamicNode passes(final String name, final Supplier<?> contract, final List<Method> methods) {
        return dynamicTest("passes against " + name, () -> {
            List<String> failures = ContractRuns.failures(contract, methods);
            assertTrue(failures.isEmpty(), () -> "failures:\n  " + String.join("\n  ", failures));
        });
    }

    private static DynamicNode fails(final String name, final Supplier<?> contract, final List<Method> methods) {
        return dynamicTest("fails against " + name, () ->
                assertFalse(ContractRuns.failures(contract, methods).isEmpty(),
                        () -> "no test method fails against " + name));
    }

    private static List<Method> named(final List<Method> methods, final String name) {
        List<Method> named = methods.stream().filter(m -> m.getName().equals(name)).toList();
        assertEquals(1, named.size(), () -> "no test method " + name);
        return named;
    }
}
