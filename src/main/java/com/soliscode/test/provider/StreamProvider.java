/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.provider;

import java.util.List;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;

/// Makes what a [com.soliscode.test.contract.stream.StreamContract] tests: new streams of the class under test, the
/// elements each holds, and whether they are ordered.
///
/// A stream is used once, so [#stream()] makes a new one on each call, each holding [#elements()]. The elements need
/// at least three that differ (by `equals`), so that a skipped or reordered element shows; they may hold `null` and
/// duplicates.
///
/// The contract closes few of the streams it uses (those of its close and laziness tests); the others are left to the
/// garbage collector, as `BaseStream`'s Javadoc says most streams may be. A provider of streams over a resource that
/// must be closed (`Files.lines`, for example) keeps the streams it makes, and the test class closes them in an
/// `@AfterEach` method of its own.
///
/// ## Usage Examples
/// ```java
/// class ArrayListStreamTest extends AbstractTest implements StreamContract<Integer> {
///     @Override
///     public StreamProvider<Integer> streamProvider() {
///         return StreamProviders.stream(new ArrayList<>(List.of(3, 1, 4, 5, 9, 2, 6, 8)));
///     }
/// }
/// ```
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see StreamProviders
public interface StreamProvider<T extends @Nullable Object> {

    /// Returns a new stream of the class under test, holding [#elements()]: a new one on each call.
    ///
    /// @return the stream
    Stream<T> stream();

    /// Returns the elements each stream holds, in its encounter order where it is ordered: at least three that
    /// differ. A contract does not change them.
    ///
    /// @return the elements
    List<T> elements();

    /// Whether the streams are ordered: whether their encounter order is that of [#elements()].
    ///
    /// @return `true` unless overridden
    default boolean ordered() {
        return true;
    }
}
