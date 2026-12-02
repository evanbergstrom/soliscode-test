/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.mapentry;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.MapEntryContractSupport;
import com.soliscode.test.methods.MapEntryMethods;

import static org.junit.jupiter.api.Assertions.assertEquals;

/// Contract for the [hashCode()][Map.Entry#hashCode()] method of a [Map.Entry]: it is the key's hash code, exclusive
/// or the value's, as its Javadoc's formula says, so that equal entries of any class have equal hash codes.
///
/// The formula's null branches, `0` for a `null` key or value, are tested where the entry permits one
/// (`permitNullKeys()`, `permitNullValues()`, #13). A hash code that is the same when called twice,
/// [Object#hashCode()]'s, is not tested here.
///
/// @param <T> the type of the entry under test
/// @param <K> the key type
/// @param <V> the value type
/// @since 0.1.3
/// @see Map.Entry#hashCode()
public interface HashCodeContract<T extends Map.Entry<K, V>, K extends @Nullable Object,
        V extends @Nullable Object> extends MapEntryContractSupport<T, K, V> {

    /// Tests that `hashCode()` is `key.hashCode() ^ value.hashCode()`.
    @Test
    @DisplayName("hashCode() is the key's hash code exclusive or the value's")
    default void hashCodeFollowsFormula() {
        K key = uniqueKeys(1).getFirst();
        V value = uniqueValues(1).getFirst();
        T entry = sourceOf(key, value).entry();
        assertEquals(key.hashCode() ^ value.hashCode(), entry.hashCode());
    }

    /// Tests that with a `null` key, `hashCode()` is the value's hash code: the formula takes `0` for the key. Run
    /// where the entry permits a `null` key.
    @Test
    @DisplayName("hashCode() is the value's hash code where the key is null")
    // NullAway: passes a null key on purpose, where permitNullKeys() says the entry permits one.
    @SuppressWarnings("NullAway")
    default void hashCodeWhenKeyIsNullFollowsFormula() {
        if (!permitNullKeys()) {
            return;
        }
        V value = uniqueValues(1).getFirst();
        T entry = sourceOf(null, value).entry();
        assertEquals(Objects.hashCode(value), entry.hashCode());
    }

    /// Tests that with a `null` value, `hashCode()` is the key's hash code: the formula takes `0` for the value. Run
    /// where the entry permits a `null` value.
    @Test
    @DisplayName("hashCode() is the key's hash code where the value is null")
    // NullAway: passes a null value on purpose, where permitNullValues() says the entry permits one.
    @SuppressWarnings("NullAway")
    default void hashCodeWhenValueIsNullFollowsFormula() {
        if (!permitNullValues()) {
            return;
        }
        K key = uniqueKeys(1).getFirst();
        T entry = sourceOf(key, null).entry();
        assertEquals(Objects.hashCode(key), entry.hashCode());
    }

    /// Tests that after `setValue`, `hashCode()` follows the formula with the new value.
    @Test
    @DisplayName("hashCode() follows the formula with the new value after setValue()")
    default void hashCodeAfterSetValueFollowsFormula() {
        if (!supportsMethod(MapEntryMethods.MAP_ENTRY_SET_VALUE)) {
            return;
        }
        K key = uniqueKeys(1).getFirst();
        List<V> values = uniqueValues(2);
        T entry = sourceOf(key, values.get(0)).entry();
        entry.setValue(values.get(1));
        assertEquals(key.hashCode() ^ values.get(1).hashCode(), entry.hashCode());
    }
}
