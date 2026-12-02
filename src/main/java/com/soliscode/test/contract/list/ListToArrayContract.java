/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.list;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.assertions.collection.CollectionAssertions;
import com.soliscode.test.contract.collection.ToArrayContract;
import com.soliscode.test.contract.support.CollectionContractSupport;

import static org.junit.jupiter.api.Assertions.assertTrue;

/// **Contract for the `toArray` method of a `List`**
///
/// This interface defines tests for the [toArray()][List#toArray] method specifically for lists.
/// It extends [ToArrayContract] and adds or overrides tests to ensure list-specific
/// requirements (such as order) are met.
///
/// ## Purpose
/// The purpose of this contract is to ensure that a list's `toArray` implementation correctly:
/// - Returns an array containing all elements in the correct order.
/// - Returns a safe array that does not modify the underlying list when changed.
///
/// ## Usage Examples
/// To use this contract, implement it in your test class along with the required support interfaces:
///
/// ```java
/// class MyListToArrayTest implements ListToArrayContract<String, MyList<String>> {
///     @Override
///     public CollectionProvider<String, MyList<String>> objectProvider() {
///         return MyList::new;
///     }
/// }
/// ```
///
/// ## Thread Safety
/// This contract interface does not provide any thread-safety guarantees. The thread safety of the
/// tests depends on the [List] and [com.soliscode.test.provider.CollectionProvider] implementations being tested.
///
/// @param <E> The element type being tested.
/// @param <L> The list type being tested.
/// @author evanbergstrom
/// @see List#toArray
/// @since 1.0.0
public interface ListToArrayContract<L extends List<E>, E extends @Nullable Object>
        extends ToArrayContract<L, E>, CollectionContractSupport<L, E> {


    /// Tests that the [toArray()][List#toArray] method works for a collection with elements.
    ///
    /// This test verifies that the returned array contains all elements in the same order as the list.
    ///
    /// @see List#toArray
    /// @throws org.opentest4j.AssertionFailedError if any assertions failed
    /// @since 1.0.0
    @Override
    @Test
    @DisplayName("toArray() returns an array containing all elements in order")
    default void toArrayWhenNotEmptyReturnsArrayWithElements() {
        Collection<E> values = elementProvider().createUniqueInstances(DEFAULT_SIZE);
        Collection<E> collection = provider().createInstance(values);
        Object[] array = collection.toArray();
        CollectionAssertions.assertEquals(values, array);
    }

    /// Tests that the [toArray()][List#toArray] method returns a safe array that can be modified
    /// without changing the elements of the container.
    ///
    /// @see List#toArray
    /// @throws org.opentest4j.AssertionFailedError if any assertions failed
    /// @since 1.0.0
    @Override
    @Test
    @DisplayName("toArray() returns a safe array")
    default void toArrayWhenCalledReturnsSafeArray() {
        Collection<E> values = elementProvider().createUniqueInstances(DEFAULT_SIZE);
        Collection<E> collection = provider().createInstance(values);

        E newValue = elementProvider().createInstance();
        Arrays.fill(collection.toArray(), newValue);

        for (final E e : values) {
            assertTrue(collection.contains(e));
        }
    }
}
