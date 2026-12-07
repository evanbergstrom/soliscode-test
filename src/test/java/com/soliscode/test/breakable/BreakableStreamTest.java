/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.breakable;

import java.io.ByteArrayOutputStream;
import java.io.NotSerializableException;
import java.io.ObjectOutputStream;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterator;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Gatherer;
import java.util.stream.Gatherers;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static java.util.Map.entry;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Tests for `BreakableStream`: that unbroken it gives what its delegate gives, closes as the JDK does and detects
/// reuse, and that each break has the effect it describes.
///
/// @see BreakableStream
@DisplayName("Tests for BreakableStream")
public class BreakableStreamTest {

    private static final List<Integer> ELEMENTS = List.of(3, 1, 4, 5, 9, 2, 6, 8);

    /// For each break that changes a result, an operation whose result it changes; unbroken, the operation gives
    /// what it gives on the JDK's stream.
    private static final Map<Break, Function<Stream<Integer>, Object>> RESULTS = Map.ofEntries(
            entry(BreakableStream.FILTER_INVERTS_THE_PREDICATE, s -> s.filter(e -> e > 4).toList()),
            entry(BreakableStream.MAP_SKIPS_THE_FIRST_ELEMENT, s -> s.map(e -> e * 2).toList()),
            entry(BreakableStream.MAP_TO_INT_SKIPS_THE_FIRST_ELEMENT, s -> asList(s.mapToInt(e -> e).toArray())),
            entry(BreakableStream.MAP_TO_LONG_SKIPS_THE_FIRST_ELEMENT, s -> asList(s.mapToLong(e -> e).toArray())),
            entry(BreakableStream.MAP_TO_DOUBLE_SKIPS_THE_FIRST_ELEMENT,
                    s -> asList(s.mapToDouble(e -> e).toArray())),
            entry(BreakableStream.FLAT_MAP_KEEPS_ONE_OF_EACH, s -> s.flatMap(e -> Stream.of(e, -e)).toList()),
            entry(BreakableStream.FLAT_MAP_TO_INT_SKIPS_THE_FIRST_ELEMENT,
                    s -> asList(s.flatMapToInt(IntStream::of).toArray())),
            entry(BreakableStream.FLAT_MAP_TO_LONG_SKIPS_THE_FIRST_ELEMENT,
                    s -> asList(s.flatMapToLong(e -> Stream.of((long) e).mapToLong(x -> x)).toArray())),
            entry(BreakableStream.FLAT_MAP_TO_DOUBLE_SKIPS_THE_FIRST_ELEMENT,
                    s -> asList(s.flatMapToDouble(e -> Stream.of((double) e).mapToDouble(x -> x)).toArray())),
            entry(BreakableStream.MAP_MULTI_SKIPS_THE_FIRST_ELEMENT,
                    s -> s.<Integer>mapMulti((e, sink) -> sink.accept(e)).toList()),
            entry(BreakableStream.MAP_MULTI_TO_INT_SKIPS_THE_FIRST_ELEMENT,
                    s -> asList(s.mapMultiToInt((e, sink) -> sink.accept(e)).toArray())),
            entry(BreakableStream.MAP_MULTI_TO_LONG_SKIPS_THE_FIRST_ELEMENT,
                    s -> asList(s.mapMultiToLong((e, sink) -> sink.accept(e)).toArray())),
            entry(BreakableStream.MAP_MULTI_TO_DOUBLE_SKIPS_THE_FIRST_ELEMENT,
                    s -> asList(s.mapMultiToDouble((e, sink) -> sink.accept(e)).toArray())),
            entry(BreakableStream.DISTINCT_KEEPS_DUPLICATES, s -> s.flatMap(e -> Stream.of(e, e)).distinct().toList()),
            entry(BreakableStream.SORTED_IGNORES_THE_COMPARATOR, s -> s.sorted(Comparator.reverseOrder()).toList()),
            entry(BreakableStream.SORTED_REVERSES_THE_NATURAL_ORDER, s -> s.sorted().toList()),
            entry(BreakableStream.SORTED_IS_NOT_STABLE, s -> s.sorted(Comparator.comparingInt(e -> e / 4)).toList()),
            entry(BreakableStream.LIMIT_TAKES_ONE_MORE, s -> s.limit(2).toList()),
            entry(BreakableStream.SKIP_SKIPS_ONE_FEWER, s -> s.skip(2).toList()),
            entry(BreakableStream.TAKE_WHILE_FILTERS, s -> s.takeWhile(e -> e != 4).toList()),
            entry(BreakableStream.TAKE_WHILE_TAKES_NOTHING_WHEN_UNORDERED,
                    s -> s.unordered().takeWhile(e -> true).count()),
            entry(BreakableStream.DROP_WHILE_FILTERS, s -> s.dropWhile(e -> e != 4).toList()),
            entry(BreakableStream.DROP_WHILE_DROPS_NOTHING_WHEN_UNORDERED,
                    s -> s.unordered().dropWhile(e -> true).count()),
            entry(BreakableStream.GATHER_SKIPS_THE_FIRST_ELEMENT, s -> s.gather(Gatherers.windowFixed(3)).toList()),
            entry(BreakableStream.FOR_EACH_SKIPS_THE_FIRST_ELEMENT, s -> {
                List<Integer> seen = Collections.synchronizedList(new ArrayList<>());
                s.forEach(seen::add);
                return seen.size();
            }),
            entry(BreakableStream.FOR_EACH_ORDERED_REVERSES, s -> {
                List<Integer> seen = new ArrayList<>();
                s.forEachOrdered(seen::add);
                return seen;
            }),
            entry(BreakableStream.TO_ARRAY_SKIPS_THE_FIRST_ELEMENT, s -> Arrays.asList(s.toArray())),
            entry(BreakableStream.REDUCE_SWAPS_THE_ACCUMULATOR_ARGUMENTS, s -> s.reduce((a, b) -> a)),
            entry(BreakableStream.REDUCE_WITH_A_COMBINER_SKIPS_THE_FIRST_ELEMENT,
                    s -> s.reduce(0, Integer::sum, Integer::sum)),
            entry(BreakableStream.REDUCE_SWAPS_THE_COMBINER_ARGUMENTS,
                    s -> s.parallel().reduce("", (a, e) -> a + e, String::concat)),
            entry(BreakableStream.COLLECT_SKIPS_THE_FIRST_ELEMENT,
                    s -> s.collect(ArrayList::new, ArrayList::add, ArrayList::addAll)),
            entry(BreakableStream.COLLECT_SWAPS_THE_COMBINER_ARGUMENTS,
                    s -> s.parallel().collect(ArrayList::new, ArrayList::add, ArrayList::addAll)),
            entry(BreakableStream.COLLECT_WITH_A_COLLECTOR_SKIPS_THE_FIRST_ELEMENT,
                    s -> s.collect(Collectors.toList())),
            entry(BreakableStream.COLLECT_WITH_A_COLLECTOR_SWAPS_THE_COMBINER_ARGUMENTS,
                    s -> s.parallel().collect(Collectors.toList())),
            entry(BreakableStream.TO_LIST_SKIPS_THE_FIRST_ELEMENT, Stream::toList),
            entry(BreakableStream.MIN_RETURNS_THE_MAXIMUM, s -> s.min(Comparator.naturalOrder())),
            entry(BreakableStream.MAX_RETURNS_THE_MINIMUM, s -> s.max(Comparator.naturalOrder())),
            entry(BreakableStream.COUNT_COUNTS_ONE_MORE, Stream::count),
            entry(BreakableStream.ANY_MATCH_REQUIRES_ALL, s -> s.anyMatch(e -> e > 4)),
            entry(BreakableStream.ALL_MATCH_REQUIRES_ANY, s -> s.allMatch(e -> e > 4)),
            entry(BreakableStream.NONE_MATCH_IS_NOT_ALL_MATCH, s -> s.noneMatch(e -> e > 4)),
            entry(BreakableStream.FIND_FIRST_SKIPS_THE_FIRST_ELEMENT, Stream::findFirst),
            entry(BreakableStream.FIND_ANY_RETURNS_EMPTY, Stream::findAny),
            entry(BreakableStream.ITERATOR_SKIPS_THE_FIRST_ELEMENT, s -> {
                List<Integer> seen = new ArrayList<>();
                s.iterator().forEachRemaining(seen::add);
                return seen;
            }),
            entry(BreakableStream.SPLITERATOR_SKIPS_THE_FIRST_ELEMENT, s -> {
                List<Integer> seen = new ArrayList<>();
                s.spliterator().forEachRemaining(seen::add);
                return seen;
            }),
            entry(BreakableStream.IS_PARALLEL_IS_ALWAYS_FALSE, s -> s.parallel().isParallel()),
            entry(BreakableStream.SEQUENTIAL_IS_IGNORED, s -> s.parallel().sequential().isParallel()),
            entry(BreakableStream.SEQUENTIAL_SKIPS_THE_FIRST_ELEMENT, s -> s.sequential().toList()),
            entry(BreakableStream.PARALLEL_IS_IGNORED, s -> s.parallel().isParallel()),
            entry(BreakableStream.PARALLEL_SKIPS_THE_FIRST_ELEMENT, s -> s.parallel().toList()),
            entry(BreakableStream.UNORDERED_SKIPS_THE_FIRST_ELEMENT, s -> s.unordered().count()),
            entry(BreakableStream.UNORDERED_KEEPS_THE_ORDER,
                    s -> s.unordered().spliterator().hasCharacteristics(Spliterator.ORDERED)),
            entry(BreakableStream.ON_CLOSE_SKIPS_THE_FIRST_ELEMENT, s -> s.onClose(() -> { }).toList()));

