/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.breakable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.SequencedSet;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import com.soliscode.test.InterfaceMethod;
import com.soliscode.test.MethodStatus;
import com.soliscode.test.methods.SequencedCollectionMethods;

/// **Breakable SequencedSet Implementation for Testing**
///
/// This class extends `BreakableSet` to provide a `SequencedSet` implementation that can be
/// programmatically broken for comprehensive testing scenarios. It maintains set semantics
/// (no duplicate elements) while adding sequence-specific operations (`addFirst`, `addLast`,
/// `getFirst`, `getLast`, `removeFirst`, `removeLast`) that can be individually configured to fail
/// in various ways.
///
/// ## Core Functionality
///
/// As a `SequencedSet` implementation, this class supports all standard set operations plus
/// sequence-specific operations that provide ordered access to elements. The class can be
/// configured to break these sequence-specific contracts through targeted breaks while
/// maintaining compatibility with the broader set testing framework.
///
/// ### SequencedSet Semantics
///
/// Under normal operation (no breaks active), `BreakableSequencedSet` maintains proper `SequencedSet` behavior:
/// - **Ordered Access**: `getFirst()` and `getLast()` return the first and last elements respectively.
/// - **Ordered Insertion**: `addFirst()` and `addLast()` insert elements at specific positions.
/// - **Ordered Removal**: `removeFirst()` and `removeLast()` remove and return specific elements.
/// - **Sequence Reversal**: `reversed()` returns a view with elements in reverse order.
/// - **Exception Handling**: Proper `NoSuchElementException` throwing for empty sets.
///
/// ### Breakable Behavior
///
/// This class utilizes breaks from `BreakableSequencedCollection` to simulate various failures
/// in sequenced operations, such as:
/// - Positional addition failures (e.g., `ADD_FIRST_DOES_NOT_ADD_ELEMENT`)
/// - Positional access failures (e.g., `GET_FIRST_ALWAYS_THROWS`)
/// - Positional removal failures (e.g., `REMOVE_FIRST_RETURNS_NULL`)
/// - Reversal failures (e.g., `REVERSED_DOES_NOT_REVERSE_COLLECTION`)
///
/// ## Usage Examples
///
/// ### Testing Positional Insertion Issues
/// ```java
/// // Create a set where addFirst adds to the end instead
/// SequencedSet<String> brokenSet = new BreakableSequencedSet.Builder<String>()
///     .addBreak(BreakableSequencedCollection.ADD_FIRST_ADDS_TO_END)
///     .build();
///
/// brokenSet.add("middle");
/// brokenSet.addFirst("first");
/// assertEquals("first", new ArrayList<>(brokenSet).get(1)); // "first" is at the end
/// ```
///
/// ### Testing Reversal Failures
/// ```java
/// // Create a set where reversed() returns the original set
/// SequencedSet<Integer> brokenSet = new BreakableSequencedSet.Builder<Integer>()
///     .addElements(1, 2)
///     .addBreak(BreakableSequencedCollection.REVERSED_DOES_NOT_REVERSE_COLLECTION)
///     .build();
///
/// assertEquals(1, brokenSet.reversed().getFirst()); // Still 1
/// ```
///
/// ## Thread Safety
///
/// Built with `setSafe(true)`, the set runs each of its methods under a lock of its own, and so does `reversed()`, a
/// set over the store's reversed view that shares this set's lock and has its method statuses and none of its breaks
/// (#52). Built otherwise, the set and its view take no lock.
///
/// @param <E> the type of elements maintained by this sequenced set
/// @author evanbergstrom
/// @since 1.0.0
/// @see BreakableSet
/// @see SequencedSet
/// @see BreakableSequencedCollection
/// @see java.util.LinkedHashSet
public class BreakableSequencedSet<E extends @Nullable Object> extends BreakableSet<E> implements SequencedSet<E> {

    /// Underlying set storage.
    private final SequencedSet<E> sequencedSet;

