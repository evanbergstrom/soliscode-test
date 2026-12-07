/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static com.soliscode.test.contract.stream.StreamChecks.rank;

/// Contract for the [mapMultiToLong(BiConsumer)][java.util.stream.Stream#mapMultiToLong(java.util.function.BiConsumer)]
/// method of a [java.util.stream.Stream]: it replaces each element with what the mapper passes on, in encounter order
/// where the stream is ordered, read through the `LongStream`'s `toArray()`. The primitive streams are not tested, so
/// neither is its laziness.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#mapMultiToLong(java.util.function.BiConsumer)
public interface MapMultiToLongContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that a mapper that passes each element's rank on twice gives each rank twice.
    @Test
    @DisplayName("mapMultiToLong() replaces each element with what the mapper passes on")
    default void mapMultiToLongReplacesEachElement() {
        List<T> elements = elements();
        List<Long> twice = new ArrayList<>();
        for (final T e : elements) {
            twice.add((long) rank(elements, e));
            twice.add((long) rank(elements, e));
        }
        assertSameElements(twice, Arrays.stream(stream().mapMultiToLong((e, sink) -> {
            sink.accept(rank(elements, e));
            sink.accept(rank(elements, e));
        }).toArray()).boxed().toList(), ordered(), "mapMultiToLong(rank twice)");
    }
}
