/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.StreamContractSupport;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/// Contract for using a [java.util.stream.Stream] once. `Stream`'s Javadoc says a stream "should be operated on
/// (invoking an intermediate or terminal stream operation) only once", and that an implementation "may throw
/// `IllegalStateException` if it detects that the stream is being reused". The contract reads it more strictly where
/// [#streamDetectsReuse()] claims it, and only there: after `map`, `filter`, `count`, `toList` or `iterator`, a second
/// `filter` or `count` throws `IllegalStateException`. `parallel`, `sequential`, `unordered` and `onClose` are not used
/// for it, since they may return the stream itself.
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream
public interface SingleUseContract<T extends @Nullable Object> extends StreamContractSupport<T> {

    /// Tests, where [#streamDetectsReuse()] claims it, that a stream used once refuses a second operation.
    @Test
    @DisplayName("a stream is used once, where claimed")
    default void aStreamIsUsedOnce() {
        if (!streamDetectsReuse()) {
            return;
        }
        List<Function<Stream<T>, Object>> firsts = List.of(s -> s.map(e -> e), s -> s.filter(e -> true),
                Stream::count, Stream::toList, Stream::iterator);
        List<String> firstNames = List.of("map", "filter", "count", "toList", "iterator");
        for (int i = 0; i < firsts.size(); i++) {
            String first = firstNames.get(i);
            Stream<T> filtered = stream();
            assertNotNull(firsts.get(i).apply(filtered));
            assertThrows(IllegalStateException.class, () -> filtered.filter(e -> true),
                    () -> "filter after " + first + " should throw IllegalStateException");
            Stream<T> counted = stream();
            assertNotNull(firsts.get(i).apply(counted));
            assertThrows(IllegalStateException.class, counted::count,
                    () -> "count after " + first + " should throw IllegalStateException");
        }
    }
}
