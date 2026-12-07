/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.coverage;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DynamicNode;

import com.soliscode.test.AbstractTest;
import com.soliscode.test.breakable.Break;
import com.soliscode.test.breakable.BreakableStream;
import com.soliscode.test.contract.stream.StreamContract;
import com.soliscode.test.provider.StreamProvider;
import com.soliscode.test.provider.StreamProviders;

import static java.util.Map.entry;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

/// The subjects `ContractCoverageTest` runs `StreamContract` against (#50): `ArrayList.stream()`,
/// `ArrayList.parallelStream()`, `Stream.of(...)` over elements with a `null` and a duplicate, and over elements whose
/// first repeats at once, `TreeSet.stream()` and, for the unordered paths, `HashSet.stream()` and
/// `HashSet.parallelStream()`, each claiming that its streams detect reuse and run their close handlers once; and
/// `BreakableStream` over `ArrayList.stream()`, claiming both, unbroken and with each break.
///
/// Beyond the coverage test's own checks, it shows by name, for each break, that each test it targets fails, and that
/// every test it neither targets nor is known to fail as well passes; that every test method is some break's target;
/// and, as controls of the two claims, that the breakable with the break a claim's test sees passes where the subject
/// does not make the claim.
final class StreamSubjects {

    /// The elements: distinct, so that a change of order shows.
    private static final List<Integer> ELEMENTS = List.of(3, 1, 4, 5, 9, 2, 6, 8);

    /// The elements of `Stream.of(...)`: with a `null` and a duplicate.
    private static final List<@Nullable Integer> WITH_NULL = Arrays.asList(3, 1, null, 4, 1, 5, 9);

