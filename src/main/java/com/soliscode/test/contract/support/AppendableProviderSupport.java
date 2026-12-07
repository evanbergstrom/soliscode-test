/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.support;

import com.soliscode.test.provider.AppendableProvider;

/// Interface for contract classes that test an [Appendable], which an [AppendableProvider] makes.
///
/// @param <T> the class under test
/// @since 0.1.8
public interface AppendableProviderSupport<T extends Appendable> {

    /// Returns the provider of the appendables under test, what they hold, and the contents to append.
    ///
    /// @return the appendable provider
    AppendableProvider<T> appendableProvider();
}
