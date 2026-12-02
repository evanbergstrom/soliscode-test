/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.sequencedmap;

import java.util.Collection;
import java.util.SequencedMap;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.MapContractSupport;
import com.soliscode.test.methods.SequencedMapMethods;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the `sequencedValues()` method of [SequencedMap].
///
/// ### Purpose
/// Verifies that the `sequencedValues()` method correctly returns a sequenced collection
/// view of the map's values, or handles unsupported operations appropriately.
///
/// ### Usage Examples
///
/// #### Implementation
/// ```java
/// class MySequencedMapTest implements SequencedValuesContract<MySequencedMap<String, String>, String, String> {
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
/// @see SequencedMap#sequencedValues()
/// @author evanbergstrom
/// @since 1.0.0
public interface SequencedValuesContract<M extends SequencedMap<K, V>, K extends @Nullable Object,
        V extends @Nullable Object> extends MapContractSupport<M, K, V> {

    /// Verifies that `sequencedValues()` returns a sequenced collection of values or
    /// throws [UnsupportedOperationException] if not supported.
    ///
    /// @throws UnsupportedOperationException if the method is not supported and the contract
    ///         specifies it should not be.
    /// @since 1.0.0
    @Test
    @DisplayName("sequencedValues: when called, returns sequenced collection or throws UnsupportedOperationException")
    default void sequencedValuesWhenCalledReturnsSequencedCollection() {
        SequencedMap<K, V> map = provider().emptyInstance();
        if (supportsMethod(SequencedMapMethods.SEQUENCED_VALUES)) {
            Collection<V> values = map.sequencedValues();
            assertNotNull(values);
            assertTrue(values.isEmpty());
        } else {
            assertThrows(UnsupportedOperationException.class, map::sequencedValues);
        }
    }
}
