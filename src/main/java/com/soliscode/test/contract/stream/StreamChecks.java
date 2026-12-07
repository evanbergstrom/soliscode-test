/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.opentest4j.AssertionFailedError;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// What the stream contracts share: an element's rank, the expected results computed from the provider's elements
/// with plain loops, never through a stream, comparison in order or as multisets, the empty stream, and the guarded
/// infinite stream of the short-circuiting tests.
final class StreamChecks {

    /// How many elements the infinite stream gives, across all threads, before each further one fails the test.
    static final long INFINITE_BOUND = 100_000;

    private StreamChecks() { }

    /// An element's rank: its index among the distinct elements, in first-occurrence order, by `Objects.equals`; -1
    /// if absent. Ranks are dense, so that with at least three distinct elements, ranks 0, 1 and 2 each belong to one,
    /// however the elements repeat. It is the number of distinct elements before the first that equals `e`, counted
    /// in a `HashSet`, so that a call takes time in proportion to the number of elements (their `hashCode` must agree
    /// with their `equals`, as `Object`'s Javadoc requires).
    static int rank(final List<?> elements, final @Nullable Object e) {
        Set<@Nullable Object> seen = new HashSet<>();
        for (final Object x : elements) {
            if (Objects.equals(x, e)) {
                return seen.size();
            }
            seen.add(x);
        }
        return -1;
    }

    private static int indexOf(final List<?> list, final @Nullable Object e) {
        for (int i = 0; i < list.size(); i++) {
            if (Objects.equals(list.get(i), e)) {
                return i;
            }
        }
        return -1;
    }

    /// The elements with each repeat removed, in first-occurrence order.
    static <T extends @Nullable Object> List<T> distinct(final List<T> elements) {
        List<T> distinct = new ArrayList<>();
        for (final T e : elements) {
            if (indexOf(distinct, e) < 0) {
                distinct.add(e);
            }
        }
        return distinct;
    }

    /// The elements that match, in order.
    static <T extends @Nullable Object> List<T> matching(final List<T> elements, final Predicate<T> p) {
        List<T> matching = new ArrayList<>();
        for (final T e : elements) {
            if (p.test(e)) {
                matching.add(e);
            }
        }
        return matching;
    }

    /// The elements sorted by a comparator, stably (`List.sort` is).
    static <T extends @Nullable Object> List<T> sorted(final List<T> elements, final Comparator<? super T> c) {
        List<T> sorted = new ArrayList<>(elements);
        sorted.sort(c);
        return sorted;
    }

    /// The element of the highest rank: the last of the distinct elements.
    static <T extends @Nullable Object> T highestRanked(final List<T> elements) {
        return distinct(elements).getLast();
    }

    /// Asserts that `actual` holds `expected`: in order where `ordered`, else as multisets.
    static void assertSameElements(final List<?> expected, final List<?> actual, final boolean ordered,
                                   final String call) {
        if (ordered) {
            assertEquals(expected, actual, () -> call + " gave the wrong elements, or in the wrong order");
        } else {
            assertTrue(isPermutation(expected, actual), () -> call + " gave " + actual
                    + ", which is not, in any order, " + expected);
        }
    }

    /// Whether two lists hold the same elements, each as often, in any order.
    static boolean isPermutation(final List<?> a, final List<?> b) {
        return a.size() == b.size() && isSubMultiset(a, b);
    }

    /// Whether each element of `sub` is in `of` at least as often as in `sub`.
    static boolean isSubMultiset(final List<?> sub, final List<?> of) {
        List<@Nullable Object> rest = new ArrayList<>(of);
        for (final Object e : sub) {
            if (!rest.remove(e)) {
                return false;
            }
        }
        return true;
    }

    /// How often an element is in a list, by `Objects.equals`.
    static int frequency(final List<?> list, final @Nullable Object e) {
        return Collections.frequency(list, e);
    }