    /// For each laziness break, an intermediate operation that calls the counter it is given.
    private static final Map<Break, Function<Runnable, Function<Stream<Integer>, Stream<?>>>> LAZY = Map.ofEntries(
            entry(BreakableStream.FILTER_IS_EAGER, c -> s -> s.filter(e -> called(c))),
            entry(BreakableStream.MAP_IS_EAGER, c -> s -> s.map(e -> called(c))),
            entry(BreakableStream.FLAT_MAP_IS_EAGER, c -> s -> s.flatMap(e -> Stream.of(called(c)))),
            entry(BreakableStream.MAP_MULTI_IS_EAGER, c -> s -> s.mapMulti((e, sink) -> sink.accept(called(c)))),
            entry(BreakableStream.DISTINCT_IS_EAGER, c -> s -> s.peek(e -> c.run()).distinct()),
            entry(BreakableStream.SORTED_IS_EAGER, c -> s -> s.peek(e -> c.run()).sorted(Comparator.reverseOrder())),
            entry(BreakableStream.PEEK_IS_EAGER, c -> s -> s.peek(e -> c.run())),
            entry(BreakableStream.LIMIT_IS_EAGER, c -> s -> s.peek(e -> c.run()).limit(2)),
            entry(BreakableStream.SKIP_IS_EAGER, c -> s -> s.peek(e -> c.run()).skip(2)),
            entry(BreakableStream.TAKE_WHILE_IS_EAGER, c -> s -> s.takeWhile(e -> called(c))),
            entry(BreakableStream.DROP_WHILE_IS_EAGER, c -> s -> s.dropWhile(e -> !called(c))),
            entry(BreakableStream.GATHER_IS_EAGER, c -> s -> s.gather(Gatherer.<Integer, Integer>of((state, e, down) ->
                    called(c) && down.push(e)))));

