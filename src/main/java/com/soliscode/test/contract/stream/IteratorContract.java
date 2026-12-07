/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;

/// Contract for the [iterator()][java.util.stream.BaseStream#iterator()] method of a [java.util.stream.Stream]: the
/// iterator gives the elements, in encounter order where the stream is ordered. The iterator itself is
/// [com.soliscode.test.contract.iterator.IteratorContract]'s to test.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.BaseStream#iterator()
public interface IteratorContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `hasNext()` and `next()` give the elements.
    @Test
    @DisplayName("iterator() gives the elements")
    default void iteratorGivesTheElements() {
        Iterator<T> it = stream().iterator();
        List<T> seen = new ArrayList<>();
        while (it.hasNext()) {
            seen.add(it.next());
        }
        assertSameElements(elements(), seen, ordered(), "iterator()");
    }
}
