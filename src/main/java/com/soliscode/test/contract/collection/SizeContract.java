/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.collection;

import java.util.Collection;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.CollectionContractSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;

/// **Contract for the `size` method of a `Collection`**
///
/// This contract provides tests to ensure that the `size()` method of a `Collection`
/// implementation correctly reports the number of elements it contains.
/// It covers both empty collections and collections with multiple elements.
///
/// ## Purpose
/// The purpose of this contract is to ensure that a collection's `size` implementation correctly:
/// - Returns 0 if the collection contains no elements.
/// - Returns the correct count of elements if the collection is not empty.
///
/// ## Usage Examples
/// To use this contract, implement it in your test class along with the necessary
/// objectProvider methods:
///
/// ```java
/// public class MyCollectionSizeTest implements SizeContract<String, MyCollection<String>> {
///     @Override
///     public CollectionProvider<String, MyCollection<String>> objectProvider() {
///         return MyCollection::new;
///     }
///
///     @Override
///     public ObjectProvider<String> elementProvider() {
///         return new StringProvider();
///     }
/// }
/// ```
///
/// ## Thread Safety
/// This contract interface does not provide any thread-safety guarantees. The thread safety of the
/// tests depends on the [Collection] and [com.soliscode.test.provider.CollectionProvider] implementations being tested.
///
/// @param <E> The element type being tested.
/// @param <C> The collection type being tested.
/// @author evanbergstrom
/// @see Collection#size()
/// @since 1.0.0
public interface SizeContract<C extends Collection<E>, E extends @Nullable Object>
        extends CollectionContractSupport<C, E> {

    /// Tests that the [size()][Collection#size] method works for an empty collection.
    ///
    /// This test verifies that calling `size()` on an empty collection returns 0.
    ///
    /// @see Collection#size()
    /// @throws org.opentest4j.AssertionFailedError if any assertions failed
    /// @since 1.0.0
    @DisplayName("size() returns 0 for an empty collection")
    @Test
    default void sizeWhenEmptyReturnsZero() {
        Collection<E> collection = provider().emptyInstance();
        assertEquals(0, collection.size());
    }

    /// Tests that the [size()][Collection#size] method works for a collection with elements.
    ///
    /// This test verifies that calling `size()` on collections of various sizes returns the correct count.
    ///
    /// @see Collection#size()
    /// @throws org.opentest4j.AssertionFailedError if any assertions failed
    /// @since 1.0.0
    @DisplayName("size() returns the correct number of elements for a collection with elements")
    @Test
    default void sizeWhenNotEmptyReturnsCorrectSize() {
        for (int i = 0; i < DEFAULT_SIZE; i++) {
            List<E> values = elementProvider().createUniqueInstances(i);
            Collection<E> collection = provider().createInstance(values);
            assertEquals(values.size(), collection.size());
        }
    }
}
