/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;

/// Contract for the [forEach(Consumer)][java.util.stream.Stream#forEach(java.util.function.Consumer)] method of a
/// [java.util.stream.Stream]: it performs its action once for each element. Its order, and the threads it runs on, are
/// not tested: the Javadoc says it is "explicitly nondeterministic".
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#forEach(java.util.function.Consumer)
public interface ForEachContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that the action sees each element once, in any order.
    @Test
    @DisplayName("forEach() calls the action for each element")
    default void forEachCallsTheActionForEachElement() {
        List<T> seen = Collections.synchronizedList(new ArrayList<>());
        stream().forEach(seen::add);
        assertSameElements(elements(), new ArrayList<>(seen), false, "forEach(action)");
    }
}
