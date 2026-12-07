/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertLazy;
import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;

/// Contract for the [mapMulti(BiConsumer)][java.util.stream.Stream#mapMulti(java.util.function.BiConsumer)] method of a
/// [java.util.stream.Stream]: it is lazy, and replaces each element with what the mapper passes on, in encounter order
/// where the stream is ordered.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#mapMulti(java.util.function.BiConsumer)
public interface MapMultiContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `mapMulti` calls its mapper only once a terminal operation runs.
    @Test
    @DisplayName("mapMulti() is lazy")
    default void mapMultiIsLazy() {
        assertLazy(stream(), (s, called) -> s.<T>mapMulti((e, sink) -> {
            called.run();
            sink.accept(e);
        }), "mapMulti");
    }

    /// Tests that a mapper that passes each element on twice gives each element twice.
    @Test
    @DisplayName("mapMulti() replaces each element with what the mapper passes on")
    default void mapMultiReplacesEachElement() {
        List<T> twice = new ArrayList<>();
        for (final T e : elements()) {
            twice.add(e);
            twice.add(e);
        }
        assertSameElements(twice, stream().<T>mapMulti((e, sink) -> {
            sink.accept(e);
            sink.accept(e);
        }).toList(), ordered(), "mapMulti(each twice)");
    }
}
