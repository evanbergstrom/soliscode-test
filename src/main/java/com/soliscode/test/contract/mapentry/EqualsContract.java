/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.mapentry;

import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.MapEntryContractSupport;
import com.soliscode.test.methods.MapEntryMethods;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the [equals(Object)][Map.Entry#equals(Object)] method of a [Map.Entry]: an entry is equal to any
/// entry, of whatever class, with an equal key and an equal value, and to nothing else.
///
/// Each test calls the `equals` of the entry under test itself, not `assertEquals`, which calls its expected
/// argument's. Reflexivity is [Object#equals(Object)]'s, which [com.soliscode.test.contract.object.ObjectContract]
/// tests, and is not tested here. A `null` key or value, which the formula compares with `==`, is tested where the
/// entry permits one (`permitNullKeys()`, `permitNullValues()`, #13).
///
/// @param <T> the type of the entry under test
/// @param <K> the key type
/// @param <V> the value type
/// @since 0.1.3
/// @see Map.Entry#equals(Object)
public interface EqualsContract<T extends Map.Entry<K, V>, K extends @Nullable Object,
        V extends @Nullable Object> extends MapEntryContractSupport<T, K, V> {

    /// Tests that the entry is equal to an entry of another class with the same mapping, and that one to it.
    @Test
    @DisplayName("equals() returns true for an entry of another class with the same key and value")
    default void equalsWhenOtherClassHasSameMappingReturnsTrue() {
        K key = uniqueKeys(1).getFirst();
        V value = uniqueValues(1).getFirst();
        T entry = sourceOf(key, value).entry();
        Map.Entry<K, V> reference = referenceEntry(key, value);
        assertTrue(entry.equals(reference), "the entry equals the reference entry");
        assertTrue(reference.equals(entry), "the reference entry equals the entry");
    }

    /// Tests that the entry is equal to another entry from the same provider with the same mapping.
    @Test
    @DisplayName("equals() returns true for another entry with the same key and value")
    default void equalsWhenSameMappingReturnsTrue() {
        K key = uniqueKeys(1).getFirst();
        V value = uniqueValues(1).getFirst();
        T entry = sourceOf(key, value).entry();
        T other = sourceOf(key, value).entry();
        assertTrue(entry.equals(other));
    }

    /// Tests that the entry is not equal to an entry with another key and the same value.
    @Test
    @DisplayName("equals() returns false for an entry with another key")
    default void equalsWhenKeyDiffersReturnsFalse() {
        List<K> keys = uniqueKeys(2);
        V value = uniqueValues(1).getFirst();
        T entry = sourceOf(keys.get(0), value).entry();
        assertFalse(entry.equals(referenceEntry(keys.get(1), value)));
    }

    /// Tests that the entry is not equal to an entry with the same key and another value.
    @Test
    @DisplayName("equals() returns false for an entry with another value")
    default void equalsWhenValueDiffersReturnsFalse() {
        K key = uniqueKeys(1).getFirst();
        List<V> values = uniqueValues(2);
        T entry = sourceOf(key, values.get(0)).entry();
        assertFalse(entry.equals(referenceEntry(key, values.get(1))));
    }

    /// Tests that `equals(null)` returns `false`, and does not throw.
    @Test
    @DisplayName("equals() returns false for null")
    default void equalsNullReturnsFalse() {
        T entry = sourceOf(uniqueKeys(1).getFirst(), uniqueValues(1).getFirst()).entry();
        assertFalse(entry.equals(null));
    }

    /// Tests that the entry is not equal to its own key, and does not throw: where the key is not itself a
    /// [Map.Entry], which might be one equal to the entry.
    @Test
    @DisplayName("equals() returns false for the entry's key")
    default void equalsItsKeyReturnsFalse() {
        K key = uniqueKeys(1).getFirst();
        if (key instanceof Map.Entry<?, ?>) {
            return;
        }
        T entry = sourceOf(key, uniqueValues(1).getFirst()).entry();
        assertFalse(entry.equals(key));
    }

    /// Tests that the entry is not equal to an object that is not an entry, a list of its key and value, and does not
    /// throw.
    @Test
    @DisplayName("equals() returns false for an object that is not an entry")
    default void equalsWhenNotAnEntryReturnsFalse() {
        K key = uniqueKeys(1).getFirst();
        V value = uniqueValues(1).getFirst();
        T entry = sourceOf(key, value).entry();
        assertFalse(entry.equals(List.of(key, value)));
    }

    /// Tests that an entry with a `null` key equals an entry of another class with the same mapping, both ways, and
    /// does not equal one with a key; and that an entry with a key does not equal one with a `null` key. Run where the
    /// entry permits a `null` key.
    @Test
    @DisplayName("equals() compares a null key as the formula says")
    // NullAway: passes a null key on purpose, where permitNullKeys() says the entry permits one.
    @SuppressWarnings("NullAway")
    default void equalsWhenKeyIsNullComparesKeys() {
        if (!permitNullKeys()) {
            return;
        }
        K key = uniqueKeys(1).getFirst();
        V value = uniqueValues(1).getFirst();
        T entry = sourceOf(null, value).entry();
        Map.Entry<K, V> reference = referenceEntry(null, value);
        assertTrue(entry.equals(reference), "the entry equals the reference entry with a null key");
        assertTrue(reference.equals(entry), "the reference entry with a null key equals the entry");
        assertFalse(entry.equals(referenceEntry(key, value)), "the entry equals an entry with a key");
        T keyed = sourceOf(key, value).entry();
        assertFalse(keyed.equals(reference), "an entry with a key equals one with a null key");
    }

    /// Tests that an entry with a `null` value equals an entry of another class with the same mapping, both ways, and
    /// does not equal one with a value; and that an entry with a value does not equal one with a `null` value. Run
    /// where the entry permits a `null` value.
    @Test
    @DisplayName("equals() compares a null value as the formula says")
    // NullAway: passes a null value on purpose, where permitNullValues() says the entry permits one.
    @SuppressWarnings("NullAway")
    default void equalsWhenValueIsNullComparesValues() {
        if (!permitNullValues()) {
            return;
        }
        K key = uniqueKeys(1).getFirst();
        V value = uniqueValues(1).getFirst();
        T entry = sourceOf(key, null).entry();
        Map.Entry<K, V> reference = referenceEntry(key, null);
        assertTrue(entry.equals(reference), "the entry equals the reference entry with a null value");
        assertTrue(reference.equals(entry), "the reference entry with a null value equals the entry");
        assertFalse(entry.equals(referenceEntry(key, value)), "the entry equals an entry with a value");
        T valued = sourceOf(key, value).entry();
        assertFalse(valued.equals(reference), "an entry with a value equals one with a null value");
    }

    /// Tests that after `setValue`, the entry is equal to an entry with the new value, and not to one with the old.
    @Test
    @DisplayName("equals() compares the new value after setValue()")
    default void equalsAfterSetValueComparesNewValue() {
        if (!supportsMethod(MapEntryMethods.MAP_ENTRY_SET_VALUE)) {
            return;
        }
        K key = uniqueKeys(1).getFirst();
        List<V> values = uniqueValues(2);
        T entry = sourceOf(key, values.get(0)).entry();
        entry.setValue(values.get(1));
        assertTrue(entry.equals(referenceEntry(key, values.get(1))), "equal to an entry with the new value");
        assertFalse(entry.equals(referenceEntry(key, values.get(0))), "equal to an entry with the old value");
    }
}
