/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;

import com.soliscode.test.AbstractTest;
import com.soliscode.test.provider.StreamProvider;
import com.soliscode.test.provider.StreamProviders;

/// `StreamContract` run by JUnit on `Stream.of(...)`, as a user's test class runs it, with both claims, over elements
/// with a `null` and a duplicate.
@DisplayName("StreamContract on Stream.of(...)")
public class StreamOfTest extends AbstractTest implements StreamContract<@Nullable Integer> {

    /// The elements, with a `null` and a duplicate.
    static final List<@Nullable Integer> ELEMENTS = Arrays.asList(3, 1, null, 4, 1, 5, 9);

    /// Default constructor.
    public StreamOfTest() {
        super();
    }

    @Override
    public StreamProvider<@Nullable Integer> streamProvider() {
        return StreamProviders.of(() -> Stream.of(3, 1, null, 4, 1, 5, 9), ELEMENTS);
    }

    @Override
    public boolean streamDetectsReuse() {
        return true;
    }

    @Override
    public boolean closeRunsHandlersOnce() {
        return true;
    }
}
