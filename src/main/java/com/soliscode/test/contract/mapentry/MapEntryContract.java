/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.mapentry;

import java.util.Map;

import org.jspecify.annotations.Nullable;

/// **Contract for the [Map.Entry] interface.**
///
/// A test class implements it with a [com.soliscode.test.provider.MapEntryProvider] of the entry under test, and
/// providers of keys and values; JUnit runs its test methods as the class's own. Where the entry does not support
/// `setValue`, the class says so through `supportsMethod`
/// ([com.soliscode.test.methods.MapEntryMethods#MAP_ENTRY_SET_VALUE]).
///
/// It follows the Javadoc of [Map.Entry]: `getKey` and `getValue` return the mapping ([GetKeyContract],
/// [GetValueContract]), `setValue` replaces the value, returns the old one and writes through to the map behind the
/// entry ([SetValueContract]), and `equals` and `hashCode` follow the formulas there ([EqualsContract],
/// [HashCodeContract]). Where it reads the Javadoc more loosely, the method contract says so. A `null` key and a
/// `null` value are tested where the entry permits them, as `permitNullKeys()` and `permitNullValues()` say (`true`
/// unless overridden, #13): a test of an entry that refuses one, such as [Map#entry(Object, Object)]'s or a `TreeMap`'s
/// for its key, overrides the setting. What an entry does after its mapping is removed from the map, which the
/// Javadoc leaves undefined, is not tested; nor is `toString`, which [Map.Entry] does not specify.
///
/// ## Usage Examples
/// ```java
/// class TreeMapEntryTest extends AbstractTest
///         implements MapEntryContract<Map.Entry<Integer, String>, Integer, String> {
///     @Override
///     public MapEntryProvider<Map.Entry<Integer, String>, Integer, String> mapEntryProvider() {
///         return MapEntryProviders.fromMap(TreeMap::new);
///     }
///
///     @Override
///     public ObjectProvider<Integer> keyProvider() {
///         return Providers.integerProvider();
///     }
///
///     @Override
///     public ObjectProvider<String> valueProvider() {
///         return Providers.stringProvider();
///     }
///
///     @Override
///     public boolean permitNullKeys() {
///         return false;   // a TreeMap with natural ordering refuses a null key
///     }
/// }
/// ```
///
/// @param <T> the type of the entry under test
/// @param <K> the key type
/// @param <V> the value type
/// @since 0.1.3
/// @see Map.Entry
public interface MapEntryContract<T extends Map.Entry<K, V>, K extends @Nullable Object, V extends @Nullable Object>
        extends GetKeyContract<T, K, V>, GetValueContract<T, K, V>, SetValueContract<T, K, V>,
        EqualsContract<T, K, V>, HashCodeContract<T, K, V> {
}
