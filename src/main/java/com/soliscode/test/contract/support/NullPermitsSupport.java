/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.support;

/// Says whether the map or map entry under test permits a `null` key and a `null` value: the two settings that
/// [MapContractSupport] and [MapEntryContractSupport] share (#13). They are declared once, here, so that a test class
/// that implements both a `Map` and a `Map.Entry` contract inherits one default of each.
///
/// @since 0.1.8
public interface NullPermitsSupport {

    /// Says whether the map or entry under test permits a `null` key.
    ///
    /// - A `Map` contract: where it does not, the tests that pass a `null` key expect `NullPointerException`; where
    ///   it does, those tests do not run.
    /// - A `Map.Entry` contract: where it does, the null-key tests run; where it does not, they do not, since an
    ///   entry that refuses a `null` key refuses it when it is made, which `Map.Entry` does not specify.
    ///
    /// @return `true` unless overridden; `ConcurrentMapContractSupport` returns `false`
    /// @since 0.1.2 (on `MapContractSupport`; here since 0.1.8)
    default boolean permitNullKeys() {
        return true;
    }

    /// Says whether the map or entry under test permits a `null` value.
    ///
    /// - A `Map` contract: where it does not, the tests that pass a `null` value expect `NullPointerException`;
    ///   where it does, those tests do not run.
    /// - A `Map.Entry` contract: where it does, the null-value tests run; where it does not, they do not.
    ///
    /// @return `true` unless overridden; `ConcurrentMapContractSupport` returns `false`
    /// @since 0.1.2 (on `MapContractSupport`; here since 0.1.8)
    default boolean permitNullValues() {
        return true;
    }
}
