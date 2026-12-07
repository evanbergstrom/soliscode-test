/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.collector;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.CollectorContractSupport;

/// Contract for the [supplier()][java.util.stream.Collector#supplier()] method of a [java.util.stream.Collector].
///
/// The Javadoc calls the supplier "a function that creates and returns a new mutable result container". The contract
/// reads "new" strictly, as a distinct object: two calls of one supplier must not return the same container.
///
/// @param <T> the type of the elements
/// @param <R> the type of the result
/// @since 0.1.8
/// @see java.util.stream.Collector#supplier()
public interface SupplierContract<T extends @Nullable Object, R extends @Nullable Object>
        extends CollectorContractSupport<T, R> {

    /// Tests that two `get()`s of one `supplier()` return two containers, not the same one.
    @Test
    @DisplayName("supplier() returns a new container on each call")
    default void supplierReturnsANewContainer() {
        CollectorChecks.supplierReturnsANewContainer(collector());
    }
}
