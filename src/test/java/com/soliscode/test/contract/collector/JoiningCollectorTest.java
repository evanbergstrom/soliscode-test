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

/// `CollectorContract` run by JUnit on `Collectors.joining()`, as a user's test class runs it.
@DisplayName("CollectorContract on Collectors.joining()")
public class JoiningCollectorTest extends AbstractTest implements CollectorContract<CharSequence, String> {

    /// The elements, the empty string among them.
    static final List<String> ELEMENTS = List.of("a", "bc", "", "d", "ef");

    /// Default constructor.
    public JoiningCollectorTest() {
        super();
    }

    @Override
    public CollectorProvider<CharSequence, String> collectorProvider() {
        return CollectorProviders.of(Collectors.joining(), ELEMENTS);
    }
}