    /// The tests each break targets: each must fail with it.
    private static final Map<Break, List<String>> TARGETS = Map.ofEntries(
            entry(BreakableStream.FILTER_IS_EAGER, List.of("filterIsLazy")),
            entry(BreakableStream.MAP_IS_EAGER, List.of("mapIsLazy")),
            entry(BreakableStream.FLAT_MAP_IS_EAGER, List.of("flatMapIsLazy")),
            entry(BreakableStream.MAP_MULTI_IS_EAGER, List.of("mapMultiIsLazy")),
            entry(BreakableStream.DISTINCT_IS_EAGER, List.of("distinctIsLazy")),
            entry(BreakableStream.SORTED_IS_EAGER, List.of("sortedIsLazy")),
            entry(BreakableStream.PEEK_IS_EAGER, List.of("peekIsLazy")),
            entry(BreakableStream.LIMIT_IS_EAGER, List.of("limitIsLazy")),
            entry(BreakableStream.SKIP_IS_EAGER, List.of("skipIsLazy")),
            entry(BreakableStream.TAKE_WHILE_IS_EAGER, List.of("takeWhileIsLazy")),
            entry(BreakableStream.DROP_WHILE_IS_EAGER, List.of("dropWhileIsLazy")),
            entry(BreakableStream.GATHER_IS_EAGER, List.of("gatherIsLazy")),
            entry(BreakableStream.ON_CLOSE_RUNS_THE_HANDLER_AT_ONCE, List.of("onCloseIsLazy")),
            entry(BreakableStream.FILTER_INVERTS_THE_PREDICATE, List.of(
                    "filterKeepsTheMatchingElements", "allMatchOfAnEmptyStreamIsTrue", "anyMatchOfAnEmptyStreamIsFalse",
                    "countOfAnEmptyStreamIsZero", "findAnyOfAnEmptyStreamIsEmpty", "findFirstOfAnEmptyStreamIsEmpty",
                    "maxOfAnEmptyStreamIsEmpty", "minOfAnEmptyStreamIsEmpty", "noneMatchOfAnEmptyStreamIsTrue",
                    "reduceOfAnEmptyStreamIsEmpty", "reduceWithAnIdentity")),
            entry(BreakableStream.MAP_SKIPS_THE_FIRST_ELEMENT, List.of("mapAppliesTheFunction")),
            entry(BreakableStream.MAP_TO_INT_SKIPS_THE_FIRST_ELEMENT, List.of("mapToIntAppliesTheFunction")),
            entry(BreakableStream.MAP_TO_LONG_SKIPS_THE_FIRST_ELEMENT, List.of("mapToLongAppliesTheFunction")),
            entry(BreakableStream.MAP_TO_DOUBLE_SKIPS_THE_FIRST_ELEMENT, List.of("mapToDoubleAppliesTheFunction")),
            entry(BreakableStream.FLAT_MAP_KEEPS_ONE_OF_EACH, List.of("flatMapReplacesEachElement")),
            entry(BreakableStream.FLAT_MAP_REFUSES_A_NULL_STREAM, List.of("flatMapTakesANullStreamAsEmpty")),
            entry(BreakableStream.FLAT_MAP_READS_MAPPED_STREAMS_EAGERLY, List.of("flatMapReadsMappedStreamsLazily")),
            entry(BreakableStream.FLAT_MAP_DOES_NOT_CLOSE_THE_MAPPED_STREAMS, List.of("flatMapClosesEachMappedStream")),
            entry(BreakableStream.FLAT_MAP_TO_INT_SKIPS_THE_FIRST_ELEMENT, List.of("flatMapToIntReplacesEachElement")),
            entry(BreakableStream.FLAT_MAP_TO_LONG_SKIPS_THE_FIRST_ELEMENT, List.of(
                    "flatMapToLongReplacesEachElement")),
            entry(BreakableStream.FLAT_MAP_TO_DOUBLE_SKIPS_THE_FIRST_ELEMENT, List.of(
                    "flatMapToDoubleReplacesEachElement")),
            entry(BreakableStream.MAP_MULTI_SKIPS_THE_FIRST_ELEMENT, List.of("mapMultiReplacesEachElement")),
            entry(BreakableStream.MAP_MULTI_TO_INT_SKIPS_THE_FIRST_ELEMENT, List.of(
                    "mapMultiToIntReplacesEachElement")),
            entry(BreakableStream.MAP_MULTI_TO_LONG_SKIPS_THE_FIRST_ELEMENT, List.of(
                    "mapMultiToLongReplacesEachElement")),
            entry(BreakableStream.MAP_MULTI_TO_DOUBLE_SKIPS_THE_FIRST_ELEMENT, List.of(
                    "mapMultiToDoubleReplacesEachElement")),
            entry(BreakableStream.DISTINCT_KEEPS_DUPLICATES, List.of(
                    "distinctRemovesDuplicates", "parallelGivesTheExpectedResults")),
            entry(BreakableStream.SORTED_IGNORES_THE_COMPARATOR, List.of(
                    "sortedWithAComparator", "parallelGivesTheExpectedResults")),
            entry(BreakableStream.SORTED_REVERSES_THE_NATURAL_ORDER, List.of("sortedInNaturalOrder")),
            entry(BreakableStream.SORTED_IS_NOT_STABLE, List.of("sortedIsStable")),
            entry(BreakableStream.PEEK_DOES_NOT_CALL_THE_ACTION, List.of("peekCallsTheActionForEachElement")),
            entry(BreakableStream.LIMIT_TAKES_ONE_MORE, List.of("limitKeepsTheFirstElements")),
            entry(BreakableStream.LIMIT_ACCEPTS_A_NEGATIVE_SIZE, List.of("limitRefusesANegativeSize")),
            entry(BreakableStream.SKIP_SKIPS_ONE_FEWER, List.of("skipDropsTheFirstElements")),
            entry(BreakableStream.SKIP_ACCEPTS_A_NEGATIVE_COUNT, List.of("skipRefusesANegativeCount")),
            entry(BreakableStream.TAKE_WHILE_FILTERS, List.of("takeWhileKeepsThePrefix")),
            entry(BreakableStream.TAKE_WHILE_TAKES_NOTHING_WHEN_UNORDERED, List.of("takeWhileWhenAllOrNoneMatch")),
            entry(BreakableStream.DROP_WHILE_FILTERS, List.of("dropWhileDropsThePrefix")),
            entry(BreakableStream.DROP_WHILE_DROPS_NOTHING_WHEN_UNORDERED, List.of("dropWhileWhenAllOrNoneMatch")),
            entry(BreakableStream.GATHER_SKIPS_THE_FIRST_ELEMENT, List.of("gatherAppliesTheGatherer")),
            entry(BreakableStream.FOR_EACH_SKIPS_THE_FIRST_ELEMENT, List.of("forEachCallsTheActionForEachElement")),
            entry(BreakableStream.FOR_EACH_ORDERED_REVERSES, List.of("forEachOrderedKeepsTheEncounterOrder")),
            entry(BreakableStream.TO_ARRAY_SKIPS_THE_FIRST_ELEMENT, List.of("toArrayHoldsTheElements")),
            entry(BreakableStream.TO_ARRAY_DOES_NOT_USE_THE_GENERATOR, List.of("toArrayWithAGeneratorUsesItsArray")),
            entry(BreakableStream.REDUCE_SWAPS_THE_ACCUMULATOR_ARGUMENTS, List.of("reduceWithoutAnIdentity")),
            entry(BreakableStream.REDUCE_THROWS_WHEN_EMPTY, List.of("reduceOfAnEmptyStreamIsEmpty")),
            entry(BreakableStream.REDUCE_WITH_AN_IDENTITY_THROWS_WHEN_EMPTY, List.of("reduceWithAnIdentity")),
            entry(BreakableStream.REDUCE_WITH_A_COMBINER_SKIPS_THE_FIRST_ELEMENT, List.of("reduceWithACombiner")),
            entry(BreakableStream.REDUCE_SWAPS_THE_COMBINER_ARGUMENTS, List.of("reduceWithACombinerInParallel")),
            entry(BreakableStream.COLLECT_SKIPS_THE_FIRST_ELEMENT, List.of("collect")),
            entry(BreakableStream.COLLECT_SWAPS_THE_COMBINER_ARGUMENTS, List.of("collectInParallel")),
            entry(BreakableStream.COLLECT_WITH_A_COLLECTOR_SKIPS_THE_FIRST_ELEMENT, List.of("collectWithACollector")),
            entry(BreakableStream.COLLECT_WITH_A_COLLECTOR_SWAPS_THE_COMBINER_ARGUMENTS, List.of(
                    "collectWithACollectorInParallel")),
            entry(BreakableStream.TO_LIST_SKIPS_THE_FIRST_ELEMENT, List.of("toListHoldsTheElements")),
            entry(BreakableStream.TO_LIST_IS_MODIFIABLE, List.of("toListIsUnmodifiable")),
            entry(BreakableStream.MIN_RETURNS_THE_MAXIMUM, List.of("minIsTheLeast", "parallelGivesTheExpectedResults")),
            entry(BreakableStream.MIN_THROWS_WHEN_EMPTY, List.of("minOfAnEmptyStreamIsEmpty")),
            entry(BreakableStream.MAX_RETURNS_THE_MINIMUM, List.of("maxIsTheGreatest")),
            entry(BreakableStream.MAX_THROWS_WHEN_EMPTY, List.of("maxOfAnEmptyStreamIsEmpty")),
            entry(BreakableStream.COUNT_COUNTS_ONE_MORE, List.of(
                    "countIsTheNumberOfElements", "countOfAnEmptyStreamIsZero")),
            entry(BreakableStream.ANY_MATCH_REQUIRES_ALL, List.of(
                    "anyMatchIsWhetherSomeMatch", "anyMatchOfAnEmptyStreamIsFalse")),
            entry(BreakableStream.ALL_MATCH_REQUIRES_ANY, List.of(
                    "allMatchIsWhetherAllMatch", "allMatchOfAnEmptyStreamIsTrue")),
            entry(BreakableStream.NONE_MATCH_IS_NOT_ALL_MATCH, List.of(
                    "noneMatchIsWhetherNoneMatch", "noneMatchOfAnEmptyStreamIsTrue")),
            entry(BreakableStream.FIND_FIRST_SKIPS_THE_FIRST_ELEMENT, List.of("findFirstGivesTheFirstElement")),
            entry(BreakableStream.FIND_FIRST_THROWS_WHEN_EMPTY, List.of("findFirstOfAnEmptyStreamIsEmpty")),
            entry(BreakableStream.FIND_ANY_RETURNS_EMPTY, List.of("findAnyGivesSomeElement")),
            entry(BreakableStream.FIND_ANY_THROWS_WHEN_EMPTY, List.of("findAnyOfAnEmptyStreamIsEmpty")),
            entry(BreakableStream.LIMIT_DOES_NOT_SHORT_CIRCUIT, List.of("limitEndsOnAnInfiniteStream")),
            entry(BreakableStream.TAKE_WHILE_DOES_NOT_SHORT_CIRCUIT, List.of("takeWhileEndsOnAnInfiniteStream")),
            entry(BreakableStream.FIND_FIRST_DOES_NOT_SHORT_CIRCUIT, List.of("findFirstEndsOnAnInfiniteStream")),
            entry(BreakableStream.FIND_ANY_DOES_NOT_SHORT_CIRCUIT, List.of("findAnyEndsOnAnInfiniteStream")),
            entry(BreakableStream.ANY_MATCH_DOES_NOT_SHORT_CIRCUIT, List.of("anyMatchEndsOnAnInfiniteStream")),
            entry(BreakableStream.ALL_MATCH_DOES_NOT_SHORT_CIRCUIT, List.of("allMatchEndsOnAnInfiniteStream")),
            entry(BreakableStream.NONE_MATCH_DOES_NOT_SHORT_CIRCUIT, List.of("noneMatchEndsOnAnInfiniteStream")),
            entry(BreakableStream.ITERATOR_SKIPS_THE_FIRST_ELEMENT, List.of("iteratorGivesTheElements")),
            entry(BreakableStream.SPLITERATOR_SKIPS_THE_FIRST_ELEMENT, List.of("spliteratorGivesTheElements")),
            entry(BreakableStream.IS_PARALLEL_IS_ALWAYS_FALSE, List.of("isParallelAfterParallel")),
            entry(BreakableStream.SEQUENTIAL_IS_IGNORED, List.of("sequentialIsSequential")),
            entry(BreakableStream.SEQUENTIAL_SKIPS_THE_FIRST_ELEMENT, List.of("sequentialKeepsTheElements")),
            entry(BreakableStream.PARALLEL_IS_IGNORED, List.of("parallelIsParallel")),
            entry(BreakableStream.PARALLEL_SKIPS_THE_FIRST_ELEMENT, List.of(
                    "parallelKeepsTheElements", "parallelGivesTheExpectedResults")),
            entry(BreakableStream.UNORDERED_KEEPS_THE_ORDER, List.of("unorderedHasNoEncounterOrder")),
            entry(BreakableStream.UNORDERED_SKIPS_THE_FIRST_ELEMENT, List.of("unorderedKeepsTheElements")),
            entry(BreakableStream.ON_CLOSE_SKIPS_THE_FIRST_ELEMENT, List.of("onCloseKeepsTheElements")),
            entry(BreakableStream.MAP_TO_INT_LOSES_THE_CLOSE_HANDLERS, List.of("closeThroughEitherStageKeepsTheOrder")),
            entry(BreakableStream.CLOSE_RUNS_THE_HANDLERS_IN_REVERSE, List.of("closeRunsTheHandlersInOrder")),
            entry(BreakableStream.CLOSE_STOPS_AT_THE_FIRST_EXCEPTION, List.of("closeRunsEveryHandlerWhenSomeThrow")),
            entry(BreakableStream.CLOSE_DOES_NOT_SUPPRESS_LATER_EXCEPTIONS, List.of(
                    "closeSuppressesTheLaterExceptions")),
            entry(BreakableStream.CLOSE_THROWS_ILLEGAL_ARGUMENT_ON_A_REPEATED_EXCEPTION, List.of(
                    "closeDoesNotSuppressAnExceptionInItself")),
            entry(BreakableStream.CLOSE_RUNS_THE_HANDLERS_AGAIN, List.of("closeTwiceRunsTheHandlersOnce")),
            entry(BreakableStream.REUSE_IS_NOT_DETECTED, List.of("aStreamIsUsedOnce")));

