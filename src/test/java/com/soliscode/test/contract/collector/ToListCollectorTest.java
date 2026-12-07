/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.collector;

import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.DisplayName;

import com.soliscode.test.AbstractTest;
import com.soliscode.test.provider.CollectorProvider;
import com.soliscode.test.provider.CollectorProviders;

/// `CollectorContract` run by JUnit on `Collectors.toList()`, as a user's test class runs it.
@DisplayName("CollectorContract on Collectors.toList()")
public class ToListCollectorTest extends AbstractTest implements CollectorContract<Integer, List<Integer>> {

    /// The elements: distinct, so that a change of order shows.
    static final List<Integer> ELEMENTS = List.of(3, 1, 4, 5, 9, 2, 6, 8);

    /// Default constructor.
    public ToListCollectorTest() {
        super();
    }

    @Override
    public CollectorProvider<Integer, List<Integer>> collectorProvider() {
        return CollectorProviders.of(Collectors.toList(), ELEMENTS);
    }
}
