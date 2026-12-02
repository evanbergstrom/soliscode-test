/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.list;

import java.util.List;
import java.util.function.UnaryOperator;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.CollectionContractSupport;
import com.soliscode.test.methods.ListMethods;

import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/// Contract for the [replaceAll(UnaryOperator)][List#replaceAll(UnaryOperator)] method of the [List] interface.
///
/// @param <L> The type of the list
/// @param <E> The element type for the list
/// @author evanbergstrom
/// @since 1.0
/// @see List#replaceAll(UnaryOperator)
/// @see ListContract
public interface ReplaceAllContract<L extends List<E>, E extends @Nullable Object>
        extends CollectionContractSupport<L, E> {

    /// Tests that [replaceAll(UnaryOperator)][List#replaceAll(UnaryOperator)] replaces every element, the first and
    /// last included, with the operator's result.
    @Test
    @DisplayName("replaceAll(UnaryOperator) replaces every element")
    default void replaceAllWhenCalledReplacesEveryElement() {
        List<E> values = elementProvider().createUniqueInstances(DEFAULT_SIZE * 2);
        List<E> initial = values.subList(0, DEFAULT_SIZE);
        List<E> replacements = values.subList(DEFAULT_SIZE, DEFAULT_SIZE * 2);
        UnaryOperator<E> operator = (e) -> replacements.get(initial.indexOf(e));
        L list = provider().createInstance(initial);
        if (supportsMethod(ListMethods.REPLACE_ALL)) {
            list.replaceAll(operator);
            assertIterableEquals(replacements, list);
        } else {
            assertThrows(UnsupportedOperationException.class, () -> list.replaceAll(operator));
        }
    }

    /// Tests that [replaceAll(UnaryOperator)][List#replaceAll(UnaryOperator)] throws [NullPointerException] for a
    /// null operator.
    @Test
    @DisplayName("replaceAll(UnaryOperator) throws NullPointerException for a null operator")
    default void replaceAllWithNullOperatorThrowsNullPointerException() {
        if (supportsMethod(ListMethods.REPLACE_ALL)) {
            L list = provider().createInstanceWithUniqueElements();
            assertThrows(NullPointerException.class, () -> list.replaceAll(null));
        }
    }
}