    /// The tests a break also fails, beyond its targets, which are not checked. Every other test must pass with it.
    private static final Map<Break, List<String>> ALSO_FAILS = Map.ofEntries(
            entry(BreakableStream.MAP_IS_EAGER, List.of("sortedIsLazy")),
            entry(BreakableStream.FLAT_MAP_IS_EAGER, List.of(
                    "allMatchEndsOnAnInfiniteStream", "anyMatchEndsOnAnInfiniteStream", "findAnyEndsOnAnInfiniteStream",
                    "findFirstEndsOnAnInfiniteStream", "flatMapReadsMappedStreamsLazily", "limitEndsOnAnInfiniteStream",
                    "noneMatchEndsOnAnInfiniteStream", "takeWhileEndsOnAnInfiniteStream")),
            entry(BreakableStream.PEEK_IS_EAGER, List.of(
                    "distinctIsLazy", "limitIsLazy", "skipIsLazy", "sortedIsLazy")),
            entry(BreakableStream.ON_CLOSE_RUNS_THE_HANDLER_AT_ONCE, List.of(
                    "closeDoesNotSuppressAnExceptionInItself", "closeRunsEveryHandlerWhenSomeThrow",
                    "closeSuppressesTheLaterExceptions")),
            entry(BreakableStream.MAP_SKIPS_THE_FIRST_ELEMENT, List.of("sortedInNaturalOrder")),
            entry(BreakableStream.FLAT_MAP_READS_MAPPED_STREAMS_EAGERLY, List.of(
                    "allMatchEndsOnAnInfiniteStream", "anyMatchEndsOnAnInfiniteStream", "findAnyEndsOnAnInfiniteStream",
                    "findFirstEndsOnAnInfiniteStream", "limitEndsOnAnInfiniteStream", "noneMatchEndsOnAnInfiniteStream",
                    "takeWhileEndsOnAnInfiniteStream")),
            entry(BreakableStream.LIMIT_TAKES_ONE_MORE, List.of("limitEndsOnAnInfiniteStream")),
            entry(BreakableStream.TAKE_WHILE_FILTERS, List.of("takeWhileEndsOnAnInfiniteStream")),
            entry(BreakableStream.REDUCE_WITH_A_COMBINER_SKIPS_THE_FIRST_ELEMENT, List.of(
                    "reduceWithACombinerInParallel")),
            entry(BreakableStream.COLLECT_SKIPS_THE_FIRST_ELEMENT, List.of("collectInParallel")),
            entry(BreakableStream.COLLECT_WITH_A_COLLECTOR_SKIPS_THE_FIRST_ELEMENT, List.of(
                    "collectWithACollectorInParallel", "parallelGivesTheExpectedResults")),
            entry(BreakableStream.COLLECT_WITH_A_COLLECTOR_SWAPS_THE_COMBINER_ARGUMENTS, List.of(
                    "parallelGivesTheExpectedResults")),
            entry(BreakableStream.TO_LIST_SKIPS_THE_FIRST_ELEMENT, List.of(
                    "distinctRemovesDuplicates", "dropWhileDropsThePrefix", "dropWhileWhenAllOrNoneMatch",
                    "filterKeepsTheMatchingElements", "flatMapClosesEachMappedStream", "flatMapReplacesEachElement",
                    "flatMapTakesANullStreamAsEmpty", "gatherAppliesTheGatherer", "limitEndsOnAnInfiniteStream",
                    "limitKeepsTheFirstElements", "mapAppliesTheFunction", "mapMultiReplacesEachElement",
                    "onCloseIsLazy", "onCloseKeepsTheElements", "parallelGivesTheExpectedResults",
                    "parallelKeepsTheElements", "peekCallsTheActionForEachElement", "sequentialKeepsTheElements",
                    "skipDropsTheFirstElements", "sortedInNaturalOrder", "sortedIsStable", "sortedWithAComparator",
                    "takeWhileKeepsThePrefix", "takeWhileWhenAllOrNoneMatch", "unorderedKeepsTheElements")),
            entry(BreakableStream.MAX_RETURNS_THE_MINIMUM, List.of("parallelGivesTheExpectedResults")),
            entry(BreakableStream.COUNT_COUNTS_ONE_MORE, List.of("parallelGivesTheExpectedResults")),
            entry(BreakableStream.ANY_MATCH_REQUIRES_ALL, List.of(
                    "anyMatchEndsOnAnInfiniteStream", "parallelGivesTheExpectedResults")),
            entry(BreakableStream.ALL_MATCH_REQUIRES_ANY, List.of(
                    "allMatchEndsOnAnInfiniteStream", "parallelGivesTheExpectedResults")),
            entry(BreakableStream.NONE_MATCH_IS_NOT_ALL_MATCH, List.of(
                    "noneMatchEndsOnAnInfiniteStream", "parallelGivesTheExpectedResults")),
            entry(BreakableStream.FIND_FIRST_SKIPS_THE_FIRST_ELEMENT, List.of("parallelGivesTheExpectedResults")),
            entry(BreakableStream.FIND_ANY_RETURNS_EMPTY, List.of("findAnyEndsOnAnInfiniteStream")),
            entry(BreakableStream.FIND_FIRST_DOES_NOT_SHORT_CIRCUIT, List.of("flatMapReadsMappedStreamsLazily")),
            entry(BreakableStream.IS_PARALLEL_IS_ALWAYS_FALSE, List.of("parallelIsParallel")),
            entry(BreakableStream.PARALLEL_IS_IGNORED, List.of("isParallelAfterParallel")),
            entry(BreakableStream.PARALLEL_SKIPS_THE_FIRST_ELEMENT, List.of(
                    "collectInParallel", "collectWithACollectorInParallel", "forEachOrderedKeepsTheEncounterOrder",
                    "reduceWithACombinerInParallel")),
            entry(BreakableStream.UNORDERED_SKIPS_THE_FIRST_ELEMENT, List.of(
                    "dropWhileWhenAllOrNoneMatch", "takeWhileWhenAllOrNoneMatch")),
            entry(BreakableStream.ON_CLOSE_SKIPS_THE_FIRST_ELEMENT, List.of("onCloseIsLazy")),
            entry(BreakableStream.CLOSE_RUNS_THE_HANDLERS_IN_REVERSE, List.of(
                    "closeRunsEveryHandlerWhenSomeThrow", "closeSuppressesTheLaterExceptions",
                    "closeTwiceRunsTheHandlersOnce")),
            entry(BreakableStream.CLOSE_STOPS_AT_THE_FIRST_EXCEPTION, List.of("closeSuppressesTheLaterExceptions")));

