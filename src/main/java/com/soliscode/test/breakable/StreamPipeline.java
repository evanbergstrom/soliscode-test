/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.breakable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Spliterator;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.jspecify.annotations.Nullable;

/// What every [BreakableStream] made from one source shares: the close handlers added to any of its stages, whether
/// it has been closed, and, where a close break is set, how its own runner runs the handlers. Also the two ways a
/// break replaces a delegate: at once (an eager break) or when traversed.
final class StreamPipeline {

    /// The handlers added to the pipeline, in the order they were added.
    private final List<Runnable> handlers = Collections.synchronizedList(new ArrayList<>());

    /// The streams that replaced a delegate, an eager or a lazy break's, in the order made: a stage built on one is
    /// not reached by closing a stage before it, so closing any stage closes these too.
    private final List<Stream<?>> replacements = Collections.synchronizedList(new ArrayList<>());

    /// The source's first stream, the first stage's delegate: closed first once a delegate has been remade on a reuse,
    /// so that a stage built on a remade delegate still runs the handlers added before it. `null` until the first stage
    /// sets it.
    private @Nullable Stream<?> first;

    /// Whether a delegate has been remade on a reuse.
    private boolean remade;

    /// Whether the pipeline has been closed.
    private final AtomicBoolean closed = new AtomicBoolean();

    /// Whether the runner runs the handlers last added first.
    private final boolean reverse;

    /// Whether the runner stops at the first exception.
    private final boolean stopAtFirst;

    /// Whether the runner drops the exceptions after the first.
    private final boolean dropLater;

    /// Whether the runner adds every later exception to the first, the first itself included.
    private final boolean suppressItself;

    /// Creates a pipeline whose runner runs its handlers as the given close breaks say.
    StreamPipeline(final boolean reverseArg, final boolean stopAtFirstArg, final boolean dropLaterArg,
                   final boolean suppressItselfArg) {
        this.reverse = reverseArg;
        this.stopAtFirst = stopAtFirstArg;
        this.dropLater = dropLaterArg;
        this.suppressItself = suppressItselfArg;
    }

    /// Whether the pipeline's own runner runs its handlers: where a close break that reorders or regroups them is set.
    /// Otherwise each handler is registered on the delegate, and the JDK runs them.
    boolean runsHandlers() {
        return reverse || stopAtFirst || dropLater || suppressItself;
    }

    /// Records a handler added to a stage of the pipeline.
    void record(final Runnable handler) {
        handlers.add(handler);
    }

    /// Marks the pipeline closed, and returns whether it was closed before.
    boolean markClosed() {
        return closed.getAndSet(true);
    }

    /// Runs the handlers as the pipeline's close breaks say.
    void run() {
        run(handlers(), reverse, stopAtFirst, dropLater, suppressItself);
    }

    /// Runs the handlers as `BaseStream.onClose` says: in the order added, every one, the first exception thrown
    /// with the later ones suppressed in it, unless one is the first itself. Like the JDK's, it catches any
    /// `Throwable` a handler throws, an `Error` included.
    void runAsDocumented() {
        run(handlers(), false, false, false, false);
    }

    private List<Runnable> handlers() {
        synchronized (handlers) {
            return new ArrayList<>(handlers);
        }
    }

    // ReferenceEquality: an exception cannot suppress itself, the same object, as BaseStream.onClose says.
    @SuppressWarnings("ReferenceEquality")
    private static void run(final List<Runnable> toRun, final boolean reversed, final boolean stop,
                            final boolean drop, final boolean itself) {
        if (reversed) {
            Collections.reverse(toRun);
        }
        @Nullable Throwable first = null;
        for (final Runnable handler : toRun) {
            try {
                handler.run();
            } catch (final Throwable e) {
                if (first == null) {
                    first = e;
                    if (stop) {
                        break;
                    }
                } else if (!drop && (itself || e != first)) {
                    first.addSuppressed(e);
                }
            }
        }
        if (first instanceof RuntimeException e) {
            throw e;
        }
        if (first instanceof Error e) {
            throw e;
        }
        if (first != null) {
            throw new IllegalStateException("a close handler threw a checked exception", first);
        }
    }

    /// Sets the source's first stream, which closing any stage closes first.
    void first(final Stream<?> stream) {
        first = stream;
    }

    /// Records a stream made to stand for a delegate, a replacement or a delegate remade on a reuse, so that closing
    /// any stage closes it too.
    void track(final Stream<?> stream) {
        replacements.add(stream);
    }

    /// Records a delegate remade on a reuse, so that closing any stage closes it, and the source's first stream first.
    void remade(final Stream<?> stream) {
        remade = true;
        track(stream);
    }

    /// Closes a stage: closes the source's first stream where a delegate has been remade and it is not the stage's,
    /// closes the stage's delegate, then closes the streams that stand for a delegate, in the order made, every one,
    /// the first exception thrown with the later ones suppressed, as `BaseStream.onClose` says of handlers. Unbroken,
    /// with nothing remade or replaced, it is the delegate's `close()` alone.
    void close(final Stream<?> delegate) {
        List<Runnable> closes = new ArrayList<>();
        Stream<?> source = first;
        if (remade && source != null && !source.equals(delegate)) {
            closes.add(source::close);
        }
        closes.add(delegate::close);
        synchronized (replacements) {
            for (final Stream<?> replacement : replacements) {
                closes.add(replacement::close);
            }
        }
        run(closes, false, false, false, false);
    }

    /// Runs a stream to a list at once, through its spliterator, and returns a stream over the list: parallel where
    /// it was, unordered where its spliterator was not `ORDERED`, and whose close closes it. The pipeline closes it
    /// with its other stages.
    <R extends @Nullable Object> Stream<R> eagerly(final Stream<R> stream) {
        boolean parallel = stream.isParallel();
        Spliterator<R> spliterator = stream.spliterator();
        List<R> list = new ArrayList<>();
        spliterator.forEachRemaining(list::add);
        Stream<R> replacement = (parallel ? list.parallelStream() : list.stream()).onClose(stream::close);
        replacements.add(replacement);
        return spliterator.hasCharacteristics(Spliterator.ORDERED) ? replacement : replacement.unordered();
    }

    /// Returns a stream that, when traversed, reads a stream to a list, through its spliterator, and gives `f` of the
    /// list: parallel where the stream was, unordered where its spliterator was not `ORDERED` unless `ordered` (a sort
    /// is), and whose close closes it. The pipeline closes it with its other stages.
    <R extends @Nullable Object> Stream<R> lazily(final Stream<R> stream, final UnaryOperator<List<R>> f,
                                                  final boolean ordered) {
        boolean parallel = stream.isParallel();
        Spliterator<R> spliterator = stream.spliterator();
        Stream<R> replacement = StreamSupport.stream(() -> {
            List<R> list = new ArrayList<>();
            spliterator.forEachRemaining(list::add);
            return new ArrayList<>(f.apply(list)).spliterator();
        }, Spliterator.ORDERED | Spliterator.SIZED | Spliterator.SUBSIZED, parallel).onClose(stream::close);
        replacements.add(replacement);
        return ordered || spliterator.hasCharacteristics(Spliterator.ORDERED) ? replacement : replacement.unordered();
    }
}
