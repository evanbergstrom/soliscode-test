/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.ArrayList;
import java.util.List;
import java.util.Spliterator;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static com.soliscode.test.contract.stream.StreamChecks.assertSameElements;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Contract for the [spliterator()][java.util.stream.BaseStream#spliterator()] method of a [java.util.stream.Stream]:
/// the spliterator gives the elements, in encounter order where the stream is ordered. The spliterator itself is
/// [com.soliscode.test.contract.spliterator.SpliteratorContract]'s to test.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.BaseStream#spliterator()
public interface SpliteratorContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests that `tryAdvance` and then `forEachRemaining` give the elements.
    @Test
    @DisplayName("spliterator() gives the elements")
    default void spliteratorGivesTheElements() {
        Spliterator<T> spliterator = stream().spliterator();
        List<T> seen = new ArrayList<>();
        assertTrue(spliterator.tryAdvance(seen::add), "the stream's spliterator gave no first element");
        spliterator.forEachRemaining(seen::add);
        assertSameElements(elements(), seen, ordered(), "spliterator()");
    }
}
