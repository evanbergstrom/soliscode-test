/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the [toArray()][java.util.stream.Stream#toArray()] and
/// [toArray(IntFunction)][java.util.stream.Stream#toArray(java.util.function.IntFunction)] methods of a
/// [java.util.stream.Stream]: each gives the elements, in encounter order where the stream is ordered, and the second
/// returns an array its generator made. `ArrayStoreException` is not tested.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#toArray()
public interface ToArrayContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `toArray()` holds the elements.
    @Test
    @DisplayName("toArray() holds the elements")
    default void toArrayHoldsTheElements() {
        assertSameElements(elements(), Arrays.asList(stream().toArray()), ordered(), "toArray()");
    }

    /// Tests that `toArray(generator)` holds the elements, in an array the generator made.
    @Test
    @DisplayName("toArray(IntFunction) uses an array of its generator")
    // ReferenceEquality: the array returned must be one the generator made, the same object, not an equal one.
    @SuppressWarnings("ReferenceEquality")
    default void toArrayWithAGeneratorUsesItsArray() {
        List<Object[]> made = Collections.synchronizedList(new ArrayList<>());
        Object[] array = stream().toArray(n -> {
            Object[] a = new Object[n];
            made.add(a);
            return a;
        });
        assertSameElements(elements(), Arrays.asList(array), ordered(), "toArray(generator)");
        assertTrue(new ArrayList<>(made).stream().anyMatch(a -> a == array),
                "toArray(generator) returned an array its generator did not make");
    }
}