    private StreamSubjects() { }

    /// `StreamContract` on a provider, with the claims given.
    static class Subject<T extends @Nullable Object> extends AbstractTest implements StreamContract<T> {
        private final StreamProvider<T> provider;
        private final boolean claims;

        Subject(final StreamProvider<T> providerArg, final boolean claimsArg) {
            this.provider = providerArg;
            this.claims = claimsArg;
        }

        @Override
        public StreamProvider<T> streamProvider() {
            return provider;
        }

        @Override
        public boolean streamDetectsReuse() {
            return claims;
        }

        @Override
        public boolean closeRunsHandlersOnce() {
            return claims;
        }
    }

    /// `StreamContract` on `ArrayList.stream()`, claiming both.
    static Subject<Integer> arrayListStream() {
        return new Subject<>(StreamProviders.stream(new ArrayList<>(ELEMENTS)), true);
    }

    /// `StreamContract` on a new `BreakableStream` over `ArrayList.stream()`, with a break or none, claiming both.
    static Subject<Integer> broken(final @Nullable Break b) {
        return broken(b, true);
    }

    /// `StreamContract` on a new `BreakableStream` over `ArrayList.stream()`, with a break or none, and the claims.
    static Subject<Integer> broken(final @Nullable Break b, final boolean claims) {
        Set<Break> breaks = b == null ? Set.of() : Set.of(b);
        List<Integer> source = new ArrayList<>(ELEMENTS);
        return new Subject<>(StreamProviders.of(() -> new BreakableStream<>(source::stream, breaks), ELEMENTS),
                claims);
    }

