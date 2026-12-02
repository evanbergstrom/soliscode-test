/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.deque;

import java.util.Deque;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.CollectionContractSupport;
import com.soliscode.test.methods.DequeMethods;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// **Contract for the `offerLast` method of a `Deque`**
/// This interface defines tests for the [offerLast()][Deque#offerLast] method.
/// It is designed to be used as a mix-in interface by test classes that verify [Deque] implementations.
///
/// @param <E> The element type being tested.
/// @param <D> The deque type being tested.
/// @author evanbergstrom
/// @see Deque#offerLast
/// @since 1.0.0
public interface OfferLastContract<D extends Deque<E>, E extends @Nullable Object>
        extends CollectionContractSupport<D, E> {

    /// Tests that the [offerLast][Deque#offerLast] method correctly adds a single element to the end of the deque.
    @DisplayName("offerLast(E) adds a single element to the end and updates size")
    @Test
    default void offerLastSingleElementReturnsTrueAndUpdatesSize() {
        if (supportsMethod(DequeMethods.OFFER_LAST)) {
            D deque = provider().emptyInstance();
            List<E> values = elementProvider().createUniqueInstances(DEFAULT_SIZE);
            for (int i = 0; i < values.size(); i++) {
                E element = values.get(i);
                assertTrue(deque.offerLast(element));
                assertTrue(deque.contains(element));
                assertEquals(i + 1, deque.size());
                assertEquals(element, deque.peekLast());
            }
        } else {
            D deque = provider().emptyInstance();
            E element = elementProvider().createInstance();
            assertThrows(UnsupportedOperationException.class, () -> deque.offerLast(element));
        }
    }

    /// Tests that the [offerLast][Deque#offerLast] method handles null values correctly.
    @DisplayName("offerLast(E) handles null values based on permission")
    @Test
    // NullAway: passes null to offerLast on purpose; a deque that permits nulls accepts it, others must throw.
    @SuppressWarnings("NullAway")
    default void offerLastWithNullValueHandlesCorrectly() {
        if (supportsMethod(DequeMethods.OFFER_LAST)) {
            D deque = provider().emptyInstance();
            if (permitNulls()) {
                assertTrue(deque.offerLast(null));
                assertTrue(deque.contains(null));
                assertEquals(1, deque.size());
                assertNull(deque.peekLast());
            } else {
                assertThrows(NullPointerException.class, () -> deque.offerLast(null));
            }
        } else {
            D deque = provider().emptyInstance();
            assertThrows(UnsupportedOperationException.class, () -> deque.offerLast(null));
        }
    }

    /// Tests that the [offerLast][Deque#offerLast] method handles duplicate values correctly.
    @DisplayName("offerLast(E) handles duplicate values based on permission")
    @Test
    default void offerLastWithDuplicateValueHandlesCorrectly() {
        if (supportsMethod(DequeMethods.OFFER_LAST)) {
            if (permitDuplicates()) {
                List<E> values = elementProvider().createUniqueInstances(DEFAULT_SIZE);
                D deque = provider().createInstance(values);
                for (int i = 0; i < values.size(); i++) {
                    E element = values.get(i);
                    assertTrue(deque.offerLast(element));
                    assertTrue(deque.contains(element));
                    assertEquals(values.size() + i + 1, deque.size());
                    assertEquals(element, deque.peekLast());
                }
            } else {
                D deque = provider().emptyInstance();
                E value = elementProvider().createInstance();
                assertTrue(deque.offerLast(value));
                E otherValue = elementProvider().copyInstance(value);
                assertFalse(deque.offerLast(otherValue));
                assertEquals(1, deque.size());
            }
        } else {
            D deque = provider().emptyInstance();
            assertThrows(UnsupportedOperationException.class,
                    () -> deque.offerLast(elementProvider().createInstance()));
        }
    }
}
