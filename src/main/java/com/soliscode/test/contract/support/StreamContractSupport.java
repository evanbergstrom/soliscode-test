/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.support;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.opentest4j.AssertionFailedError;

/// The base interface of the stream contracts: it gives them new streams under test and their elements, checked, and
/// what the class claims beyond `Stream`'s Javadoc.
///
/// @param <T> the type of the elements
/// @since 0.1.8
public interface StreamContractSupport<T extends @Nullable Object> extends StreamProviderSupport<T> {

    /// The fewest distinct elements a provider may give: three, so that `takeWhile` differs from `filter`, and a
    /// skipped or reordered element shows.
    int MINIMUM_DISTINCT = 3;

    /// Whether the streams under test detect reuse: `Stream`'s Javadoc says a stream "may throw
    /// `IllegalStateException` if it detects that the stream is being reused". Where this is `true`, the contract
    /// checks that a second operation on a stream that has had one throws it. The JDK's streams detect reuse.
    ///
    /// @return `false` unless overridden
    default boolean streamDetectsReuse() {
        return false;
    }

    /// Whether closing a stream a second time runs none of its close handlers again, which `BaseStream`'s Javadoc
    /// does not say. Where this is `true`, the contract checks it. The JDK's streams run each handler once.
    ///
    /// @return `false` unless overridden
    default boolean closeRunsHandlersOnce() {
        return false;
    }

    /// Returns a new stream under test, checked: a provider that gives none fails the test with a message that says
    /// the provider, not the stream, is at fault.
    ///
    /// @return the stream
    default Stream<T> stream() {
        @Nullable Stream<T> stream = streamProvider().stream();
        if (stream == null) {
            throw new AssertionFailedError("the stream provider is at fault: it gave no stream");
        }
        return stream;
    }

    /// Returns the provider's elements, checked: at least [#MINIMUM_DISTINCT] that differ.
    ///
    /// @return the elements, a copy
    default List<T> elements() {
        @Nullable List<T> elements = streamProvider().elements();
        if (elements == null) {
            throw new AssertionFailedError("the stream provider is at fault: it gave no elements");
        }
        List<T> distinct = new ArrayList<>();
        for (final T e : elements) {
            if (distinct.stream().noneMatch(d -> Objects.equals(d, e))) {
                distinct.add(e);
            }
        }
        if (distinct.size() < MINIMUM_DISTINCT) {
            throw new AssertionFailedError("the stream provider is at fault: its elements have " + distinct.size()
                    + " distinct, and a stream contract needs at least " + MINIMUM_DISTINCT);
        }
        return new ArrayList<>(elements);
    }

    /// Whether the streams under test are ordered, as the provider says.
    ///
    /// @return whether their encounter order is that of [#elements()]
    default boolean ordered() {
        return streamProvider().ordered();
    }
}
