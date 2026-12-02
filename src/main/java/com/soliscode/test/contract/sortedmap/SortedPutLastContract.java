/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.sortedmap;

import java.util.SequencedMap;
import java.util.SortedMap;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.sequencedmap.PutLastContract;

import static org.junit.jupiter.api.Assertions.assertThrows;

/// **Contract for the `putLast` method of a `SortedMap`**
///
/// This interface defines tests for the [putLast(K, V)][SequencedMap#putLast] method
/// for [SortedMap] implementations.
///
/// ## Purpose
/// The purpose of this contract is to ensure that a sorted map's `putLast` implementation
/// correctly throws [UnsupportedOperationException] because the order of elements in
/// a sorted map is determined by their keys (or a comparator) and cannot be explicitly
/// set by adding elements to the back.
///
/// ## Usage Examples
/// To use this contract, implement it in your test class along with the required support interfaces:
///
/// ```java
/// class MySortedMapPutLastTest implements SortedPutLastContract<MySortedMap<String, String>, String, String> {
///     @Override
///     public MapProvider<MySortedMap<String, String>, String, String> objectProvider() {
///         return MySortedMap::new;
///     }
/// }
/// ```
///
/// ## Thread Safety
/// This contract interface does not provide any thread-safety guarantees. The thread safety of the
/// tests depends on the [SortedMap] and [com.soliscode.test.provider.MapProvider] implementations being tested.
///
/// @param <M> The map type being tested.
/// @param <K> The key type being tested.
/// @param <V> The value type being tested.
/// @author evanbergstrom
/// @see SequencedMap#putLast
/// @since 1.0.0
public interface SortedPutLastContract<M extends SortedMap<K, V>, K extends @Nullable Object,
        V extends @Nullable Object> extends PutLastContract<M, K, V> {

    /// Tests that the [putLast][SequencedMap#putLast] method throws
    /// [UnsupportedOperationException] when adding a new entry.
    ///
    /// @see SequencedMap#putLast
    /// @throws UnsupportedOperationException always
    /// @since 1.0.0
    @Test
    @DisplayName("putLast(K, V) throws UnsupportedOperationException when adding a new entry")
    default void putLastWithNewEntryThrowsUnsupportedOperationException() {
        SequencedMap<K, V> map = provider().emptyInstance();
        K key = keyProvider().createInstance();
        V value = valueProvider().createInstance();

        assertThrows(UnsupportedOperationException.class, () -> map.putLast(key, value));
    }

    /// Tests that the [putLast][SequencedMap#putLast] method throws
    /// [UnsupportedOperationException] when updating an existing entry.
    ///
    /// @see SequencedMap#putLast
    /// @throws UnsupportedOperationException always
    /// @since 1.0.0
    @Test
    @DisplayName("putLast(K, V) throws UnsupportedOperationException when updating an existing entry")
    default void putLastWithExistingEntryThrowsUnsupportedOperationException() {
        K key1 = keyProvider().createInstance(1);
        V value1 = valueProvider().createInstance(1);

        SequencedMap<K, V> map = provider().emptyInstance();
        assertThrows(UnsupportedOperationException.class, () -> map.putLast(key1, value1));
    }
}