    /// Creates a new empty `BreakableSequencedSet` with default configuration.
    ///
    /// The set uses a `LinkedHashSet` as the backing collection and has no breaks active.
    public BreakableSequencedSet() {
        this(new LinkedHashSet<>(), new HashSet<>(), new HashMap<>(), DEFAULT_CHARACTERISTICS, DEFAULT_PERMITS,
                DEFAULT_SAFETY, Object.class);
    }

    /// Creates a new `BreakableSequencedSet` as a shallow copy of another `BreakableSequencedSet`.
    ///
    /// @param other the `BreakableSequencedSet` to copy from
    /// @throws NullPointerException if `other` is null
    public BreakableSequencedSet(final BreakableSequencedSet<E> other) {
        this(new LinkedHashSet<>(other.sequencedSet), new HashSet<>(other.breaks()),
                new HashMap<>(other.methodStatuses()), other.characteristics(), other.permits(), other.isSafe(),
                other.compatibleType());
    }

    /// Creates a new `BreakableSequencedSet` using the specified sequenced set as the backing store.
    ///
    /// @param sequencedSetArg the backing sequenced set to use for element storage
    /// @throws NullPointerException if `sequencedSet` is null
    public BreakableSequencedSet(final SequencedSet<E> sequencedSetArg) {
        this(sequencedSetArg, new HashSet<>(), new HashMap<>(), DEFAULT_CHARACTERISTICS, DEFAULT_PERMITS,
                DEFAULT_SAFETY, Object.class);
    }

    /// Creates a new `BreakableSequencedSet` with full configuration control.
    ///
    /// @param sequencedSetArg the backing sequenced set for element storage
    /// @param breaks the collection of breaks to activate, copied
    /// @param methodStatuses the method status configuration
    /// @param characteristics the spliterator characteristics
    /// @param permits the flags that indicate what types of values are supported by the collection
    /// @param isSafe whether the collection is safe for concurrent access
    /// @param compatibleType the type that this collection is compatible with.
    /// @throws NullPointerException if `sequencedSet`, `breaks`, or `methodStatuses` is null
    protected BreakableSequencedSet(final SequencedSet<E> sequencedSetArg, final Set<Break> breaks,
                                    final Map<InterfaceMethod, MethodStatus> methodStatuses,
                                    final int characteristics, final int permits, final boolean isSafe,
                                    final Class<?> compatibleType) {
        super(sequencedSetArg, breaks, methodStatuses, characteristics, permits, isSafe, compatibleType);
        this.sequencedSet = sequencedSetArg;
    }

    /// Returns a reverse-ordered view of this set.
    ///
    /// This method can be broken using:
    /// - `REVERSED_DOES_NOT_REVERSE_COLLECTION`: returns the original set.
    /// - `REVERSED_MODIFIES_THE_COLLECTION`: actually reverses the backing collection.
    ///
    /// @return a reverse-ordered view of this set
    @Override
    public SequencedSet<E> reversed() {
        return getWithSafety(() -> {
            if (hasBreak(BreakableSequencedCollection.REVERSED_DOES_NOT_REVERSE_COLLECTION)) {
                return this;
            }
            if (hasBreak(BreakableSequencedCollection.REVERSED_MODIFIES_THE_COLLECTION)) {
                SequencedSet<E> reversed = sequencedSet.reversed();
                sequencedSet.clear();
                sequencedSet.addAll(reversed);
                return this;
            }
            // A view: this set's statuses and lock, none of its breaks (#52).
            return sharingLockOf(new BreakableSequencedSet<E>(sequencedSet.reversed(), DEFAULT_BREAKS, methodStatuses(),
                    characteristics(), permits(), false, compatibleType()), this);
        });
    }

    /// Adds an element as the first element of this set.
    ///
    /// This method can be broken using:
    /// - `ADD_FIRST_DOES_NOT_ADD_ELEMENT`: method completes but element is not added.
    /// - `ADD_FIRST_ADDS_TO_END`: element is added to the end instead.
    ///
    /// @param e the element to add
    @Override
    public void addFirst(final E e) {
        checkMethodSupport(SequencedCollectionMethods.ADD_FIRST);
        runWithSafety(() -> {
            checkArgument(e);
            if (hasBreak(BreakableSequencedCollection.ADD_FIRST_DOES_NOT_ADD_ELEMENT)) {
                return;
            }
            if (hasBreak(BreakableSequencedCollection.ADD_FIRST_ADDS_TO_END)) {
                // The backing set, not addLast, which would apply addLast's breaks and status (#27).
                sequencedSet.addLast(e);
                return;
            }
            sequencedSet.addFirst(e);
        });
    }

