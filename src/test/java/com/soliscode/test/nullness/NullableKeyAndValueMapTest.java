/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.nullness;

import org.jspecify.annotations.Nullable;

import com.soliscode.test.AbstractTest;
import com.soliscode.test.breakable.BreakableMap;
import com.soliscode.test.contract.map.MapContract;
import com.soliscode.test.provider.ObjectProvider;
import com.soliscode.test.provider.Providers;

/// [MapContract] run against a [BreakableMap] whose key and value types are `@Nullable String` and `@Nullable Integer`
/// (#13): the map permits null keys and values, and the contract's null tests run. The providers come from
/// [Providers#nullable], since a provider of `String` is not one of `@Nullable String`. The keys and values differ in
/// type, so that no entry's key equals its value, which would make every entry's hash code `0`.
class NullableKeyAndValueMapTest extends AbstractTest
        implements MapContract<BreakableMap<@Nullable String, @Nullable Integer>, @Nullable String, @Nullable Integer>,
        BreakableMap.WithProvider<@Nullable String, @Nullable Integer> {

    @Override
    public ObjectProvider<@Nullable String> keyProvider() {
        return Providers.nullable(Providers.stringProvider());
    }

    @Override
    public ObjectProvider<@Nullable Integer> valueProvider() {
        return Providers.nullable(Providers.integerProvider());
    }
}
