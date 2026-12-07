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

/// Contract for the [forEachOrdered(Consumer)][java.util.stream.Stream#forEachOrdered(java.util.function.Consumer)]
/// method of a [java.util.stream.Stream]: it performs its action once for each element, in encounter order where the
/// stream is ordered, also when it is parallel.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#forEachOrdered(java.util.function.Consumer)
public interface ForEachOrderedContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that the action sees each element once, in encounter order, on the stream and on its `parallel()`.
    @Test
    @DisplayName("forEachOrdered() keeps the encounter order")
    default void forEachOrderedKeepsTheEncounterOrder() {
        List<T> seen = Collections.synchronizedList(new ArrayList<>());
        stream().forEachOrdered(seen::add);
        assertSameElements(elements(), new ArrayList<>(seen), ordered(), "forEachOrdered(action)");
        List<T> seenInParallel = Collections.synchronizedList(new ArrayList<>());
        stream().parallel().forEachOrdered(seenInParallel::add);
        assertSameElements(elements(), new ArrayList<>(seenInParallel), ordered(), "parallel().forEachOrdered(action)");
    }
}