    /// The JDK subjects beyond `ArrayList.stream()`, the unbroken breakable over a parallel and an unordered source,
    /// and the controls of the two claims.
    ///
    /// @return the checks
    static Stream<DynamicNode> moreSubjects() {
        List<Method> methods = ContractRuns.testMethods(StreamContract.class, false);
        return Stream.of(
                passes("ArrayList.parallelStream()", () -> new Subject<>(
                        StreamProviders.parallelStream(new ArrayList<>(ELEMENTS)), true), methods),
                passes("Stream.of(3, 1, null, 4, 1, 5, 9)", () -> new Subject<>(
                        StreamProviders.of(() -> Stream.of(3, 1, null, 4, 1, 5, 9), WITH_NULL), true), methods),
                passes("Stream.of(3, 3, 1, 4, 1), a duplicate first", () -> new Subject<>(
                        StreamProviders.of(() -> Stream.of(3, 3, 1, 4, 1), List.of(3, 3, 1, 4, 1)), true), methods),
                passes("TreeSet.stream()", () -> new Subject<>(StreamProviders.stream(new TreeSet<>(ELEMENTS)), true),
                        methods),
                passes("HashSet.stream(), unordered", () -> new Subject<>(
                        StreamProviders.stream(new HashSet<>(ELEMENTS)), true), methods),
                passes("HashSet.parallelStream(), unordered and parallel", () -> new Subject<>(
                        StreamProviders.parallelStream(new HashSet<>(ELEMENTS)), true), methods),
                passes("an unbroken breakable over ArrayList.parallelStream()", () -> new Subject<>(
                        StreamProviders.of(() -> new BreakableStream<>(new ArrayList<>(ELEMENTS)::parallelStream,
                                Set.of()), ELEMENTS), true), methods),
                passes("an unbroken breakable over HashSet.stream(), unordered", () -> new Subject<>(
                        StreamProviders.ofUnordered(() -> new BreakableStream<>(new HashSet<>(ELEMENTS)::stream,
                                Set.of()), ELEMENTS), true), methods),
                passes(BreakableStream.REUSE_IS_NOT_DETECTED.description() + ", not claimed",
                        () -> broken(BreakableStream.REUSE_IS_NOT_DETECTED, false), methods),
                passes(BreakableStream.CLOSE_RUNS_THE_HANDLERS_AGAIN.description() + ", not claimed",
                        () -> broken(BreakableStream.CLOSE_RUNS_THE_HANDLERS_AGAIN, false), methods));
    }

