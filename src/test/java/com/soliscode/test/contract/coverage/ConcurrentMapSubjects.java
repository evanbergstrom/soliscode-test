/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.coverage;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;

import com.soliscode.test.AbstractTest;
import com.soliscode.test.breakable.BreakableConcurrentMap;
import com.soliscode.test.contract.DynamicMapContract;
import com.soliscode.test.contract.concurrentmap.ConcurrentMapContract;
import com.soliscode.test.contract.concurrentmap.ThreadSafeConcurrentMapContract;
import com.soliscode.test.contract.support.WithIntegerKeyAndStringValue;
import com.soliscode.test.provider.MapProvider;
import com.soliscode.test.provider.MapProviders;

/// The subjects `ContractCoverageTest` runs `ConcurrentMapContract` and `ThreadSafeConcurrentMapContract` against:
/// `ConcurrentHashMap`, `ConcurrentSkipListMap` and `BreakableConcurrentMap`. Moved out of `ContractCoverageTest`
/// unchanged, to keep it under Checkstyle's file length (#48).
final class ConcurrentMapSubjects {

    private ConcurrentMapSubjects() { }

    static final class JdkConcurrentMap extends AbstractTest
            implements ConcurrentMapContract<ConcurrentHashMap<Integer, String>, Integer, String>,
            WithIntegerKeyAndStringValue<ConcurrentHashMap<Integer, String>> {
        @Override
        public MapProvider<Integer, String, ConcurrentHashMap<Integer, String>> provider() {
            return concurrentHashMaps();
        }
    }

    static final class JdkConcurrentSkipListMap extends AbstractTest
            implements ConcurrentMapContract<ConcurrentSkipListMap<Integer, String>, Integer, String>,
            WithIntegerKeyAndStringValue<ConcurrentSkipListMap<Integer, String>> {
        @Override
        public MapProvider<Integer, String, ConcurrentSkipListMap<Integer, String>> provider() {
            return concurrentSkipListMaps();
        }
    }

    static final class JdkThreadSafeConcurrentMap extends AbstractTest
            implements ThreadSafeConcurrentMapContract<ConcurrentHashMap<Integer, String>, Integer, String>,
            WithIntegerKeyAndStringValue<ConcurrentHashMap<Integer, String>> {
        @Override
        public MapProvider<Integer, String, ConcurrentHashMap<Integer, String>> provider() {
            return concurrentHashMaps();
        }
    }

    static final class JdkThreadSafeConcurrentSkipListMap extends AbstractTest
            implements ThreadSafeConcurrentMapContract<ConcurrentSkipListMap<Integer, String>, Integer, String>,
            WithIntegerKeyAndStringValue<ConcurrentSkipListMap<Integer, String>> {
        @Override
        public MapProvider<Integer, String, ConcurrentSkipListMap<Integer, String>> provider() {
            return concurrentSkipListMaps();
        }
    }

    static final class BrokenConcurrentMap
            extends DynamicMapContract<BreakableConcurrentMap<Integer, String>, Integer, String>
            implements ConcurrentMapContract<BreakableConcurrentMap<Integer, String>, Integer, String> {
        BrokenConcurrentMap(final BreakableConcurrentMap.Builder<Integer, String> builder) {
            super(builder, WithIntegerKeyAndStringValue.KEY_PROVIDER, WithIntegerKeyAndStringValue.VALUE_PROVIDER);
        }
    }

    static final class BrokenThreadSafeConcurrentMap
            extends DynamicMapContract<BreakableConcurrentMap<Integer, String>, Integer, String>
            implements ThreadSafeConcurrentMapContract<BreakableConcurrentMap<Integer, String>, Integer, String> {
        BrokenThreadSafeConcurrentMap(final BreakableConcurrentMap.Builder<Integer, String> builder) {
            super(builder, WithIntegerKeyAndStringValue.KEY_PROVIDER, WithIntegerKeyAndStringValue.VALUE_PROVIDER);
        }
    }

    private static MapProvider<Integer, String, ConcurrentHashMap<Integer, String>> concurrentHashMaps() {
        return MapProviders.from(ConcurrentHashMap::new, (m) -> new ConcurrentHashMap<>(m),
                (m) -> new ConcurrentHashMap<>(m),
                WithIntegerKeyAndStringValue.KEY_PROVIDER, WithIntegerKeyAndStringValue.VALUE_PROVIDER);
    }

    private static MapProvider<Integer, String, ConcurrentSkipListMap<Integer, String>> concurrentSkipListMaps() {
        return MapProviders.from(ConcurrentSkipListMap::new, (m) -> new ConcurrentSkipListMap<>(m),
                (m) -> new ConcurrentSkipListMap<>(m),
                WithIntegerKeyAndStringValue.KEY_PROVIDER, WithIntegerKeyAndStringValue.VALUE_PROVIDER);
    }
}
