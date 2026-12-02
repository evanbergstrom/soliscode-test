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

/// Contract for the [headMap(Object, boolean)][NavigableMap#headMap(Object, boolean)] method of [NavigableMap].
///
/// @param <M> the type of map
/// @param <K> the type of keys
/// @param <V> the type of values
/// @since 1.0
public interface HeadMapTwoArgContract<M extends NavigableMap<K, V>, K extends @Nullable Object,
        V extends @Nullable Object> extends OrderedMapContractSupport<M, K, V> {

    /// Tests that [headMap(Object, boolean)][NavigableMap#headMap(Object, boolean)] returns the entries before the
    /// key, with or without it, as a [TreeMap][java.util.TreeMap] with the same entries and comparator does.
    @Test
    @DisplayName("headMap(K, boolean) returns the entries before the key")
    default void headMapTwoArgWhenCalledReturnsEntriesBeforeKey() {
        Map<K, V> entries = sourceEntries();
        M map = provider().createInstance(entries);
        if (supportsMethod(NavigableMapMethods.HEAD_MAP_TWO_ARG)) {
            NavigableMap<K, V> expected = sortedReference(map, entries);
            for (final K key : probeKeys(entries)) {
                for (final boolean inclusive : new boolean[] {false, true}) {
                    assertEquals(expected.headMap(key, inclusive), map.headMap(key, inclusive),
                            () -> "headMap(" + key + ", " + inclusive + ")");
                }
            }
        } else {
            K key = entries.keySet().iterator().next();
            assertThrows(UnsupportedOperationException.class, () -> map.headMap(key, true));
        }
    }
}
