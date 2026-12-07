/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.collector;

import java.util.concurrent.ConcurrentMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.DisplayName;

import com.soliscode.test.AbstractTest;
import com.soliscode.test.provider.CollectorProvider;
import com.soliscode.test.provider.CollectorProviders;

/// `CollectorContract` run by JUnit on `Collectors.toConcurrentMap(identity(), identity())`, as a user's test class
/// runs it. The collector refuses a duplicate key, which shows that each test accumulates each element once.
@DisplayName("CollectorContract on Collectors.toConcurrentMap(identity(), identity())")
public class ToConcurrentMapCollectorTest extends AbstractTest
        implements CollectorContract<Integer, ConcurrentMap<Integer, Integer>> {

    /// Default constructor.
    public ToConcurrentMapCollectorTest() {
        super();
    }

    @Override
    public CollectorProvider<Integer, ConcurrentMap<Integer, Integer>> collectorProvider() {
        return CollectorProviders.of(Collectors.toConcurrentMap(Function.identity(), Function.identity()),
                ToListCollectorTest.ELEMENTS, GroupingByConcurrentCollectorTest.CONCURRENT_ELEMENTS);
    }
}
