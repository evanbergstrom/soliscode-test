/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.provider;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collector;

import org.jspecify.annotations.Nullable;

/// Factories of [CollectorProvider]s: a collector with the elements it collects.
///
/// @since 0.1.8
public final class CollectorProviders {

    // The fewest elements a provider gives: two, so that there is a split with two non-empty parts.
    private static final int MINIMUM_ELEMENTS = 2;

    private CollectorProviders() { }

    /// A provider of the given collector and elements, copied, which the concurrency test uses too.
    ///
    /// @param collector the collector under test
    /// @param elements  the elements, in an encounter order: at least two; nulls are kept
    /// @param <T> the type of the elements
    /// @param <R> the type of the result
    /// @return the provider
    /// @throws NullPointerException if `collector` or `elements` is null
    /// @throws IllegalArgumentException if there are fewer than two elements
    public static <T extends @Nullable Object, R extends @Nullable Object> CollectorProvider<T, R> of(
            final Collector<T, ?, R> collector, final List<? extends T> elements) {
        List<T> copy = checkedCopy(elements, "elements");
        return of(collector, copy, copy);
    }

    /// A provider of the given collector, elements and elements of the concurrency test, each list copied.
    ///
    /// @param collector          the collector under test
    /// @param elements           the elements, in an encounter order: at least two; nulls are kept
    /// @param concurrentElements the elements of the concurrency test: at least two, best many and distinct; nulls
    ///                           are kept
    /// @param <T> the type of the elements
    /// @param <R> the type of the result
    /// @return the provider
    /// @throws NullPointerException if `collector`, `elements` or `concurrentElements` is null
    /// @throws IllegalArgumentException if either list has fewer than two elements
    public static <T extends @Nullable Object, R extends @Nullable Object> CollectorProvider<T, R> of(
            final Collector<T, ?, R> collector, final List<? extends T> elements,
            final List<? extends T> concurrentElements) {
        Objects.requireNonNull(collector, "collector");
        List<T> copy = checkedCopy(elements, "elements");
        List<T> concurrentCopy = checkedCopy(concurrentElements, "concurrentElements");
        return new CollectorProvider<>() {
            @Override
            public Collector<T, ?, R> collector() {
                return collector;
            }

            @Override
            public List<T> elements() {
                return copy;
            }

            @Override
            public List<T> concurrentElements() {
                return concurrentCopy;
            }
        };
    }

    private static <T extends @Nullable Object> List<T> checkedCopy(final List<? extends T> elements,
                                                                    final String name) {
        Objects.requireNonNull(elements, name);
        if (elements.size() < MINIMUM_ELEMENTS) {
            throw new IllegalArgumentException(name + " has " + elements.size() + " elements: a collector provider "
                    + "needs at least " + MINIMUM_ELEMENTS);
        }
        return Collections.unmodifiableList(new ArrayList<>(elements));
    }
}
