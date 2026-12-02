/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.sequencedmap;

import java.util.SequencedMap;
import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.MapContractSupport;
import com.soliscode.test.methods.SequencedMapMethods;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the `sequencedKeySet()` method of [SequencedMap].
///
/// ### Purpose
/// Verifies that the `sequencedKeySet()` method correctly returns a sequenced set view
/// of the map's keys, or handles unsupported operations appropriately.
///
/// ### Usage Examples
///
/// #### Implementation
/// ```java
/// class MySequencedMapTest implements SequencedKeySetContract<MySequencedMap<String, String>, String, String> {
///     @Override
///     public MapProvider<MySequencedMap<String, String>, String, String> objectProvider() {
///         return new MySequencedMapProvider();
///     }
/// }
/// ```
///
/// ### Thread Safety
/// The tests in this contract are not guaranteed to be thread-safe. If the map implementation
/// is intended for concurrent use, additional thread-safety tests should be performed.
///
/// @param <M> The map type being tested.
/// @param <K> The key type being tested.
/// @param <V> The value type being tested.
/// @see SequencedMap#sequencedKeySet()
/// @author evanbergstrom
/// @since 1.0.0
public interface SequencedKeySetContract<M extends SequencedMap<K, V>, K extends @Nullable Object,
        V extends @Nullable Object> extends MapContractSupport<M, K, V> {

    /// Verifies that `sequencedKeySet()` returns a sequenced set of keys or
    /// throws [UnsupportedOperationException] if not supported.
    ///
    /// @throws UnsupportedOperationException if the method is not supported and the contract
    ///         specifies it should not be.
    /// @since 1.0.0
    @Test
    @DisplayName("sequencedKeySet: when called, returns sequenced set or throws UnsupportedOperationException")
    default void sequencedKeySetWhenCalledReturnsSequencedSet() {
        SequencedMap<K, V> map = provider().emptyInstance();
        if (supportsMethod(SequencedMapMethods.SEQUENCED_KEY_SET)) {
            Set<K> keySet = map.sequencedKeySet();
            assertNotNull(keySet);
            assertTrue(keySet.isEmpty());
        } else {
            assertThrows(UnsupportedOperationException.class, map::sequencedKeySet);
        }
    }
}
