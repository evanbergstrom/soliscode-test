/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.support;

import org.jspecify.annotations.Nullable;

import com.soliscode.test.provider.StreamProvider;

/// Interface for contract classes that test a [java.util.stream.Stream], which a [StreamProvider] makes with the
/// elements it holds.
///
/// @param <T> the type of the elements
/// @since 0.1.8
public interface StreamProviderSupport<T extends @Nullable Object> {

    /// Returns the provider of the streams under test and their elements.
    ///
    /// @return the stream provider
    StreamProvider<T> streamProvider();
}
