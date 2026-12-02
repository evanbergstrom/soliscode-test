/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.navigablemap;

import java.util.Map;
import java.util.NavigableMap;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.OrderedMapContractSupport;
import com.soliscode.test.methods.NavigableMapMethods;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/// Contract for the [lowerKey(Object)][NavigableMap#lowerKey(Object)] method of [NavigableMap].
///
/// @param <M> the type of map
/// @param <K> the type of keys
/// @param <V> the type of values
/// @since 1.0
public interface LowerKeyContract<M extends NavigableMap<K, V>, K extends @Nullable Object,
        V extends @Nullable Object> extends OrderedMapContractSupport<M, K, V> {

    /// Tests that [lowerKey(Object)][NavigableMap#lowerKey(Object)] returns the greatest key strictly less than the
    /// given key, or `null`, for keys in the map and keys not in it, as a [TreeMap][java.util.TreeMap] with the same
    /// entries and comparator does.
    @Test
    @DisplayName("lowerKey(K) returns the greatest key strictly less than the given key")
    default void lowerKeyWhenCalledReturnsExpectedResult() {
        Map<K, V> entries = sourceEntries();
        M map = provider().createInstance(entries);
        if (supportsMethod(NavigableMapMethods.LOWER_KEY)) {
            NavigableMap<K, V> expected = sortedReference(map, entries);
            for (final K key : probeKeys(entries)) {
                assertEquals(expected.lowerKey(key), map.lowerKey(key), () -> "lowerKey(" + key + ")");
            }
        } else {
            K key = entries.keySet().iterator().next();
            assertThrows(UnsupportedOperationException.class, () -> map.lowerKey(key));
        }
    }
}
