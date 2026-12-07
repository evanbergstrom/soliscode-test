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

import static com.soliscode.test.contract.stream.StreamChecks.assertLazy;
import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;

/// Contract for the [peek(Consumer)][java.util.stream.Stream#peek(java.util.function.Consumer)] method of a
/// [java.util.stream.Stream]: it is lazy, it keeps the elements, and it calls its action once for each element.
///
/// It reads the Javadoc more strictly in one place, and says so: "performing the provided action on each element as
/// elements are consumed" is read as a call for each element of `peek(action).toList()`, though `Stream`'s Javadoc
/// lets an implementation elide calls whose side effects do not change the result.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#peek(java.util.function.Consumer)
public interface PeekContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `peek` calls its action only once a terminal operation runs.
    @Test
    @DisplayName("peek() is lazy")
    default void peekIsLazy() {
        assertLazy(stream(), (s, called) -> s.peek(e -> called.run()), "peek");
    }

    /// Tests that `peek`'s action sees each element once, and that the stream keeps its elements.
    @Test
    @DisplayName("peek() calls the action for each element")
    default void peekCallsTheActionForEachElement() {
        List<T> peeked = Collections.synchronizedList(new ArrayList<>());
        assertSameElements(elements(), stream().peek(peeked::add).toList(), ordered(), "peek(action)");
        assertSameElements(elements(), new ArrayList<>(peeked), false, "the elements peek's action was given");
    }
}