    /// Default constructor.
    public BreakableStreamTest() {
        super();
    }

    private static Stream<Integer> jdk() {
        return new ArrayList<>(ELEMENTS).stream();
    }

    private static BreakableStream<Integer> stream(final Break... breaks) {
        return new BreakableStream<>(BreakableStreamTest::jdk, Set.of(breaks));
    }

    private static List<Object> asList(final int[] values) {
        return Arrays.stream(values).boxed().map(Object.class::cast).toList();
    }

    private static List<Object> asList(final long[] values) {
        return Arrays.stream(values).boxed().map(Object.class::cast).toList();
    }

    private static List<Object> asList(final double[] values) {
        return Arrays.stream(values).boxed().map(Object.class::cast).toList();
    }

    private static boolean called(final Runnable counter) {
        counter.run();
        return true;
    }

    @Test
    @DisplayName("Unbroken, each operation gives what it gives on the delegate, and each result break changes it")
    void eachResultBreakChangesItsResult() {
        for (final Map.Entry<Break, Function<Stream<Integer>, Object>> e : RESULTS.entrySet()) {
            Object expected = e.getValue().apply(jdk());
            assertEquals(expected, e.getValue().apply(stream()), () -> "unbroken, for " + e.getKey().description());
            assertNotEquals(expected, e.getValue().apply(stream(e.getKey())), () -> e.getKey().description());
        }
    }

