/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.rank;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/// Contract for the [close()][java.util.stream.BaseStream#close()] method of a [java.util.stream.Stream], with what
/// `onClose`'s Javadoc says of the handlers: closing a stream runs "all close handlers for this stream pipeline", those
/// added on every stage, "in the order they were added", every one "even if earlier close handlers throw exceptions";
/// the first exception is thrown, with the later ones suppressed, unless one is the first itself.
///
/// It reads the Javadoc more strictly in one place, and says so: a second `close()` runs no handler again. The Javadoc
/// does not say so, so it is tested only where [#closeRunsHandlersOnce()] claims it.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.BaseStream#close()
public interface CloseContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that handlers added on three stages run on `close()`, in the order they were added.
    @Test
    @DisplayName("close() runs the handlers in the order they were added")
    default void closeRunsTheHandlersInOrder() {
        List<String> ran = Collections.synchronizedList(new ArrayList<>());
        Stream<T> stream = stream().onClose(() -> ran.add("a")).filter(e -> true).onClose(() -> ran.add("b"))
                .map(e -> e).onClose(() -> ran.add("c"));
        stream.close();
        assertEquals(List.of("a", "b", "c"), ran, "the handlers that ran, in order");
    }

    /// Tests that every handler runs when some throw.
    @Test
    @DisplayName("close() runs every handler when some throw")
    default void closeRunsEveryHandlerWhenSomeThrow() {
        List<String> ran = Collections.synchronizedList(new ArrayList<>());
        Stream<T> stream = stream().onClose(() -> {
            ran.add("a");
            throw new IllegalStateException("a");
        }).onClose(() -> ran.add("b")).onClose(() -> {
            ran.add("c");
            throw new IllegalStateException("c");
        });
        assertThrows(IllegalStateException.class, stream::close, "close() with handlers that throw");
        assertEquals(List.of("a", "b", "c"), ran, "the handlers that ran, in order");
    }

    /// Tests that the first exception is thrown, with the later ones suppressed in order.
    @Test
    @DisplayName("close() suppresses the later exceptions in the first")
    default void closeSuppressesTheLaterExceptions() {
        RuntimeException first = new IllegalStateException("first");
        RuntimeException second = new IllegalArgumentException("second");
        RuntimeException third = new UnsupportedOperationException("third");
        Stream<T> stream = stream().onClose(() -> {
            throw first;
        }).onClose(() -> {
            throw second;
        }).onClose(() -> {
            throw third;
        });
        RuntimeException thrown = assertThrows(RuntimeException.class, stream::close, "close()");
        assertSame(first, thrown, "close() should throw the first exception");
        assertArrayEquals(new Throwable[] {second, third}, thrown.getSuppressed(),
                "the first exception should suppress the later ones, in order");
    }

    /// Tests that an exception thrown by two handlers is thrown once, not suppressing itself.
    @Test
    @DisplayName("close() does not suppress an exception in itself")
    default void closeDoesNotSuppressAnExceptionInItself() {
        RuntimeException same = new IllegalStateException("same");
        Stream<T> stream = stream().onClose(() -> {
            throw same;
        }).onClose(() -> {
            throw same;
        });
        RuntimeException thrown = assertThrows(RuntimeException.class, stream::close, "close()");
        assertSame(same, thrown, "close() should throw the exception the handlers threw");
        assertEquals(0, thrown.getSuppressed().length, "an exception cannot suppress itself");
    }

    /// Tests that closing a primitive stage made by `mapToInt` runs the handlers added before it and after it, in
    /// order; and that closing the reference stage does too.
    @Test
    @DisplayName("close() of either stage runs the handlers in order")
    default void closeThroughEitherStageKeepsTheOrder() {
        List<T> elements = elements();
        List<String> ran = Collections.synchronizedList(new ArrayList<>());
        Stream<T> stream = stream().onClose(() -> ran.add("a"));
        IntStream ranks = stream.mapToInt(e -> rank(elements, e)).onClose(() -> ran.add("b"));
        ranks.close();
        assertEquals(List.of("a", "b"), ran, "closing the IntStream: the handlers that ran, in order");
        ran.clear();
        Stream<T> other = stream().onClose(() -> ran.add("a"));
        IntStream otherRanks = other.mapToInt(e -> rank(elements, e)).onClose(() -> ran.add("b"));
        other.close();
        assertEquals(List.of("a", "b"), ran, "closing the Stream: the handlers that ran, in order");
        otherRanks.close();
    }

    /// Tests, where [#closeRunsHandlersOnce()] claims it, that a second `close()` runs no handler again.
    @Test
    @DisplayName("close() a second time runs no handler again, where claimed")
    default void closeTwiceRunsTheHandlersOnce() {
        if (!closeRunsHandlersOnce()) {
            return;
        }
        List<String> ran = Collections.synchronizedList(new ArrayList<>());
        Stream<T> stream = stream().onClose(() -> ran.add("a")).map(e -> e).onClose(() -> ran.add("b"));
        stream.close();
        stream.close();
        assertEquals(List.of("a", "b"), ran, "the handlers that ran, after two close()s");
    }
}
