/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.sortedmap;

import java.util.SortedMap;

import org.jspecify.annotations.Nullable;

import com.soliscode.test.InterfaceMethod;
import com.soliscode.test.contract.sequencedmap.SequencedMapContract;

/// **Contract for the `SortedMap` interface**
///
/// This contract extends [SequencedMapContract] and adds tests for the methods defined in [SortedMap].
/// It is designed to be used as a mix-in interface by test classes that verify [SortedMap]
/// implementations.
///
/// ## Purpose
/// The purpose of this contract is to ensure that a sorted map implementation correctly:
/// - Implements all navigation methods (`firstKey`, `lastKey`, etc.).
/// - Correctly implements view methods (`subMap`, `headMap`, `tailMap`).
/// - Handles `comparator` and `reversed` views correctly.
/// - Inherits all tests from [SequencedMapContract].
///
/// ## Usage Examples
/// To use this contract, implement it in your test class along with the required support interfaces:
///
/// ```java
/// class MySortedMapContractTest implements SortedMapContract<MySortedMap<String, String>, String, String> {
///     @Override
///     public MapProvider<MySortedMap<String, String>, String, String> objectProvider() {
///         return MySortedMap::new;
///     }
/// }
/// ```
///
/// ## Thread Safety
/// This contract interface does not provide any thread-safety guarantees. The thread safety of the
/// tests depends on the [SortedMap] and [com.soliscode.test.provider.MapProvider] implementations being tested.
///
/// @param <M> The map type being tested.
/// @param <K> The key type being tested.
/// @param <V> The value type being tested.
/// @author evanbergstrom
/// @see SortedMap
/// @since 1.0.0
public interface SortedMapContract<M extends SortedMap<K, V>, K extends @Nullable Object,
        V extends @Nullable Object> extends SequencedMapContract<M, K, V>,
        ComparatorContract<M, K, V>,
        SubMapContract<M, K, V>,
        HeadMapContract<M, K, V>,
        TailMapContract<M, K, V>,
        FirstKeyContract<M, K, V>,
        LastKeyContract<M, K, V>,
        SortedPutFirstContract<M, K, V>,
        SortedPutLastContract<M, K, V>,
        SortedReversedContract<M, K, V> {

    @Override
    boolean supportsMethod(InterfaceMethod method);

    @Override
    void doesNotSupportMethod(InterfaceMethod method);
}
