/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.sequencedcollection;

import java.util.SequencedCollection;

import org.jspecify.annotations.Nullable;

import com.soliscode.test.contract.collection.CollectionContract;
import com.soliscode.test.methods.SequencedCollectionMethods;


/// Contract for testing the [SequencedCollection] interface.
///
/// ### Purpose
/// This is a comprehensive contract that combines all individual [SequencedCollection] contracts.
/// It verifies the behavior of navigation methods, view methods, and modification methods
/// as specified in the `SequencedCollection` interface.
///
/// ### Usage Example
/// To use this contract, create a test class that implements it and provides the necessary providers:
/// ```java
/// class MySequencedCollectionTest implements SequencedCollectionContract<String, MySequencedCollection<String>>,
///                                            WithStringElement {
///     @Override
///     public SequencedCollectionProvider<String, MySequencedCollection<String>> objectProvider() {
///         return MySequencedCollection::new;
///     }
/// }
/// ```
///
/// ### Thread Safety
/// The tests in this contract are not thread-safe and should be run in a single-threaded environment
/// unless the underlying collection implementation specifically guarantees thread safety.
///
/// @param <E> The element type.
/// @param <C> The collection type being tested.
/// @author evanbergstrom
/// @see SequencedCollection
/// @since 1.0.0
public interface SequencedCollectionContract<C extends SequencedCollection<E>, E extends @Nullable Object>
        extends CollectionContract<C, E>,
        AddFirstContract<C, E>,
        AddLastContract<C, E>,
        GetFirstContract<C, E>,
        GetLastContract<C, E>,
        RemoveFirstContract<C, E>,
        RemoveLastContract<C, E>,
        ReversedContract<C, E> {

    /// Configures the contract to expect that modification methods are not supported.
    ///
    /// This is a convenience method that calls `doesNotSupportMethod` for all modification
    /// methods in `Collection` and `SequencedCollection`.
    ///
    /// @since 1.0.0
    @Override
    default void doesNotSupportModification() {
        CollectionContract.super.doesNotSupportModification();
        doesNotSupportMethod(SequencedCollectionMethods.ADD_FIRST);
        doesNotSupportMethod(SequencedCollectionMethods.ADD_LAST);
        doesNotSupportMethod(SequencedCollectionMethods.REMOVE_FIRST);
        doesNotSupportMethod(SequencedCollectionMethods.REMOVE_LAST);
    }
}
