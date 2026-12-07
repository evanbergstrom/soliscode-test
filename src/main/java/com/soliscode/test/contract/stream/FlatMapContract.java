/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertLazy;
import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static com.soliscode.test.contract.stream.StreamChecks.infinite;
import static com.soliscode.test.contract.stream.StreamChecks.matching;
import static com.soliscode.test.contract.stream.StreamChecks.rank;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the [flatMap(Function)][java.util.stream.Stream#flatMap(java.util.function.Function)] method of a
/// [java.util.stream.Stream]: it is lazy, replaces each element with the elements of its mapped stream, in encounter
/// order where the stream is ordered, and takes a `null` mapped stream as empty, as its Javadoc says.
/// It reads the Javadoc more strictly in one place, and says so: `flatMap` reads each mapped stream only as far as the
/// operations after it need, so that a short-circuiting operation ends on a mapped stream that is infinite. The Javadoc
/// does not say so; the JDK has done it since JDK 10, and the short-circuiting tests of the other contracts rely on it.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#flatMap(java.util.function.Function)
public interface FlatMapContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `flatMap` calls its function only once a terminal operation runs.
    @Test
    @DisplayName("flatMap() is lazy")
    default void flatMapIsLazy() {
        assertLazy(stream(), (s, called) -> s.flatMap(e -> {
            called.run();
            return Stream.of(e);
        }), "flatMap");
    }

    /// Tests that `flatMap(e -> Stream.of(e, e))` gives each element twice.
    @Test
    @DisplayName("flatMap() replaces each element with its mapped stream")
    default void flatMapReplacesEachElement() {
        List<T> twice = new ArrayList<>();
        for (final T e : elements()) {
            twice.add(e);
            twice.add(e);
        }
        assertSameElements(twice, stream().flatMap(e -> Stream.of(e, e)).toList(), ordered(),
                "flatMap(e -> Stream.of(e, e))");
    }

    /// Tests that a `null` mapped stream is taken as empty.
    @Test
    @DisplayName("flatMap() takes a null mapped stream as empty")
    default void flatMapTakesANullStreamAsEmpty() {
        List<T> elements = elements();
        assertSameElements(matching(elements, e -> rank(elements, e) != 1),
                stream().flatMap(e -> rank(elements, e) == 1 ? null : Stream.of(e)).toList(), ordered(),
                "flatMap(rank is 1 ? null : Stream.of(e))");
    }

    /// Tests that `flatMap` reads a mapped stream that is infinite only as far as `findFirst()` needs.
    @Test
    @DisplayName("flatMap() reads its mapped streams lazily")
    default void flatMapReadsMappedStreamsLazily() {
        StreamChecks.assertEnds(() -> assertTrue(infinite(stream(), "flatMap then findFirst()").findFirst()
                .isPresent(), "findFirst() of an infinite stream found nothing"), elements());
    }

    /// Tests that each mapped stream is closed after its contents are placed in the stream, as the Javadoc says.
    @Test
    @DisplayName("flatMap() closes each mapped stream")
    default void flatMapClosesEachMappedStream() {
        List<T> elements = elements();
        AtomicInteger closed = new AtomicInteger();
        assertSameElements(elements, stream().flatMap(e -> Stream.of(e).onClose(closed::incrementAndGet)).toList(),
                ordered(), "flatMap(e -> Stream.of(e).onClose(...))");
        assertEquals(elements.size(), closed.get(), "the mapped streams closed");
    }
}
