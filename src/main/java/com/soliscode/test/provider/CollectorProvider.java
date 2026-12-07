/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.provider;

import java.util.List;
import java.util.stream.Collector;

import org.jspecify.annotations.Nullable;

/// Makes what a [com.soliscode.test.contract.collector.CollectorContract] tests: the collector under test, and the
/// elements it collects.
///
/// The collector's container type is hidden behind `?`, as the JDK's `Collectors` hide it, so that a test class need
/// not name it. The elements should differ from one another, so that reversing them changes an ordered collector's
/// result. Each test accumulates each element once.
///
/// ## Usage Examples
/// ```java
/// class ToListTest extends AbstractTest implements CollectorContract<Integer, List<Integer>> {
///     @Override
///     public CollectorProvider<Integer, List<Integer>> collectorProvider() {
///         return CollectorProviders.of(Collectors.toList(), List.of(3, 1, 4, 5, 9, 2, 6, 8));
///     }
/// }
/// ```
///
/// @param <T> the type of the elements
/// @param <R> the type of the result
/// @since 0.1.8
/// @see CollectorProviders
public interface CollectorProvider<T extends @Nullable Object, R extends @Nullable Object> {

    /// Returns the collector under test.
    ///
    /// @return the collector
    Collector<T, ?, R> collector();

    /// Returns the elements the collector collects, in an encounter order: at least two. A contract does not change
    /// them.
    ///
    /// @return the elements
    List<T> elements();

    /// Returns the elements the concurrency test accumulates from several threads into one container, where the
    /// collector reports [Collector.Characteristics#CONCURRENT]: at least two, and best many (thousands), and
    /// distinct, so that a race has room to show. A contract does not change them.
    ///
    /// @return the elements, [#elements()] unless overridden
    default List<T> concurrentElements() {
        return elements();
    }
}