    /// Asserts that a call selects `expected`: an `Optional` of it, or, where it is `null`, a
    /// `NullPointerException`, as `findFirst`, `findAny`, `min`, `max` and `reduce(BinaryOperator)` say.
    static <T extends @Nullable Object> void assertSelects(final T expected,
                                                           final Supplier<Optional<T>> call, final String name) {
        if (expected == null) {
            assertThrows(NullPointerException.class, call::get, () -> name + " selected null, and should throw "
                    + "NullPointerException");
        } else {
            assertEquals(Optional.of(expected), call.get(), () -> name + " selected the wrong element");
        }
    }

    /// Asserts that `findFirst` selects `expected`, the first element of an ordered stream; or, where the stream is
    /// parallel and the elements hold `null`, that it may throw `NullPointerException` instead. JDK 25's parallel
    /// `findFirst` throws it when an element other than the one selected is `null` (145 times in 20,000 on
    /// `Stream.of(3, 1, null, 4, 1, 5, 9)`).
    static <T extends @Nullable Object> void assertSelectsFirst(final List<T> elements, final T expected,
                                                                final Stream<T> stream, final String name) {
        boolean parallel = stream.isParallel();
        Supplier<Optional<T>> call = stream::findFirst;
        if (parallel && expected != null && elements.contains(null)) {
            Optional<T> selected;
            try {
                selected = call.get();
            } catch (final NullPointerException e) {
                return;
            }
            assertEquals(Optional.of(expected), selected, () -> name + " selected the wrong element");
            return;
        }
        assertSelects(expected, call, name);
    }

    /// Asserts that a call selects some element of `elements`: an `Optional` of a non-null one, or, where the
    /// elements hold `null`, either that or a `NullPointerException`.
    static <T extends @Nullable Object> void assertSelectsAMember(final List<T> elements,
                                                                  final Supplier<Optional<T>> call,
                                                                  final String name) {
        Optional<T> selected;
        try {
            selected = call.get();
        } catch (final NullPointerException e) {
            assertTrue(elements.contains(null), () -> name + " threw NullPointerException, and no element is null");
            return;
        }
        assertTrue(selected.isPresent(), () -> name + " selected nothing from a stream of " + elements);
        assertTrue(elements.contains(selected.get()), () -> name + " selected " + selected.get()
                + ", which is not one of " + elements);
    }

    /// Asserts that an intermediate operation is lazy: the function it is given, which calls `called`, is not called
    /// before a terminal operation. Whether, or how often, a terminal operation calls it is not checked: `Stream`'s
    /// Javadoc lets an implementation elide calls.
    static <T extends @Nullable Object> void assertLazy(final Stream<T> stream,
                                                        final BiFunction<Stream<T>, Runnable, Stream<?>> operation,
                                                        final String name) {
        AtomicInteger calls = new AtomicInteger();
        Stream<?> result = operation.apply(stream, calls::incrementAndGet);
        assertEquals(0, calls.get(), () -> name + " ran before a terminal operation: an intermediate operation is "
                + "lazy");
        result.close();
    }

    /// An infinite stream made from the stream under test by its own `flatMap`, each element repeated forever by
    /// `Stream.generate`. Past [#INFINITE_BOUND] elements, across all threads, each further one throws an
    /// [AssertionFailedError], so that an operation that does not short-circuit fails rather than hangs.
    static <T extends @Nullable Object> Stream<T> infinite(final Stream<T> stream, final String name) {
        AtomicLong given = new AtomicLong();
        return stream.flatMap(e -> Stream.generate(() -> {
            if (given.incrementAndGet() > INFINITE_BOUND) {
                throw new AssertionFailedError(name + " read more than " + INFINITE_BOUND + " elements of an "
                        + "infinite stream: it does not short-circuit, or flatMap reads its mapped streams eagerly");
            }
            return e;
        }));
    }

    /// Asserts that a call that selects an element of an infinite stream ends: it returns, or, where the elements
    /// hold `null`, it may throw `NullPointerException` because the element it selected is `null`, as `findFirst` and
    /// `findAny` say.
    static void assertEnds(final Runnable call, final List<?> elements) {
        if (!elements.contains(null)) {
            call.run();
            return;
        }
        try {
            call.run();
        } catch (final NullPointerException e) {
            // The element selected is null: the call ended.
            return;
        }
    }
}