    @Test
    @DisplayName("Unbroken, the intermediate operations are lazy; each eager break runs its operation when called")
    void eachLazinessBreakRunsAtOnce() {
        for (final Map.Entry<Break, Function<Runnable, Function<Stream<Integer>, Stream<?>>>> e : LAZY.entrySet()) {
            AtomicInteger unbroken = new AtomicInteger();
            e.getValue().apply(unbroken::incrementAndGet).apply(stream()).close();
            assertEquals(0, unbroken.get(), () -> "unbroken, for " + e.getKey().description());
            AtomicInteger broken = new AtomicInteger();
            Stream<?> s = e.getValue().apply(broken::incrementAndGet).apply(stream(e.getKey()));
            assertTrue(broken.get() > 0, () -> e.getKey().description());
            assertEquals(e.getValue().apply(() -> { }).apply(jdk()).toList(), s.toList(),
                    () -> "the elements, with " + e.getKey().description());
        }
    }

    @Test
    @DisplayName("An eager break keeps an unordered stream unordered, and a parallel one parallel")
    void eagerBreaksKeepTheStreamsMode() {
        Stream<Integer> unordered = new BreakableStream<>(() -> new HashSet<>(ELEMENTS).stream(),
                Set.of(BreakableStream.MAP_IS_EAGER)).map(e -> e);
        assertFalse(unordered.spliterator().hasCharacteristics(Spliterator.ORDERED));
        Stream<Integer> ordered = stream(BreakableStream.MAP_IS_EAGER).map(e -> e);
        assertTrue(ordered.spliterator().hasCharacteristics(Spliterator.ORDERED));
        assertTrue(new BreakableStream<>(() -> jdk().parallel(), Set.of(BreakableStream.MAP_IS_EAGER)).map(e -> e)
                .isParallel());
        Stream<Integer> sorted = new BreakableStream<>(() -> new HashSet<>(ELEMENTS).stream(),
                Set.of(BreakableStream.SORTED_IS_NOT_STABLE)).sorted(Comparator.naturalOrder());
        assertTrue(sorted.spliterator().hasCharacteristics(Spliterator.ORDERED), "a sort is ordered");
    }

    @Test
    @DisplayName("The unordered while breaks act on a stage without an encounter order, whatever made it so")
    void theWhileBreaksFollowTheStagesOrder() {
        Supplier<Stream<Integer>> hashed = () -> new HashSet<>(ELEMENTS).stream();
        assertEquals(0, new BreakableStream<>(hashed, Set.of(BreakableStream.TAKE_WHILE_TAKES_NOTHING_WHEN_UNORDERED))
                .takeWhile(e -> true).count());
        assertEquals(ELEMENTS.stream().sorted().toList(),
                stream(BreakableStream.TAKE_WHILE_TAKES_NOTHING_WHEN_UNORDERED).unordered().sorted()
                        .takeWhile(e -> true).toList(), "sorted() restores the encounter order");
        assertEquals(ELEMENTS.size(), new BreakableStream<>(hashed,
                Set.of(BreakableStream.DROP_WHILE_DROPS_NOTHING_WHEN_UNORDERED)).dropWhile(e -> true).count());
        assertEquals(List.of(), stream(BreakableStream.DROP_WHILE_DROPS_NOTHING_WHEN_UNORDERED).dropWhile(e -> true)
                .toList());
    }

    @Test
    @DisplayName("Unbroken, close() calls its delegate's close() once")
    void closeCallsTheDelegateOnce() {
        AtomicInteger closes = new AtomicInteger();
        Stream<Integer> jdk = jdk();
        @SuppressWarnings("unchecked")
        Stream<Integer> counting = (Stream<Integer>) Proxy.newProxyInstance(Stream.class.getClassLoader(),
                new Class<?>[] {Stream.class}, (proxy, method, args) -> {
                    if ("close".equals(method.getName())) {
                        closes.incrementAndGet();
                    }
                    return method.invoke(jdk, args);
                });
        Stream<Integer> s = new BreakableStream<>(() -> counting, Set.of());
        s.close();
        assertEquals(1, closes.get());
    }

