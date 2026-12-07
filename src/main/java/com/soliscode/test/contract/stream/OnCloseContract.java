/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static org.junit.jupiter.api.Assertions.assertEquals;

/// Contract for the [onClose(Runnable)][java.util.stream.BaseStream#onClose(java.lang.Runnable)] method of a
/// [java.util.stream.Stream]: an intermediate operation, so lazy, its handler run only on `close()`; and it returns "an
/// equivalent stream", with the same elements. How the handlers run is [CloseContract]'s to test.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.BaseStream#onClose(java.lang.Runnable)
public interface OnCloseContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that the handler is not run before `close()`, and is run by it.
    @Test
    @DisplayName("onClose() is lazy")
    default void onCloseIsLazy() {
        AtomicInteger runs = new AtomicInteger();
        Stream<T> stream = stream().onClose(runs::incrementAndGet);
        assertEquals(elements().size(), stream.toList().size(), "onClose(handler).toList()");
        assertEquals(0, runs.get(), "onClose's handler ran before close()");
        stream.close();
        assertEquals(1, runs.get(), "onClose's handler runs on close()");
    }

    /// Tests that `onClose` keeps the elements.
    @Test
    @DisplayName("onClose() keeps the elements")
    default void onCloseKeepsTheElements() {
        assertSameElements(elements(), stream().onClose(() -> { }).toList(), ordered(), "onClose(handler)");
    }
}
