/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.mapentry;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.MapEntryContractSupport;
import com.soliscode.test.methods.MapEntryMethods;
import com.soliscode.test.provider.MapEntrySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the optional [setValue(V)][Map.Entry#setValue(Object)] method of a [Map.Entry]: it replaces the
/// entry's value, returns the old one, and writes through to the map behind the entry; or throws
/// [UnsupportedOperationException] where it is not supported ([MapEntryMethods#MAP_ENTRY_SET_VALUE]).
///
/// The new values come from `uniqueValues`, so each differs from the value it replaces.
///
/// It reads write-through strictly: `setValue`'s own Javadoc says "(Writes through to the map.)", where the class
/// Javadoc of [Map.Entry] adds "if supported by the backing map"; so where a source has a backing map
/// ([MapEntrySource#backingValue()] present), a supported `setValue` must write through to it. A test class whose
/// entries need not supplies a source without one.
///
/// It reads the Javadoc more loosely in three places. Its [ClassCastException], [NullPointerException] and
/// [IllegalArgumentException] come from the backing map's refusal of the value, which a contract that knows only the
/// entry cannot provoke, and no contract tests them yet; `setValue(null)` is tested where the entry permits a `null`
/// value (`permitNullValues()`, #13), and its refusal is not. An unsupported `setValue` is
/// checked only for the exception, as [com.soliscode.test.contract.iterator.RemoveContract] does for `Iterator`. And
/// it does not call `setValue` after the mapping is removed from the backing map, where it "may" throw
/// [IllegalStateException].
///
/// @param <T> the type of the entry under test
/// @param <K> the key type
/// @param <V> the value type
/// @since 0.1.3
/// @see Map.Entry#setValue(Object)
public interface SetValueContract<T extends Map.Entry<K, V>, K extends @Nullable Object,
        V extends @Nullable Object> extends MapEntryContractSupport<T, K, V> {

    /// Tests that `setValue` returns the value the entry held before.
    @Test
    @DisplayName("setValue() returns the old value")
    default void setValueReturnsOldValue() {
        if (!supportsMethod(MapEntryMethods.MAP_ENTRY_SET_VALUE)) {
            return;
        }
        List<V> values = uniqueValues(2);
        T entry = sourceOf(uniqueKeys(1).getFirst(), values.get(0)).entry();
        assertEquals(values.get(0), entry.setValue(values.get(1)));
    }

    /// Tests that `getValue()` returns the new value after `setValue`.
    @Test
    @DisplayName("setValue() replaces the value getValue() returns")
    default void setValueReplacesValue() {
        if (!supportsMethod(MapEntryMethods.MAP_ENTRY_SET_VALUE)) {
            return;
        }
        List<V> values = uniqueValues(2);
        T entry = sourceOf(uniqueKeys(1).getFirst(), values.get(0)).entry();
        entry.setValue(values.get(1));
        assertEquals(values.get(1), entry.getValue());
    }

    /// Tests that a second `setValue` returns the value the first one set.
    @Test
    @DisplayName("setValue() called twice returns the value of the first call")
    default void setValueTwiceReturnsValueOfFirstCall() {
        if (!supportsMethod(MapEntryMethods.MAP_ENTRY_SET_VALUE)) {
            return;
        }
        List<V> values = uniqueValues(3);
        T entry = sourceOf(uniqueKeys(1).getFirst(), values.get(0)).entry();
        entry.setValue(values.get(1));
        assertEquals(values.get(1), entry.setValue(values.get(2)));
        assertEquals(values.get(2), entry.getValue());
    }

    /// Tests that `setValue` writes through: where a map is behind the entry, it holds the new value for the key
    /// afterwards. The map is read before and after, so that a `setValue` that drops the mapping fails too.
    @Test
    @DisplayName("setValue() writes the new value through to the map behind the entry")
    default void setValueWritesThroughToMap() {
        if (!supportsMethod(MapEntryMethods.MAP_ENTRY_SET_VALUE)) {
            return;
        }
        List<V> values = uniqueValues(2);
        MapEntrySource<T, K, V> source = sourceOf(uniqueKeys(1).getFirst(), values.get(0));
        Optional<V> before = source.backingValue();
        if (before.isEmpty()) {
            return;
        }
        assertEquals(values.get(0), before.get(), "the map's value before setValue");
        source.entry().setValue(values.get(1));
        Optional<V> after = source.backingValue();
        assertTrue(after.isPresent(), "the map no longer holds the key after setValue");
        assertEquals(values.get(1), after.get(), "the map's value after setValue");
    }

    /// Tests that `setValue(null)` replaces the value with `null` and returns the old one, that the next `setValue`
    /// returns `null`, and that where a map is behind the entry, the `null` is written through: the map no longer
    /// holds a value for the key ([MapEntrySource#backingValue()] is empty). Run where `setValue` is supported and the
    /// entry permits a `null` value.
    @Test
    @DisplayName("setValue(null) replaces the value with null and writes it through")
    // NullAway: passes a null value to setValue on purpose, where permitNullValues() says the entry permits one.
    @SuppressWarnings("NullAway")
    default void setValueWithNullReplacesValue() {
        if (!supportsMethod(MapEntryMethods.MAP_ENTRY_SET_VALUE) || !permitNullValues()) {
            return;
        }
        List<V> values = uniqueValues(2);
        MapEntrySource<T, K, V> source = sourceOf(uniqueKeys(1).getFirst(), values.get(0));
        boolean backed = source.backingValue().isPresent();
        T entry = source.entry();
        assertEquals(values.get(0), entry.setValue(null), "setValue(null) returns the old value");
        assertNull(entry.getValue(), "getValue() after setValue(null)");
        if (backed) {
            assertTrue(source.backingValue().isEmpty(), "the map still holds a value after setValue(null)");
        }
        assertNull(entry.setValue(values.get(1)), "the setValue after setValue(null) returns null");
        assertEquals(values.get(1), entry.getValue(), "getValue() after the second setValue");
    }

    /// Tests that an unsupported `setValue` throws [UnsupportedOperationException].
    @Test
    @DisplayName("setValue() throws UnsupportedOperationException where it is not supported")
    default void setValueWhenNotSupportedThrowsUnsupportedOperationException() {
        if (supportsMethod(MapEntryMethods.MAP_ENTRY_SET_VALUE)) {
            return;
        }
        List<V> values = uniqueValues(2);
        T entry = sourceOf(uniqueKeys(1).getFirst(), values.get(0)).entry();
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue(values.get(1)));
    }
}
