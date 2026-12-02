/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.map;

import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.MapContractSupport;
import com.soliscode.test.methods.MapMethods;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/// **Contract for the `merge` method of a `Map`**
///
/// This interface defines tests for the [merge(K, V, BiFunction)][Map#merge] method.
/// It is designed to be used as a mix-in interface by test classes that verify [Map]
/// implementations.
///
/// ## Purpose
/// The purpose of this contract is to ensure that a map's `merge` implementation
/// correctly merges the specified value with the current value associated with the key.
///
/// ## Usage Examples
/// To use this contract, implement it in your test class along with the required support interfaces:
///
/// ```java
/// class MyMapMergeTest implements MergeContract<String, String, MyMap<String, String>> {
///     @Override
///     public MapProvider<String, String, MyMap<String, String>> objectProvider() {
///         return MyMap::new;
///     }
/// }
/// ```
///
/// ## Thread Safety
/// This contract interface does not provide any thread-safety guarantees. The thread safety of the
/// tests depends on the [Map] and [com.soliscode.test.provider.MapProvider] implementations being tested.
///
/// @param <K> The key type being tested.
/// @param <V> The value type being tested.
/// @param <M> The map type being tested.
/// @author evanbergstrom
/// @see Map#merge
/// @since 1.0.0
public interface MergeContract<M extends Map<K, V>, K extends @Nullable Object,
        V extends @Nullable Object> extends MapContractSupport<M, K, V> {

    /// Tests that the [merge][Map#merge] method adds the value if the key is not present.
    ///
    /// @see Map#merge
    /// @throws UnsupportedOperationException if the method is not supported
    /// @throws org.opentest4j.AssertionFailedError if any assertions failed
    /// @since 1.0.0
    @Test
    @DisplayName("merge(K, V, BiFunction) adds the value if the key is not present")
    default void mergeWhenKeyNotPresentAddsValue() {
        Map<K, V> map = provider().emptyInstance();
        K key = keyProvider().createInstance();
        V value = valueProvider().createInstance();
        if (supportsMethod(MapMethods.MERGE)) {
            assertEquals(value, map.merge(key, value, (v1, v2) -> v2));
            assertEquals(value, map.get(key));
        } else {
            assertThrows(UnsupportedOperationException.class, () -> map.merge(key, value, (v1, v2) -> v2));
        }
    }

    /// Tests that the [merge][Map#merge] method merges the values if the key is present.
    ///
    /// @see Map#merge
    /// @throws UnsupportedOperationException if the method is not supported
    /// @throws org.opentest4j.AssertionFailedError if any assertions failed
    /// @since 1.0.0
    @Test
    @DisplayName("merge(K, V, BiFunction) merges the values if the key is present")
    default void mergeWhenKeyPresentMergesValues() {
        K key = keyProvider().createInstance();
        V oldValue = valueProvider().createInstance(1);
        V newValue = valueProvider().createInstance(2);
        Map<K, V> map = provider().createSingleton(key, oldValue);
        if (supportsMethod(MapMethods.MERGE)) {
            assertEquals(newValue, map.merge(key, newValue, (v1, v2) -> v2));
            assertEquals(newValue, map.get(key));
        } else {
            assertThrows(UnsupportedOperationException.class, () -> map.merge(key, newValue, (v1, v2) -> v2));
        }
    }
}
