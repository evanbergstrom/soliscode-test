/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.sortedmap;

import java.util.Map;
import java.util.NavigableMap;
import java.util.NoSuchElementException;
import java.util.SortedMap;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.OrderedMapContractSupport;
import com.soliscode.test.methods.SortedMapMethods;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/// Contract for the [lastKey()][SortedMap#lastKey()] method of [SortedMap].
///
/// @param <M> the type of map
/// @param <K> the type of keys
/// @param <V> the type of values
/// @since 1.0
public interface LastKeyContract<M extends SortedMap<K, V>, K extends @Nullable Object,
        V extends @Nullable Object> extends OrderedMapContractSupport<M, K, V> {

    /// Tests that [lastKey()][SortedMap#lastKey()] throws [NoSuchElementException] for an empty map.
    @Test
    @DisplayName("lastKey() throws NoSuchElementException for an empty map")
    default void lastKeyWhenEmptyThrowsException() {
        M map = provider().emptyInstance();
        if (supportsMethod(SortedMapMethods.LAST_KEY)) {
            assertThrows(NoSuchElementException.class, map::lastKey);
        } else {
            assertThrows(UnsupportedOperationException.class, map::lastKey);
        }
    }

    /// Tests that [lastKey()][SortedMap#lastKey()] returns the key a [TreeMap][java.util.TreeMap] with the same entries
    /// and comparator returns.
    @Test
    @DisplayName("lastKey() returns the last key in the map's order")
    default void lastKeyWhenNotEmptyReturnsKey() {
        Map<K, V> entries = sourceEntries();
        M map = provider().createInstance(entries);
        if (supportsMethod(SortedMapMethods.LAST_KEY)) {
            NavigableMap<K, V> expected = sortedReference(map, entries);
            assertEquals(expected.lastKey(), map.lastKey());
        } else {
            assertThrows(UnsupportedOperationException.class, map::lastKey);
        }
    }
}
