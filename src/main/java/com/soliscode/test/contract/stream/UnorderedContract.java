/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.Spliterator;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static org.junit.jupiter.api.Assertions.assertFalse;

/// Contract for the [unordered()][java.util.stream.BaseStream#unordered()] method of a [java.util.stream.Stream]: it
/// returns "an equivalent stream that is unordered": one with the same elements, in any order, and, which the contract
/// reads more strictly than the Javadoc says, whose spliterator does not report `Spliterator.ORDERED`, the one way a
/// stream shows whether it has an encounter order.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.BaseStream#unordered()
public interface UnorderedContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `unordered()` keeps the elements, in any order.
    @Test
    @DisplayName("unordered() keeps the elements")
    default void unorderedKeepsTheElements() {
        assertSameElements(elements(), stream().unordered().toList(), false, "unordered()");
    }

    /// Tests that the spliterator of `unordered()` does not report `ORDERED`.
    @Test
    @DisplayName("unordered() has no encounter order")
    default void unorderedHasNoEncounterOrder() {
        assertFalse(stream().unordered().spliterator().hasCharacteristics(Spliterator.ORDERED),
                "unordered().spliterator() reports ORDERED");
    }
}
