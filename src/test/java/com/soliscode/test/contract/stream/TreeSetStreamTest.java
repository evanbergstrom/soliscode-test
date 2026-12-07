/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.List;
import java.util.TreeSet;

import org.junit.jupiter.api.DisplayName;

import com.soliscode.test.AbstractTest;
import com.soliscode.test.provider.StreamProvider;
import com.soliscode.test.provider.StreamProviders;

/// `StreamContract` run by JUnit on `TreeSet.stream()`, as a user's test class runs it, with both claims.
@DisplayName("StreamContract on TreeSet.stream()")
public class TreeSetStreamTest extends AbstractTest implements StreamContract<Integer> {

    /// The elements: distinct, so that a change of order shows.
    static final List<Integer> ELEMENTS = List.of(3, 1, 4, 5, 9, 2, 6, 8);

    /// Default constructor.
    public TreeSetStreamTest() {
        super();
    }

    @Override
    public StreamProvider<Integer> streamProvider() {
        return StreamProviders.stream(new TreeSet<>(ELEMENTS));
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
