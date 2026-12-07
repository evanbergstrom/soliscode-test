/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.provider;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Spliterator;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;

/// Factories of [StreamProvider]s: a source of new streams with the elements each holds.
///
/// @since 0.1.8
public final class StreamProviders {

    /// The fewest distinct elements a provider gives: three, so that `takeWhile` differs from `filter`.
    private static final int MINIMUM_DISTINCT = 3;

    private StreamProviders() { }

    /// A provider of ordered streams: each call of `streams` makes a new stream holding `elements`, in that order.
    ///
    /// @param streams  makes a new stream on each call
    /// @param elements the elements each stream holds, in encounter order, copied: at least three that differ;
    ///                 nulls and duplicates are kept
    /// @param <T> the type of the elements
    /// @return the provider
    /// @throws NullPointerException if `streams` or `elements` is null
    /// @throws IllegalArgumentException if fewer than three elements differ
    public static <T extends @Nullable Object> StreamProvider<T> of(final Supplier<? extends Stream<T>> streams,
                                                                    final List<? extends T> elements) {
        return provider(streams, elements, true);
    }

    /// A provider of unordered streams: each call of `streams` makes a new stream holding `elements`, in any order.
    ///
    /// @param streams  makes a new stream on each call
    /// @param elements the elements each stream holds, copied: at least three that differ; nulls and duplicates are
    ///                 kept
    /// @param <T> the type of the elements
    /// @return the provider
    /// @throws NullPointerException if `streams` or `elements` is null
    /// @throws IllegalArgumentException if fewer than three elements differ
    public static <T extends @Nullable Object> StreamProvider<T> ofUnordered(
            final Supplier<? extends Stream<T>> streams, final List<? extends T> elements) {
        return provider(streams, elements, false);
    }

    /// A provider of a collection's `stream()`s. The elements are the collection's, copied in its iteration order;
    /// the streams are ordered where the collection's spliterator reports [Spliterator#ORDERED]. The collection must
    /// not change while the provider is used.
    ///
    /// @param collection the collection
    /// @param <T> the type of the elements
    /// @return the provider
    /// @throws NullPointerException if `collection` is null
    /// @throws IllegalArgumentException if fewer than three of its elements differ
    public static <T extends @Nullable Object> StreamProvider<T> stream(final Collection<T> collection) {
        Objects.requireNonNull(collection, "collection");
        return provider(collection::stream, new ArrayList<>(collection), isOrdered(collection));
    }

    /// A provider of a collection's `parallelStream()`s, as [#stream(Collection)] is of its `stream()`s.
    ///
    /// @param collection the collection
    /// @param <T> the type of the elements
    /// @return the provider
    /// @throws NullPointerException if `collection` is null
    /// @throws IllegalArgumentException if fewer than three of its elements differ
    public static <T extends @Nullable Object> StreamProvider<T> parallelStream(final Collection<T> collection) {
        Objects.requireNonNull(collection, "collection");
        return provider(collection::parallelStream, new ArrayList<>(collection), isOrdered(collection));
    }

    private static boolean isOrdered(final Collection<?> collection) {
        return collection.spliterator().hasCharacteristics(Spliterator.ORDERED);
    }

    private static <T extends @Nullable Object> StreamProvider<T> provider(
            final Supplier<? extends Stream<T>> streams, final List<? extends T> elements, final boolean ordered) {
        Objects.requireNonNull(streams, "streams");
        Objects.requireNonNull(elements, "elements");
        List<T> copy = Collections.unmodifiableList(new ArrayList<>(elements));
        long distinct = copy.stream().distinct().count();
        if (distinct < MINIMUM_DISTINCT) {
            throw new IllegalArgumentException("elements has " + distinct + " distinct elements: a stream provider "
                    + "needs at least " + MINIMUM_DISTINCT);
        }
        return new StreamProvider<>() {
            @Override
            public Stream<T> stream() {
                return streams.get();
            }

            @Override
            public List<T> elements() {
                return copy;
            }

            @Override
            public boolean ordered() {
                return ordered;
            }
        };
    }
}
