/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.map;

import java.util.Map;
import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.MapContractSupport;
import com.soliscode.test.methods.MapMethods;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// **Contract for the `keySet` method of a `Map`**
///
/// This interface defines tests for the [keySet()][Map#keySet] method.
/// It is designed to be used as a mix-in interface by test classes that verify [Map]
/// implementations.
///
/// ## Purpose
/// The purpose of this contract is to ensure that a map's `keySet` implementation
/// correctly returns a [java.util.Set] view of the keys contained in this map.
///
/// ## Usage Examples
/// To use this contract, implement it in your test class along with the required support interfaces:
///
/// ```java
/// class MyMapKeySetTest implements KeySetContract<String, String, MyMap<String, String>> {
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
/// @see Map#keySet
/// @since 1.0.0
public interface KeySetContract<M extends Map<K, V>, K extends @Nullable Object,
        V extends @Nullable Object> extends MapContractSupport<M, K, V> {

    /// Tests that the [keySet][Map#keySet] method returns a set containing all keys in the map.
    ///
    /// @see Map#keySet
    /// @throws UnsupportedOperationException if the method is not supported
    /// @throws org.opentest4j.AssertionFailedError if any assertions failed
    /// @since 1.0.0
    @Test
    @DisplayName("keySet() returns a set containing all keys in the map")
    default void keySetWhenCalledReturnsAllKeys() {
        Map<K, V> map = provider().createInstance(defaultSize());
        if (supportsMethod(MapMethods.KEY_SET)) {
            Set<K> keySet = map.keySet();
            assertEquals(map.size(), keySet.size());
            map.forEach((k, v) -> assertTrue(keySet.contains(k)));
        } else {
            assertThrows(UnsupportedOperationException.class, map::keySet);
        }
    }

    /// Tests that [keySet()][Map#keySet()] returns an empty view, not `null`, for an empty map.
    @Test
    @DisplayName("keySet() returns an empty view for an empty map")
    default void keySetWhenEmptyReturnsEmptyView() {
        if (supportsMethod(MapMethods.KEY_SET)) {
            Map<K, V> map = provider().emptyInstance();
            assertNotNull(map.keySet());
            assertTrue(map.keySet().isEmpty());
        }
    }
}
