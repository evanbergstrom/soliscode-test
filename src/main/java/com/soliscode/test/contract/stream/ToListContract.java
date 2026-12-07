/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static org.junit.jupiter.api.Assertions.assertThrows;

/// Contract for the [toList()][java.util.stream.Stream#toList()] method of a [java.util.stream.Stream]: it gives the
/// elements, in encounter order where the stream is ordered, in a list that is unmodifiable ("calls to any mutator
/// method will always cause `UnsupportedOperationException` to be thrown"). Its type and serializability are not
/// tested: the Javadoc gives "no guarantees" of them.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream#toList()
public interface ToListContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `toList()` holds the elements.
    @Test
    @DisplayName("toList() holds the elements")
    default void toListHoldsTheElements() {
        assertSameElements(elements(), stream().toList(), ordered(), "toList()");
    }

    /// Tests that `add`, `remove`, `set` and `clear` of the list `toList()` returns throw
    /// `UnsupportedOperationException`.
    @Test
    @DisplayName("toList() is unmodifiable")
    default void toListIsUnmodifiable() {
        List<T> elements = elements();
        List<T> list = stream().toList();
        T first = elements.getFirst();
        assertThrows(UnsupportedOperationException.class, () -> list.add(first), "toList().add");
        assertThrows(UnsupportedOperationException.class, () -> list.remove(0), "toList().remove");
        assertThrows(UnsupportedOperationException.class, () -> list.set(0, first), "toList().set");
        assertThrows(UnsupportedOperationException.class, list::clear, "toList().clear");
    }
}
