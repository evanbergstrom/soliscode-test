/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.support;

import org.jspecify.annotations.Nullable;

import com.soliscode.test.provider.CollectorProvider;

/// Interface for contract classes that test a [java.util.stream.Collector], which a [CollectorProvider] makes with
/// the elements it collects.
///
/// @param <T> the type of the elements
/// @param <R> the type of the result
/// @since 0.1.8
public interface CollectorProviderSupport<T extends @Nullable Object, R extends @Nullable Object> {

    /// Returns the provider of the collector under test and its elements.
    ///
    /// @return the collector provider
    CollectorProvider<T, R> collectorProvider();
}
