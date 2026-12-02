/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.coverage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import com.soliscode.test.AbstractTest;
import com.soliscode.test.InterfaceMethod;
import com.soliscode.test.MethodStatus;
import com.soliscode.test.breakable.Break;
import com.soliscode.test.breakable.BreakableMapEntry;
import com.soliscode.test.contract.mapentry.MapEntryContract;
import com.soliscode.test.provider.MapEntryProvider;
import com.soliscode.test.provider.MapEntryProviders;
import com.soliscode.test.provider.MapEntrySource;
import com.soliscode.test.provider.ObjectProvider;
import com.soliscode.test.provider.Providers;

/// The subjects `ContractCoverageTest` runs `MapEntryContract` against: JDK entries, and breakable ones over a
/// `HashMap`'s entry, so that a break of the write-through shows (#39). A `HashMap` entry permits a `null` key and
/// value, so the null tests run on the breakables (#13).
final class MapEntrySubjects {

    private MapEntrySubjects() { }

    /// `MapEntryContract` on an entry provider, with `Integer` keys and `String` values, which does not support the
    /// given methods, and permits a `null` key and value as it says (#13).
    static class Subject extends AbstractTest
            implements MapEntryContract<Map.Entry<Integer, String>, Integer, String> {
        private final MapEntryProvider<Map.Entry<Integer, String>, Integer, String> entries;
        private final boolean nullKeys;
        private final boolean nullValues;

        Subject(final MapEntryProvider<Map.Entry<Integer, String>, Integer, String> entriesArg,
                final List<InterfaceMethod> unsupported, final boolean nullKeysArg, final boolean nullValuesArg) {
            this.entries = entriesArg;
            this.nullKeys = nullKeysArg;
            this.nullValues = nullValuesArg;
            unsupported.forEach(this::doesNotSupportMethod);
        }

        @Override
        public boolean permitNullKeys() {
            return nullKeys;
        }

        @Override
        public boolean permitNullValues() {
            return nullValues;
        }

        @Override
        public MapEntryProvider<Map.Entry<Integer, String>, Integer, String> mapEntryProvider() {
            return entries;
        }

        @Override
        public ObjectProvider<Integer> keyProvider() {
            return Providers.integerProvider();
        }

        @Override
        public ObjectProvider<String> valueProvider() {
            return Providers.stringProvider();
        }
    }

    /// `MapEntryContract` on a JDK entry.
    static final class JdkEntry extends Subject {
        /// An entry that permits a `null` key and value.
        JdkEntry(final MapEntryProvider<Map.Entry<Integer, String>, Integer, String> entries,
                 final InterfaceMethod... unsupported) {
            this(entries, true, true, unsupported);
        }

        /// An entry that permits a `null` key and value as the two flags say.
        JdkEntry(final MapEntryProvider<Map.Entry<Integer, String>, Integer, String> entries, final boolean nullKeys,
                 final boolean nullValues, final InterfaceMethod... unsupported) {
            super(entries, List.of(unsupported), nullKeys, nullValues);
        }
    }

    /// `MapEntryContract` on a `BreakableMapEntry` over a `HashMap`'s entry, backed by the map, with a break or none.
    static final class BrokenEntry extends Subject {
        BrokenEntry(final @Nullable Break b, final Optional<InterfaceMethod> unsupported) {
            super(breakable(b, unsupported), unsupported.stream().toList(), true, true);
        }
    }

    private static MapEntryProvider<Map.Entry<Integer, String>, Integer, String> breakable(
            final @Nullable Break b, final Optional<InterfaceMethod> unsupported) {
        MapEntryProvider<Map.Entry<Integer, String>, Integer, String> maps = MapEntryProviders.fromMap(HashMap::new);
        Set<Break> breaks = b == null ? Set.of() : Set.of(b);
        Map<InterfaceMethod, MethodStatus> statuses = new HashMap<>();
        unsupported.ifPresent(m -> statuses.put(m, new MethodStatus(false)));
        return (key, value) -> {
            MapEntrySource<Map.Entry<Integer, String>, Integer, String> inner = maps.source(key, value);
            return new BrokenSource(inner, new BreakableMapEntry<>(inner.entry(), breaks, statuses));
        };
    }

    /// A breakable entry over a map's, read through the map's source.
    private record BrokenSource(MapEntrySource<Map.Entry<Integer, String>, Integer, String> inner,
                                Map.Entry<Integer, String> entry)
            implements MapEntrySource<Map.Entry<Integer, String>, Integer, String> {
        @Override
        public Optional<String> backingValue() {
            return inner.backingValue();
        }
    }
}
