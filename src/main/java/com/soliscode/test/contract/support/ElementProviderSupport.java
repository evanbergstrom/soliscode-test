/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.support;

import org.jspecify.annotations.Nullable;

import com.soliscode.test.provider.ObjectProvider;

/// Interface for contract classes that test iterables or collections with elements.
/// @param <E> the element type
/// @author evanbergstrom
/// @since 1.0
public interface ElementProviderSupport<E extends @Nullable Object> {

    /// Returns the elements objectProvider for the contract.
    /// @return the element objectProvider.
    ObjectProvider<E> elementProvider();
}