    @Test
    @DisplayName("A delegate remade on a reuse is closed with the stream")
    void aRemadeDelegateIsClosed() {
        AtomicInteger closed = new AtomicInteger();
        Stream<Integer> reused = new BreakableStream<>(() -> jdk().onClose(closed::incrementAndGet),
                Set.of(BreakableStream.REUSE_IS_NOT_DETECTED));
        assertEquals(ELEMENTS.size(), reused.count());
        assertEquals(ELEMENTS.size(), reused.count());
        reused.close();
        assertEquals(2, closed.get(), "the first delegate and the one remade");
        List<String> ran = new ArrayList<>();
        Stream<Integer> handled = new BreakableStream<>(BreakableStreamTest::jdk,
                Set.of(BreakableStream.REUSE_IS_NOT_DETECTED)).onClose(() -> ran.add("h"));
        handled.count();
        handled.count();
        handled.count();
        handled.close();
        assertEquals(List.of("h"), ran, "a handler runs once, however often the stream was reused");
        List<String> order = new ArrayList<>();
        Stream<Integer> s = new BreakableStream<>(BreakableStreamTest::jdk,
                Set.of(BreakableStream.REUSE_IS_NOT_DETECTED)).onClose(() -> order.add("h"));
        s.count();
        Stream<Integer> later = s.map(e -> e).onClose(() -> order.add("h2"));
        assertEquals(ELEMENTS, later.toList());
        later.close();
        assertEquals(List.of("h", "h2"), order, "closing a stage on a remade delegate runs the earlier handlers first");
    }

    @Test
    @DisplayName("Closing a stage before an eager break's replacement still runs the handlers added after it")
    void anEagerBreakKeepsTheCloseHandlers() {
        List<String> ran = new ArrayList<>();
        Stream<Integer> first = stream(BreakableStream.FILTER_IS_EAGER).onClose(() -> ran.add("a"));
        Stream<Integer> later = first.filter(e -> true).onClose(() -> ran.add("b"));
        assertEquals(ELEMENTS, later.toList());
        first.close();
        assertEquals(List.of("a", "b"), ran);
        later.close();
        assertEquals(List.of("a", "b"), ran, "each handler runs once");
    }

    @Test
    @DisplayName("The empty-stream breaks throw NoSuchElementException where the stream is empty, and only there")
    void theEmptyBreaksThrowOnlyWhenEmpty() {
        Map<Break, Function<Stream<Integer>, Object>> calls = Map.of(
                BreakableStream.REDUCE_THROWS_WHEN_EMPTY, s -> s.reduce(Integer::sum),
                BreakableStream.REDUCE_WITH_AN_IDENTITY_THROWS_WHEN_EMPTY, s -> s.reduce(0, Integer::sum),
                BreakableStream.MIN_THROWS_WHEN_EMPTY, s -> s.min(Comparator.naturalOrder()),
                BreakableStream.MAX_THROWS_WHEN_EMPTY, s -> s.max(Comparator.naturalOrder()),
                BreakableStream.FIND_FIRST_THROWS_WHEN_EMPTY, Stream::findFirst,
                BreakableStream.FIND_ANY_THROWS_WHEN_EMPTY, Stream::findAny);
        for (final Map.Entry<Break, Function<Stream<Integer>, Object>> e : calls.entrySet()) {
            assertEquals(e.getValue().apply(jdk()), e.getValue().apply(stream(e.getKey())), e.getKey().description());
            assertThrows(NoSuchElementException.class, () -> e.getValue().apply(stream(e.getKey()).filter(x -> false)),
                    e.getKey().description());
            Object empty = e.getValue().apply(stream().filter(x -> false));
            assertTrue(empty.equals(Optional.empty()) || empty.equals(0), e.getKey().description());
        }
    }