    /// The checks by name: for each break, that each test it targets fails, and that every test it neither targets
    /// nor also fails passes. Every break must have targets, and every test method must be one.
    ///
    /// @param breaks the breakable's breaks, by key
    /// @return the checks
    static Stream<DynamicNode> namedChecks(final Map<String, Break> breaks) {
        List<Method> methods = ContractRuns.testMethods(StreamContract.class, false);
        Set<String> names = methods.stream().map(Method::getName).collect(Collectors.toSet());
        Stream<DynamicNode> complete = Stream.of(dynamicTest("every break has targets, and every test is one", () -> {
            assertEquals(new HashSet<>(breaks.values()), TARGETS.keySet(), "the breaks with targets");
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

    private static DynamicNode passes(final String name, final Supplier<?> contract, final List<Method> methods) {
        return dynamicTest("passes against " + name, () -> {
            List<String> failures = ContractRuns.failures(contract, methods);
            assertTrue(failures.isEmpty(), () -> "failures:\n  " + String.join("\n  ", failures));
        });
    }

    private static List<Method> named(final List<Method> methods, final String name) {
        List<Method> named = methods.stream().filter(m -> m.getName().equals(name)).toList();
        assertEquals(1, named.size(), () -> "no test method " + name);
        return named;
    }
}