    /// Adds an element as the last element of this set.
    ///
    /// This method can be broken using:
    /// - `ADD_LAST_DOES_NOT_ADD_ELEMENT`: method completes but element is not added.
    /// - `ADD_LAST_ADDS_TO_FRONT`: element is added to the front instead.
    ///
    /// @param e the element to add
    @Override
    public void addLast(final E e) {
        checkMethodSupport(SequencedCollectionMethods.ADD_LAST);
        runWithSafety(() -> {
            checkArgument(e);
            if (hasBreak(BreakableSequencedCollection.ADD_LAST_DOES_NOT_ADD_ELEMENT)) {
                return;
            }
            if (hasBreak(BreakableSequencedCollection.ADD_LAST_ADDS_TO_FRONT)) {
                // The backing set, not addFirst, which would apply addFirst's breaks and status (#27).
                sequencedSet.addFirst(e);
                return;
            }
            sequencedSet.addLast(e);
        });
    }

    /// Gets the first element of this set.
    ///
    /// This method can be broken using:
    /// - `GET_FIRST_ALWAYS_THROWS`: always throws `NoSuchElementException`.
    /// - `GET_FIRST_RETURNS_NULL`: returns `null` even if elements exist.
    /// - `GET_FIRST_SKIPS_FIRST_ELEMENT`: returns the second element instead.
    ///
    /// @return the first element
    /// @throws NoSuchElementException if this set is empty (or if broken)
    @Override
    public @Nullable E getFirst() {
        checkMethodSupport(SequencedCollectionMethods.GET_FIRST);
        return getWithSafety(() -> {
            if (hasBreak(BreakableSequencedCollection.GET_FIRST_ALWAYS_THROWS)) {
                throw new NoSuchElementException();
            }
            if (sequencedSet.isEmpty()) {
                throw new NoSuchElementException();
            }
            if (hasBreak(BreakableSequencedCollection.GET_FIRST_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(BreakableSequencedCollection.GET_FIRST_SKIPS_FIRST_ELEMENT)) {
                if (sequencedSet.size() < 2) {
                    throw new NoSuchElementException();
                }
                return new ArrayList<>(sequencedSet).get(1);
            }
            return sequencedSet.getFirst();
        });
    }

    /// Gets the last element of this set.
    ///
    /// This method can be broken using:
    /// - `GET_LAST_ALWAYS_THROWS`: always throws `NoSuchElementException`.
    /// - `GET_LAST_RETURNS_NULL`: returns `null` even if elements exist.
    /// - `GET_LAST_SKIPS_LAST_ELEMENT`: returns the second-to-last element instead.
    ///
    /// @return the last element
    /// @throws NoSuchElementException if this set is empty (or if broken)
    @Override
    public @Nullable E getLast() {
        checkMethodSupport(SequencedCollectionMethods.GET_LAST);
        return getWithSafety(() -> {
            if (hasBreak(BreakableSequencedCollection.GET_LAST_ALWAYS_THROWS)) {
                throw new NoSuchElementException();
            }
            if (sequencedSet.isEmpty()) {
                throw new NoSuchElementException();
            }
            if (hasBreak(BreakableSequencedCollection.GET_LAST_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(BreakableSequencedCollection.GET_LAST_SKIPS_LAST_ELEMENT)) {
                if (sequencedSet.size() < 2) {
                    throw new NoSuchElementException();
                }
                return new ArrayList<>(sequencedSet).get(sequencedSet.size() - 2);
            }
            return sequencedSet.getLast();
        });
    }

    /// Removes and returns the first element of this set.
    ///
    /// This method can be broken using:
    /// - `REMOVE_FIRST_ALWAYS_THROWS`: always throws `NoSuchElementException`.
    /// - `REMOVE_FIRST_RETURNS_NULL`: removes the element but returns `null`.
    /// - `REMOVE_FIRST_DOES_NOT_REMOVE_ELEMENT`: returns the first element but doesn't remove it.
    ///
    /// @return the removed element
    /// @throws NoSuchElementException if this set is empty (or if broken)
    @Override
    public @Nullable E removeFirst() {
        checkMethodSupport(SequencedCollectionMethods.REMOVE_FIRST);
        return getWithSafety(() -> {
            if (hasBreak(BreakableSequencedCollection.REMOVE_FIRST_ALWAYS_THROWS)) {
                throw new NoSuchElementException();
            }
            if (sequencedSet.isEmpty()) {
                throw new NoSuchElementException();
            }
            if (hasBreak(BreakableSequencedCollection.REMOVE_FIRST_RETURNS_NULL)) {
                sequencedSet.removeFirst();
                return null;
            }
            if (hasBreak(BreakableSequencedCollection.REMOVE_FIRST_DOES_NOT_REMOVE_ELEMENT)) {
                return sequencedSet.getFirst();
            }
            return sequencedSet.removeFirst();
        });
    }

    /// Removes and returns the last element of this set.
    ///
    /// This method can be broken using:
    /// - `REMOVE_LAST_ALWAYS_THROWS`: always throws `NoSuchElementException`.
    /// - `REMOVE_LAST_RETURNS_NULL`: removes the element but returns `null`.
    /// - `REMOVE_LAST_DOES_NOT_REMOVE_ELEMENT`: returns the last element but doesn't remove it.
    ///
    /// @return the removed element
    /// @throws NoSuchElementException if this set is empty (or if broken)
    @Override
    public @Nullable E removeLast() {
        checkMethodSupport(SequencedCollectionMethods.REMOVE_LAST);
        return getWithSafety(() -> {
            if (hasBreak(BreakableSequencedCollection.REMOVE_LAST_ALWAYS_THROWS)) {
                throw new NoSuchElementException();
            }
            if (sequencedSet.isEmpty()) {
                throw new NoSuchElementException();
            }
            if (hasBreak(BreakableSequencedCollection.REMOVE_LAST_RETURNS_NULL)) {
                sequencedSet.removeLast();
                return null;
            }
            if (hasBreak(BreakableSequencedCollection.REMOVE_LAST_DOES_NOT_REMOVE_ELEMENT)) {
                return sequencedSet.getLast();
            }
            return sequencedSet.removeLast();
        });
    }

    /// **Builder for creating `BreakableSequencedSet` instances.**
    ///
    /// Provides a fluent API for configuring and constructing `BreakableSequencedSet` instances
    /// with specific backing sets, elements, and breaks.
    ///
    /// @param <E> the element type
    public static class Builder<E extends @Nullable Object>
            extends AbstractBuilder<Builder<E>, BreakableSequencedSet<E>, E> {

        /// Creates a new `Builder` with no elements.
        public Builder() {
            super();
        }

        /// Creates a new `Builder` populated with the specified elements, in their encounter order.
        /// @param elements the initial elements
        public Builder(final Collection<E> elements) {
            super(new ArrayList<>(elements));
        }

        /// Creates a new `Builder` by copying configuration from another builder.
        /// @param other the builder to copy from
        public Builder(final Builder<E> other) {
            super(other);
        }

        /// {@inheritDoc}
        @Override
        public Builder<E> self() {
            return this;
        }

        /// {@inheritDoc}
        @Override
        public Builder<E> copy() {
            return new Builder<>(this);
        }

        @Override
        public BreakableSequencedSet<E> copy(final BreakableSequencedSet<E> other) {
            return new BreakableSequencedSet<>(other);
        }

        /// {@inheritDoc}
        @Override
        public BreakableSequencedSet<E> build(final Iterable<E> iterable) {
            LinkedHashSet<E> storage = new LinkedHashSet<>(elements());
            iterable.forEach(storage::add);
            return new BreakableSequencedSet<>(storage, new HashSet<>(breaks()), new HashMap<>(methodStatuses()),
                    characteristics(), permits(), isSafe(), compatibleType());
        }
    }
}
