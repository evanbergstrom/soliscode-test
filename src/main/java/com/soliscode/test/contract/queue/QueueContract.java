/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.queue;

import java.util.Queue;

import org.jspecify.annotations.Nullable;

import com.soliscode.test.contract.collection.CollectionContract;
import com.soliscode.test.methods.QueueMethods;

/// **Contract for the `Queue` interface**
///
/// This contract interface provides a comprehensive suite of tests for implementations
/// of the [Queue] interface. It is designed to be used as a mix-in interface by test
/// classes that verify queue-based collections.
///
/// ## Purpose
/// The purpose of this contract is to ensure that a queue implementation correctly:
/// - Implements all [Queue] methods according to their specifications.
/// - Correctly handles insertions, removals, and retrievals from the head of the queue.
/// - Inherits all tests from [CollectionContract].
///
/// ## Usage Examples
/// To use this contract, implement it in your test class along with the required support interfaces:
///
/// ```java
/// class MyQueueContractTest implements QueueContract<String, MyQueue<String>> {
///     @Override
///     public CollectionProvider<String, MyQueue<String>> objectProvider() {
///         return MyQueue::new;
///     }
/// }
/// ```
///
/// ## Thread Safety
/// This contract interface does not provide any thread-safety guarantees. The thread safety of the
/// tests depends on the [Queue] and [com.soliscode.test.provider.CollectionProvider] implementations being tested.
///
/// @param <Q> The queue type being tested.
/// @param <E> The element type being tested.
/// @author evanbergstrom
/// @see Queue
/// @since 1.0.0
public interface QueueContract<Q extends Queue<E>, E extends @Nullable Object> extends CollectionContract<Q, E>,
        ElementContract<Q, E>,
        OfferContract<Q, E>,
        PeekContract<Q, E>,
        PollContract<Q, E>,
        RemoveContract<Q, E> {

    @Override
    default void doesNotSupportModification() {
        CollectionContract.super.doesNotSupportModification();
        doesNotSupportMethod(QueueMethods.OFFER);
        doesNotSupportMethod(QueueMethods.POLL);
        doesNotSupportMethod(QueueMethods.REMOVE);
    }
}