    @Test
    @DisplayName("The refusals and short cuts: negative sizes, null mapped streams, toArray's array, toList's list")
    void theOtherBreaksDoWhatTheySay() {
        assertThrows(IllegalArgumentException.class, () -> stream().limit(-1));
        Stream<Integer> refused = stream();
        assertThrows(IllegalArgumentException.class, () -> refused.limit(-1));
        assertEquals(ELEMENTS.size(), refused.count(), "a refused limit leaves the stream usable, as the JDK's");
        Stream<Integer> refusedNull = stream();
        assertThrows(NullPointerException.class, () -> refusedNull.mapToInt(null));
        assertThrows(NullPointerException.class, () -> refusedNull.forEach(null));
        assertEquals(ELEMENTS.size(), refusedNull.count(), "a refused null leaves the stream usable, as the JDK's");
        Stream<Integer> brokenPeek = stream(BreakableStream.PEEK_DOES_NOT_CALL_THE_ACTION);
        assertThrows(NullPointerException.class, () -> brokenPeek.peek(null));
        assertEquals(ELEMENTS.size(), brokenPeek.count(), "a break leaves the null check as it is");
        assertEquals(38, stream(BreakableStream.REDUCE_WITH_AN_IDENTITY_THROWS_WHEN_EMPTY).parallel()
                .reduce(0, Integer::sum), "the break leaves a reduction of elements as it is");
        assertEquals(List.of(), stream(BreakableStream.LIMIT_ACCEPTS_A_NEGATIVE_SIZE).limit(-1).toList());
        assertThrows(IllegalArgumentException.class, () -> stream().skip(-1));
        assertEquals(ELEMENTS, stream(BreakableStream.SKIP_ACCEPTS_A_NEGATIVE_COUNT).skip(-1).toList());
        Function<Integer, Stream<Integer>> nullForOne = e -> e == 1 ? null : Stream.of(e);
        assertEquals(jdk().flatMap(nullForOne).toList(), stream().flatMap(nullForOne).toList());
        assertThrows(NullPointerException.class,
                () -> stream(BreakableStream.FLAT_MAP_REFUSES_A_NULL_STREAM).flatMap(nullForOne).toList());
        List<Integer[]> made = new ArrayList<>();
        Integer[] array = stream().toArray(n -> {
            Integer[] a = new Integer[n];
            made.add(a);
            return a;
        });
        assertSame(made.getLast(), array);
        Integer[] copied = stream(BreakableStream.TO_ARRAY_DOES_NOT_USE_THE_GENERATOR).toArray(Integer[]::new);
        assertArrayEquals(ELEMENTS.toArray(), copied);
        assertThrows(UnsupportedOperationException.class, () -> stream().toList().add(1));
        List<Integer> modifiable = stream(BreakableStream.TO_LIST_IS_MODIFIABLE).toList();
        modifiable.add(1);
        assertEquals(ELEMENTS.size() + 1, modifiable.size());
    }

    @Test
    @DisplayName("flatMap closes each mapped stream with its other breaks, and not with the one that leaves them open")
    void flatMapClosesTheMappedStreams() {
        for (final Break b : List.of(BreakableStream.FLAT_MAP_KEEPS_ONE_OF_EACH,
                BreakableStream.FLAT_MAP_READS_MAPPED_STREAMS_EAGERLY, BreakableStream.FLAT_MAP_IS_EAGER)) {
            AtomicInteger closed = new AtomicInteger();
            stream(b).flatMap(e -> Stream.of(e).onClose(closed::incrementAndGet)).toList();
            assertEquals(ELEMENTS.size(), closed.get(), b.description());
        }
        AtomicInteger closed = new AtomicInteger();
        assertEquals(ELEMENTS, stream(BreakableStream.FLAT_MAP_DOES_NOT_CLOSE_THE_MAPPED_STREAMS)
                .flatMap(e -> Stream.of(e).onClose(closed::incrementAndGet)).toList());
        assertEquals(0, closed.get());
    }

    @Test
    @DisplayName("The short-circuiting breaks read the whole stream, and give the same results on a finite one")
    void theShortCircuitBreaksReadTheWholeStream() {
        Map<Break, Function<Stream<Integer>, Object>> calls = Map.of(
                BreakableStream.LIMIT_DOES_NOT_SHORT_CIRCUIT, s -> s.limit(2).toList(),
                BreakableStream.TAKE_WHILE_DOES_NOT_SHORT_CIRCUIT, s -> s.takeWhile(e -> e != 4).toList(),
                BreakableStream.FIND_FIRST_DOES_NOT_SHORT_CIRCUIT, Stream::findFirst,
                BreakableStream.FIND_ANY_DOES_NOT_SHORT_CIRCUIT, s -> s.findAny().isPresent(),
                BreakableStream.ANY_MATCH_DOES_NOT_SHORT_CIRCUIT, s -> s.anyMatch(e -> e == 3),
                BreakableStream.ALL_MATCH_DOES_NOT_SHORT_CIRCUIT, s -> s.allMatch(e -> e != 3),
                BreakableStream.NONE_MATCH_DOES_NOT_SHORT_CIRCUIT, s -> s.noneMatch(e -> e == 3));
        for (final Map.Entry<Break, Function<Stream<Integer>, Object>> e : calls.entrySet()) {
            AtomicInteger read = new AtomicInteger();
            assertEquals(e.getValue().apply(jdk()), e.getValue().apply(stream(e.getKey()).peek(x ->
                    read.incrementAndGet())), e.getKey().description());
            assertEquals(ELEMENTS.size(), read.get(), () -> e.getKey().description() + ": the elements read");
        }
    }

