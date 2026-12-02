/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.deque;

import java.util.Deque;

import org.jspecify.annotations.Nullable;

import com.soliscode.test.contract.queue.QueueContract;
import com.soliscode.test.contract.sequencedcollection.SequencedCollectionContract;
import com.soliscode.test.methods.DequeMethods;

/// Test suite for classes that implement the [Deque] interface. When implementing this class, the only method that will
/// need to be implemented is [com.soliscode.test.contract.support.CollectionContractSupport#provider()].
///
/// @param <E> The element type being tested.
/// @param <D> The deque type being tested.
/// @author evanbergstrom
/// @since 1.0
public interface DequeContract<D extends Deque<E>, E extends @Nullable Object>
        extends QueueContract<D, E>, SequencedCollectionContract<D, E>,
        OfferFirstContract<D, E>,
        OfferLastContract<D, E>,
        PollFirstContract<D, E>,
        PollLastContract<D, E>,
        PeekFirstContract<D, E>,
        PeekLastContract<D, E>,
        RemoveFirstOccurrenceContract<D, E>,
        RemoveLastOccurrenceContract<D, E>,
        PushContract<D, E>,
        PopContract<D, E>,
        DescendingIteratorContract<D, E> {

    @Override
    default void doesNotSupportModification() {
        QueueContract.super.doesNotSupportModification();
        doesNotSupportMethod(DequeMethods.OFFER_FIRST);
        doesNotSupportMethod(DequeMethods.OFFER_LAST);
        doesNotSupportMethod(DequeMethods.POLL_FIRST);
        doesNotSupportMethod(DequeMethods.POLL_LAST);
        doesNotSupportMethod(DequeMethods.REMOVE_FIRST_OCCURRENCES);
        doesNotSupportMethod(DequeMethods.REMOVE_LAST_OCCURRENCES);
        doesNotSupportMethod(DequeMethods.PUSH);
        doesNotSupportMethod(DequeMethods.POP);
    }
}