    @Test
    @DisplayName("Unbroken, it detects reuse; with REUSE_IS_NOT_DETECTED, a second use remakes the delegate")
    void reuse() {
        Stream<Integer> s = stream();
        assertEquals(ELEMENTS.size(), s.map(e -> e).count());
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> s.filter(x -> true));
        assertEquals("stream has already been operated upon or closed", e.getMessage());
        Stream<Integer> reused = stream(BreakableStream.REUSE_IS_NOT_DETECTED);
        assertEquals(ELEMENTS, reused.map(x -> x).toList());
        assertEquals(ELEMENTS, reused.filter(x -> true).toList());
        assertEquals(ELEMENTS.size(), reused.count());
        Stream<Integer> used = stream();
        used.parallel().toList();
        used.close();
        for (final Break b : List.of(BreakableStream.CLOSE_RUNS_THE_HANDLERS_IN_REVERSE,
                BreakableStream.ON_CLOSE_RUNS_THE_HANDLER_AT_ONCE)) {
            Stream<Integer> counted = stream(b);
            counted.count();
            assertThrows(IllegalStateException.class, () -> counted.onClose(() -> { }),
                    () -> "onClose after count, with " + b.description());
        }
        List<String> refused = new ArrayList<>();
        Stream<Integer> again = stream(BreakableStream.CLOSE_RUNS_THE_HANDLERS_AGAIN);
        again.count();
        assertThrows(IllegalStateException.class, () -> again.onClose(() -> refused.add("h")));
        again.close();
        again.close();
        assertEquals(List.of(), refused, "a handler onClose refused should never run");
    }

    @Test
    @DisplayName("Unbroken, close runs the handlers of every stage as the JDK does, a throwing source's included")
    void closeIsTheJdksUnbroken() {
        assertSameClose(BreakableStreamTest::withHandlers, () -> withHandlers(stream()));
        assertSameClose(() -> throwingSource(false, false), () -> throwingSource(true, false));
        assertSameClose(() -> throwingSource(false, true), () -> throwingSource(true, true));
    }

    /// A stream, the JDK's or a breakable over it, over a source whose handler throws `a`, with two handlers added:
    /// one throwing `b`, and one throwing `c`, or, where `repeated`, the source's `a` again.
    private static Stream<Integer> throwingSource(final boolean breakable, final boolean repeated) {
        RuntimeException a = new IllegalStateException("a");
        Supplier<Stream<Integer>> source = () -> jdk().onClose(() -> {
            throw a;
        });
        Stream<Integer> s = breakable ? new BreakableStream<>(source, Set.of()) : source.get();
        RuntimeException last = repeated ? a : new UnsupportedOperationException("c");
        return s.onClose(() -> {
            throw new IllegalArgumentException("b");
        }).onClose(() -> {
            throw last;
        });
    }

    private static Stream<Integer> withHandlers() {
        return withHandlers(jdk());
    }

    private static Stream<Integer> withHandlers(final Stream<Integer> s) {
        return s.onClose(() -> {
            throw new IllegalStateException("x");
        }).map(e -> e).onClose(() -> {
            throw new IllegalArgumentException("y");
        });
    }

    /// Asserts that closing the two streams throws alike: the same class and message, with suppressed exceptions
    /// alike, recursively.
    private static void assertSameClose(final Supplier<Stream<Integer>> jdk, final Supplier<Stream<Integer>> broken) {
        Stream<Integer> expected = jdk.get();
        Stream<Integer> actual = broken.get();
        RuntimeException e = assertThrows(RuntimeException.class, expected::close);
        RuntimeException a = assertThrows(RuntimeException.class, actual::close);
        assertEquals(describe(e), describe(a));
    }

    private static String describe(final Throwable t) {
        return t.getClass().getSimpleName() + "(" + t.getMessage() + ")" + Arrays.stream(t.getSuppressed())
                .map(BreakableStreamTest::describe).toList();
    }

    @Test
    @DisplayName("The close breaks run the handlers as they say, and close through a mapToInt stage loses them")
    void theCloseBreaksDoWhatTheySay() {
        assertEquals(List.of("c", "b", "a"), ran(BreakableStream.CLOSE_RUNS_THE_HANDLERS_IN_REVERSE, false));
        assertEquals(List.of("a"), ran(BreakableStream.CLOSE_STOPS_AT_THE_FIRST_EXCEPTION, true));
        assertEquals(List.of("a", "b", "c", "a", "b", "c"), ran(BreakableStream.CLOSE_RUNS_THE_HANDLERS_AGAIN, false));
        assertEquals(List.of("a", "b", "c"), ran(null, false));
        List<String> afterError = new ArrayList<>();
        Stream<Integer> erring = stream(BreakableStream.CLOSE_RUNS_THE_HANDLERS_IN_REVERSE).onClose(() ->
                afterError.add("a")).onClose(() -> {
                    throw new AssertionError("b");
                });
        assertThrows(AssertionError.class, erring::close);
        assertEquals(List.of("a"), afterError, "the runner runs every handler after an Error too");
        RuntimeException first = new IllegalStateException("first");
        Stream<Integer> dropped = stream(BreakableStream.CLOSE_DOES_NOT_SUPPRESS_LATER_EXCEPTIONS).onClose(() -> {
            throw first;
        }).onClose(() -> {
            throw new IllegalArgumentException("second");
        });
        assertSame(first, assertThrows(IllegalStateException.class, dropped::close));
        assertEquals(0, first.getSuppressed().length);
        RuntimeException same = new IllegalStateException("same");
        Stream<Integer> repeated = stream(BreakableStream.CLOSE_THROWS_ILLEGAL_ARGUMENT_ON_A_REPEATED_EXCEPTION)
                .onClose(() -> {
                    throw same;
                }).onClose(() -> {
                    throw same;
                });
        assertThrows(IllegalArgumentException.class, repeated::close);
        List<String> handlers = new ArrayList<>();
        Stream<Integer> lost = stream(BreakableStream.MAP_TO_INT_LOSES_THE_CLOSE_HANDLERS).onClose(() ->
                handlers.add("a"));
        IntStream ints = lost.mapToInt(e -> e);
        assertEquals(ELEMENTS.stream().mapToInt(e -> e).sum(), ints.sum());
        ints.close();
        assertEquals(List.of(), handlers);
        List<String> early = new ArrayList<>();
        Stream<Integer> atOnce = stream(BreakableStream.ON_CLOSE_RUNS_THE_HANDLER_AT_ONCE).onClose(() ->
                early.add("a"));
        assertEquals(List.of("a"), early);
        atOnce.close();
        assertEquals(List.of("a"), early);
    }

    /// The handlers that ran, after closing (twice) a stream with the break, or none, and handlers a, b and c, the
    /// first throwing where `throwing`.
    private static List<String> ran(final Break b, final boolean throwing) {
        List<String> ran = new ArrayList<>();
        Stream<Integer> s = (b == null ? stream() : stream(b)).onClose(() -> {
            ran.add("a");
            if (throwing) {
                throw new IllegalStateException("a");
            }
        }).filter(e -> true).onClose(() -> ran.add("b")).onClose(() -> ran.add("c"));
        if (throwing) {
            assertThrows(IllegalStateException.class, s::close);
        } else {
            s.close();
            s.close();
        }
        return ran;
    }

    @Test
    @DisplayName("It refuses a null source, a source that gives null, and serialization")
    void refusals() {
        assertThrows(NullPointerException.class, () -> new BreakableStream<Integer>(null, Set.of()));
        assertThrows(NullPointerException.class, () -> new BreakableStream<Integer>(() -> null, Set.of()));
        assertThrows(NullPointerException.class, () -> stream().onClose(null));
        assertThrows(NotSerializableException.class, () -> {
            try (ObjectOutputStream out = new ObjectOutputStream(new ByteArrayOutputStream())) {
                out.writeObject(stream());
            }
        });
        assertFalse(stream().isParallel());
        assertTrue(new BreakableStream<>(() -> jdk().parallel(), Set.of()).isParallel());
    }
}
