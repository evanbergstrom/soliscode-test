/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.breakable;

import java.io.Serial;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

import org.jspecify.annotations.Nullable;

import com.soliscode.test.InterfaceMethod;
import com.soliscode.test.MethodStatus;
import com.soliscode.test.methods.SortedMapMethods;

/// A SortedMap implementation that can be programmatically broken for testing purposes.
///
/// This class extends BreakableMap and implements the SortedMap interface, providing
/// additional break constants for testing SortedMap-specific functionality. It wraps
/// an existing SortedMap and allows specific behaviors to be "broken" through the
/// application of Break constants.
///
/// BreakableSortedMap inherits all the break capabilities from BreakableMap and adds
/// specific breaks for SortedMap methods including:
///
/// - Comparator access failures
/// - First/last key retrieval failures
/// - Sub-map creation failures (headMap, tailMap, subMap)
/// - Key ordering and boundary failures
///
/// ## SortedMap-Specific Usage Examples
///
/// ### Testing Key Boundary Issues
/// <pre>{@code
/// // Create a sorted map that always fails to find first/last keys
/// SortedMap<String, Integer> brokenMap = new BreakableSortedMap.Builder<String, Integer>()
///     .addBreak(BreakableSortedMap.FIRST_KEY_THROWS_EXCEPTION)
///     .addBreak(BreakableSortedMap.LAST_KEY_THROWS_EXCEPTION)
///     .build();
///
/// brokenMap.put("apple", 1);
/// brokenMap.put("banana", 2);
/// // These will throw NoSuchElementException due to breaks
/// try {
///     brokenMap.firstKey(); // Will throw
/// } catch (NoSuchElementException e) {
///     // Expected due to break
/// }
/// }</pre>
///
/// ### Testing Sub-Map Creation Failures
/// <pre>{@code
/// // Create a sorted map that returns empty sub-maps
/// SortedMap<Integer, String> brokenMap = new BreakableSortedMap.Builder<Integer, String>()
///     .addBreak(BreakableSortedMap.HEAD_MAP_RETURNS_EMPTY_MAP)
///     .addBreak(BreakableSortedMap.TAIL_MAP_RETURNS_EMPTY_MAP)
///     .build();
///
/// brokenMap.put(1, "one");
/// brokenMap.put(2, "two");
/// brokenMap.put(3, "three");
///
/// SortedMap<Integer, String> headMap = brokenMap.headMap(3);
/// assert headMap.isEmpty(); // Empty due to break
/// }</pre>
///
/// ### Testing Comparator Issues
/// <pre>{@code
/// // Create a sorted map that returns null comparator
/// SortedMap<String, String> brokenMap = new BreakableSortedMap.Builder<String, String>()
///     .addBreak(BreakableSortedMap.COMPARATOR_ALWAYS_RETURNS_NULL)
///     .build();
///
/// Comparator<? super String> comp = brokenMap.comparator();
/// assert comp == null; // Null due to break
/// }</pre>
///
/// @param <K> the type of keys maintained by this map
/// @param <V> the type of mapped values
/// @author evanbergstrom
/// ## Thread Safety
///
/// Built with `setSafe(true)`, the map runs each of its methods under a lock of its own, and so do its views (#52):
/// `subMap`, `headMap` and `tailMap` return maps of this map's kind over the store's views that share this map's lock,
/// as `Collections.synchronizedSortedMap`'s views synchronize on the map, with this map's method statuses and none of
/// its breaks, since a break describes a method of this map. A traversal of an iterator or spliterator is not made
/// under the lock. Built otherwise, the map and its views take no lock.
///
/// @since 1.0
/// @see BreakableMap
/// @see SortedMap
/// @see Break
// JdkObsolete: this is a breakable SortedMap (BreakableNavigableMap is the NavigableMap one). The finding is on the
// implements clause, so only the class can carry the suppression; it uses no other obsolete type.
@SuppressWarnings("JdkObsolete")
public class BreakableSortedMap<K extends @Nullable Object, V extends @Nullable Object> extends BreakableMap<K, V>
        implements SortedMap<K, V> {

    // ========== comparator() method breaks ==========

    /// Break constant that causes comparator() to always return null.
    ///
    /// When this break is applied, the comparator() method will return null regardless
    /// of whether the underlying SortedMap has a comparator. This simulates scenarios
    /// where comparator access fails or becomes unavailable.
    ///
    /// **Affected Methods:**
    /// - {@link #comparator()} - Returns null instead of actual comparator
    ///
    /// **Use Cases:**
    /// - Testing code that depends on comparator availability
    /// - Simulating comparator access failures
    /// - Testing natural ordering fallback logic
    public static final Break COMPARATOR_ALWAYS_RETURNS_NULL =
            new Break("COMPARATOR_ALWAYS_RETURNS_NULL");

    /// Break constant that causes comparator() to always return the natural comparator if the keys are comparable..
    ///
    /// When this break is applied, the comparator() method will return the natural comparator for the keys regardless
    /// of whether another comparator has been provided. This simulates scenarios where the provided comparator is
    /// being ignored.
    ///
    /// **Affected Methods:**
    /// - {@link #comparator()} - Returns natural comparator instead of provided comparator
    ///
    /// **Use Cases:**
    /// - Testing code that depends on custom comparators
    /// - Simulating comparator setting failure
    public static final Break COMPARATOR_ALWAYS_RETURNS_NATURAL_COMPARATOR =
            new Break("COMPARATOR_ALWAYS_RETURNS_NATURAL_COMPARATOR");

    /// Break constant that causes comparator() to throw ClassCastException.
    ///
    /// When this break is applied, the comparator() method will throw a ClassCastException
    /// instead of returning the actual comparator. This simulates scenarios where
    /// comparator retrieval encounters type compatibility issues.
    ///
    /// **Affected Methods:**
    /// - {@link #comparator()} - Throws ClassCastException
    ///
    /// **Use Cases:**
    /// - Testing exception handling in comparator access
    /// - Simulating type compatibility failures
    /// - Testing robustness of sorting logic
    public static final Break COMPARATOR_THROWS_EXCEPTION =
            new Break("COMPARATOR_THROWS_EXCEPTION");

    // ========== firstKey() method breaks ==========

    /// Break constant that causes firstKey() to throw NoSuchElementException even when elements exist.
    ///
    /// When this break is applied, the firstKey() method will throw NoSuchElementException
    /// regardless of whether the map contains elements. This simulates scenarios where
    /// first key retrieval fails despite the map having content.
    ///
    /// **Affected Methods:**
    /// - {@link #firstKey()} - Throws NoSuchElementException
    ///
    /// **Use Cases:**
    /// - Testing exception handling in boundary key access
    /// - Simulating key retrieval failures
    /// - Testing edge case handling in sorted collections
    public static final Break FIRST_KEY_THROWS_EXCEPTION =
            new Break("FIRST_KEY_THROWS_EXCEPTION");

    /// Break constant that causes firstKey() to return a random key instead of the actual first key.
    ///
    /// When this break is applied, the firstKey() method will return an arbitrary key from
    /// the map instead of the first key in sort order. This simulates scenarios where
    /// key ordering is corrupted or unreliable.
    ///
    /// **Affected Methods:**
    /// - {@link #firstKey()} - Returns random key instead of first
    ///
    /// **Use Cases:**
    /// - Testing ordering assumptions
    /// - Simulating corrupted sort order
    /// - Testing robustness against ordering violations
    public static final Break FIRST_KEY_RETURNS_RANDOM_KEY =
            new Break("FIRST_KEY_RETURNS_RANDOM_KEY");

    // ========== lastKey() method breaks ==========

    /// Break constant that causes lastKey() to throw NoSuchElementException even when elements exist.
    ///
    /// When this break is applied, the lastKey() method will throw NoSuchElementException
    /// regardless of whether the map contains elements. This simulates scenarios where
    /// last key retrieval fails despite the map having content.
    ///
    /// **Affected Methods:**
    /// - {@link #lastKey()} - Throws NoSuchElementException
    ///
    /// **Use Cases:**
    /// - Testing exception handling in boundary key access
    /// - Simulating key retrieval failures
    /// - Testing edge case handling in sorted collections
    public static final Break LAST_KEY_THROWS_EXCEPTION =
            new Break("LAST_KEY_THROWS_EXCEPTION");

    /// Break constant that causes lastKey() to return a random key instead of the actual last key.
    ///
    /// When this break is applied, the lastKey() method will return an arbitrary key from
    /// the map instead of the last key in sort order. This simulates scenarios where
    /// key ordering is corrupted or unreliable.
    ///
    /// **Affected Methods:**
    /// - {@link #lastKey()} - Returns random key instead of last
    ///
    /// **Use Cases:**
    /// - Testing ordering assumptions
    /// - Simulating corrupted sort order
    /// - Testing robustness against ordering violations
    public static final Break LAST_KEY_RETURNS_RANDOM_KEY =
            new Break("LAST_KEY_RETURNS_RANDOM_KEY");

    /// Break constant that causes headMap() to return an empty map regardless of input.
    ///
    /// When this break is applied, the headMap() method will return an empty SortedMap
    /// regardless of the toKey parameter or the actual content that should be included.
    /// This simulates scenarios where sub-map creation fails or returns incorrect results.
    ///
    /// **Affected Methods:**
    /// - {@link #headMap(Object)} - Returns empty map
    ///
    /// **Use Cases:**
    /// - Testing sub-map creation failures
    /// - Simulating range query failures
    /// - Testing empty result handling
    public static final Break HEAD_MAP_RETURNS_EMPTY_MAP =
            new Break("HEAD_MAP_RETURNS_EMPTY_MAP");

    /// Break constant that causes headMap() to return null instead of a SortedMap.
    ///
    /// When this break is applied, the headMap() method will return null instead of
    /// a valid SortedMap. This simulates scenarios where sub-map creation completely
    /// fails or is unavailable.
    ///
    /// **Affected Methods:**
    /// - {@link #headMap(Object)} - Returns null
    ///
    /// **Use Cases:**
    /// - Testing null result handling
    /// - Simulating complete sub-map creation failure
    /// - Testing robustness against null returns
    public static final Break HEAD_MAP_RETURNS_NULL =
            new Break("HEAD_MAP_RETURNS_NULL");

    /// Break constant that causes headMap() to throw IllegalArgumentException.
    ///
    /// When this break is applied, the headMap() method will throw IllegalArgumentException
    /// regardless of the validity of the toKey parameter. This simulates scenarios where
    /// sub-map creation encounters argument validation failures.
    ///
    /// **Affected Methods:**
    /// - {@link #headMap(Object)} - Throws IllegalArgumentException
    ///
    /// **Use Cases:**
    /// - Testing exception handling in sub-map creation
    /// - Simulating parameter validation failures
    /// - Testing argument validation robustness
    public static final Break HEAD_MAP_THROWS_EXCEPTION =
            new Break("HEAD_MAP_THROWS_EXCEPTION");

    /// Break constant that causes tailMap() to return an empty map regardless of input.
    ///
    /// When this break is applied, the tailMap() method will return an empty SortedMap
    /// regardless of the fromKey parameter or the actual content that should be included.
    /// This simulates scenarios where sub-map creation fails or returns incorrect results.
    ///
    /// **Affected Methods:**
    /// - {@link #tailMap(Object)} - Returns empty map
    ///
    /// **Use Cases:**
    /// - Testing sub-map creation failures
    /// - Simulating range query failures
    /// - Testing empty result handling
    public static final Break TAIL_MAP_RETURNS_EMPTY_MAP =
            new Break("TAIL_MAP_RETURNS_EMPTY_MAP");

    /// Break constant that causes tailMap() to return null instead of a SortedMap.
    ///
    /// When this break is applied, the tailMap() method will return null instead of
    /// a valid SortedMap. This simulates scenarios where sub-map creation completely
    /// fails or is unavailable.
    ///
    /// **Affected Methods:**
    /// - {@link #tailMap(Object)} - Returns null
    ///
    /// **Use Cases:**
    /// - Testing null result handling
    /// - Simulating complete sub-map creation failure
    /// - Testing robustness against null returns
    public static final Break TAIL_MAP_RETURNS_NULL =
            new Break("TAIL_MAP_RETURNS_NULL");

    /// Break constant that causes tailMap() to throw IllegalArgumentException.
    ///
    /// When this break is applied, the tailMap() method will throw IllegalArgumentException
    /// regardless of the validity of the fromKey parameter. This simulates scenarios where
    /// sub-map creation encounters argument validation failures.
    ///
    /// **Affected Methods:**
    /// - {@link #tailMap(Object)} - Throws IllegalArgumentException
    ///
    /// **Use Cases:**
    /// - Testing exception handling in sub-map creation
    /// - Simulating parameter validation failures
    /// - Testing argument validation robustness
    public static final Break TAIL_MAP_THROWS_EXCEPTION =
            new Break("TAIL_MAP_THROWS_EXCEPTION");

    /// Break constant that causes subMap() to return an empty map regardless of input.
    ///
    /// When this break is applied, the subMap() method will return an empty SortedMap
    /// regardless of the fromKey and toKey parameters or the actual content that should
    /// be included. This simulates scenarios where range-based sub-map creation fails.
    ///
    /// **Affected Methods:**
    /// - {@link #subMap(Object, Object)} - Returns empty map
    ///
    /// **Use Cases:**
    /// - Testing range query failures
    /// - Simulating sub-map creation failures
    /// - Testing empty result handling in range operations
    public static final Break SUB_MAP_RETURNS_EMPTY_MAP =
            new Break("SUB_MAP_RETURNS_EMPTY_MAP");

    /// Break constant that causes subMap() to return null instead of a SortedMap.
    ///
    /// When this break is applied, the subMap() method will return null instead of
    /// a valid SortedMap. This simulates scenarios where range-based sub-map creation
    /// completely fails or is unavailable.
    ///
    /// **Affected Methods:**
    /// - {@link #subMap(Object, Object)} - Returns null
    ///
    /// **Use Cases:**
    /// - Testing null result handling
    /// - Simulating complete range query failure
    /// - Testing robustness against null returns
    public static final Break SUB_MAP_RETURNS_NULL =
            new Break("SUB_MAP_RETURNS_NULL");

    /// Break constant that causes subMap() to throw IllegalArgumentException.
    ///
    /// When this break is applied, the subMap() method will throw IllegalArgumentException
    /// regardless of the validity of the fromKey and toKey parameters. This simulates
    /// scenarios where range validation fails or parameters are rejected.
    ///
    /// **Affected Methods:**
    /// - {@link #subMap(Object, Object)} - Throws IllegalArgumentException
    ///
    /// **Use Cases:**
    /// - Testing exception handling in range operations
    /// - Simulating parameter validation failures
    /// - Testing argument validation robustness
    public static final Break SUB_MAP_THROWS_EXCEPTION =
            new Break("SUB_MAP_THROWS_EXCEPTION");

    /// Serial version UID for serialization compatibility.
    @Serial
    private static final long serialVersionUID = 1L;

    // ========== Constructors ==========

    /// Creates a BreakableSortedMap with no breaks applied using TreeMap as the underlying implementation.
    ///
    /// This constructor creates an empty sorted map that behaves normally until breaks are applied.
    /// The map uses natural ordering of keys (keys must implement Comparable) and permits null
    /// keys and values by default.
    ///
    /// **Default Configuration:**
    /// - Empty TreeMap as underlying implementation
    /// - Natural key ordering (Comparable-based)
    /// - Permits null keys: true
    /// - Permits null values: true
    /// - No breaks applied
    ///
    /// **Usage:**
    /// ```java
    /// BreakableSortedMap<String, Integer> map = new BreakableSortedMap<>();
    /// map.put("apple", 1);
    /// map.put("banana", 2);
    /// ```
    @SuppressWarnings("SortedCollectionWithNonComparableKeys")
    public BreakableSortedMap() {
        this(new TreeMap<>(), DEFAULT_BREAKS, DEFAULT_METHOD_STATUSES, DEFAULT_PERMITS, DEFAULT_SAFETY);
    }

    /// Creates a BreakableSortedMap by copying another BreakableSortedMap.
    ///
    /// This constructor copies the source map's entries into a new `TreeMap` with its comparator, and copies its
    /// break configuration and policies. The resulting map is functionally identical but independent for future
    /// modifications.
    ///
    /// **Copy Behavior:**
    /// - The entries are copied, not shared: changes to one map do not reach the other (keys and values are not
    ///   cloned)
    /// - Break configuration is copied
    /// - Null policies are copied
    /// - Independent modification after creation
    ///
    /// **Usage:**
    /// ```java
    /// BreakableSortedMap<String, Integer> original = new BreakableSortedMap<>();
    /// original.addBreak(FIRST_KEY_THROWS_EXCEPTION);
    /// BreakableSortedMap<String, Integer> copy = new BreakableSortedMap<>(original);
    /// // copy has same data and breaks but is independent
    /// ```
    ///
    /// @param other the BreakableSortedMap to copy; must not be null
    /// @throws NullPointerException if other is null
    public BreakableSortedMap(final BreakableSortedMap<K, V> other) {
        this(new TreeMap<>(other.sortedStore()), new HashSet<>(other.breaks()), new HashMap<>(other.methodStatuses()),
                other.permits(), other.isSafe());
    }

    /// Creates a BreakableSortedMap wrapping an existing SortedMap with specified breaks and policies.
    ///
    /// This constructor creates a BreakableSortedMap that wraps the provided SortedMap and applies
    /// the specified breaks and null handling policies. The underlying map is used directly
    /// (not copied), so modifications through the BreakableSortedMap will affect the original.
    ///
    /// **Construction Behavior:**
    /// - Wraps the provided SortedMap directly
    /// - Applies all specified breaks immediately
    /// - Enforces null policies on construction if existing data violates them
    /// - Validates null policy compliance
    ///
    /// **Usage:**
    /// ```java
    /// TreeMap<String, Integer> existingMap = new TreeMap<>();
    /// existingMap.put("apple", 1);
    /// Set<Break> breaks = Set.of(FIRST_KEY_THROWS_EXCEPTION);
    /// BreakableSortedMap<String, Integer> wrapped = new BreakableSortedMap<>(
    ///     existingMap, breaks, true, true);
    /// ```
    ///
    /// @param sortedMapArg the SortedMap to wrap; must not be null
    /// @param breaks the set of breaks to apply to the wrapped collection, copied
    /// @param methodStatuses the initial method statuses configuration
    /// @param permits the initial permits configuration for the collection
    /// @param isSafe whether the wrapped collection should be thread-safe
    /// @throws NullPointerException if sortedMap, breaks, or methodStatuses is null, or if existing data
    ///                              violates the specified null policies
    public BreakableSortedMap(final SortedMap<K, V> sortedMapArg,
                              final Set<Break> breaks,
                              final Map<InterfaceMethod, MethodStatus> methodStatuses,
                              final int permits,
                              final boolean isSafe) {
        super(sortedMapArg, breaks, methodStatuses, permits, isSafe);
    }

    /// Returns a copy of a store, for [#clone()]: a `TreeMap` with the store's comparator, so that a clone is sorted
    /// as the original is.
    ///
    /// @param storeArg the store to copy
    /// @return a new store holding the same mappings, in the same order
    /// @since 0.1.2
    @Override
    protected Map<K, V> copyOfStore(final Map<K, V> storeArg) {
        return new TreeMap<>((SortedMap<K, V>) storeArg);
    }

    /// Returns the store as the sorted map it is.
    ///
    /// @return the store
    private SortedMap<K, V> sortedStore() {
        return (SortedMap<K, V>) store();
    }

    // ========== SortedMap Interface Methods ==========

    /// {@inheritDoc}
    ///
    /// Returns the comparator used to order the keys in this map, or null if this map uses
    /// the natural ordering of its keys. The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #COMPARATOR_ALWAYS_RETURNS_NULL} - Returns null regardless of actual comparator
    /// - {@link #COMPARATOR_THROWS_EXCEPTION} - Throws ClassCastException
    /// - {@link #COMPARATOR_ALWAYS_RETURNS_NATURAL_COMPARATOR} - Always return s natural comparator
    ///
    /// **Normal Behavior:**
    /// When no breaks are applied, this method delegates to the underlying SortedMap's
    /// comparator() method and returns the actual comparator being used for key ordering.
    ///
    /// **Break Behavior:**
    /// - **COMPARATOR_ALWAYS_RETURNS_NULL**: Returns null even if the underlying map has a comparator
    /// - **COMPARATOR_THROWS_EXCEPTION**: Throws ClassCastException instead of returning comparator
    /// - **COMPARATOR_ALWAYS_RETURNS_NATURAL_COMPARATOR**: Returns the natural comparator if the map has at least one
    ///   key.
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - May throw ClassCastException due to COMPARATOR_THROWS_EXCEPTION break
    ///
    /// @return the comparator used to order the keys in this map, or null if this map uses
    ///         the natural ordering of its keys
    /// @throws UnsupportedOperationException if this method is not supported
    /// @throws ClassCastException if the COMPARATOR_THROWS_EXCEPTION break is applied
    @SuppressWarnings("unchecked")
    @Override
    public @Nullable Comparator<? super K> comparator() {
        return getWithSafety(() -> {
            if (!supportsMethod(SortedMapMethods.COMPARATOR)) {
                throw new UnsupportedOperationException("comparator() method is not supported");
            }
            if (hasBreak(COMPARATOR_ALWAYS_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(COMPARATOR_THROWS_EXCEPTION)) {
                throw new ClassCastException("Comparator access failed due to break");
            }
            if (hasBreak(COMPARATOR_ALWAYS_RETURNS_NATURAL_COMPARATOR) && !sortedStore().isEmpty()) {
                K key = sortedStore().firstKey();
                if (key instanceof Comparable<?>) {
                    // unchecked cast
                    return (Comparator<? super K>) Comparator.naturalOrder();
                }
            }
            return sortedStore().comparator();

        });
    }

    /// {@inheritDoc}
    ///
    /// Returns the first (lowest) key currently in this map. The behavior can be modified
    /// by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #FIRST_KEY_THROWS_EXCEPTION} - Throws NoSuchElementException even when elements exist
    /// - {@link #FIRST_KEY_RETURNS_RANDOM_KEY} - Returns arbitrary key instead of first
    ///
    /// **Normal Behavior:**
    /// When no breaks are applied, this method delegates to the underlying SortedMap's
    /// firstKey() method and returns the first key according to the map's ordering.
    ///
    /// **Break Behavior:**
    /// - **FIRST_KEY_THROWS_EXCEPTION**: Always throws NoSuchElementException
    /// - **FIRST_KEY_RETURNS_RANDOM_KEY**: Returns a random key from the map instead of the first
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - Throws NoSuchElementException if the map is empty or due to FIRST_KEY_THROWS_EXCEPTION break
    ///
    /// @return the first (lowest) key currently in this map
    /// @throws UnsupportedOperationException if this method is not supported
    /// @throws NoSuchElementException if this map is empty or due to break
    @Override
    public K firstKey() {
        return getWithSafety(() -> {
            if (!supportsMethod(SortedMapMethods.FIRST_KEY)) {
                throw new UnsupportedOperationException("firstKey() method is not supported");
            }

            if (hasBreak(FIRST_KEY_THROWS_EXCEPTION)) {
                throw new NoSuchElementException("First key access failed due to break");
            }

            if (hasBreak(FIRST_KEY_RETURNS_RANDOM_KEY) && sortedStore().size() > 1) {
                // Return another key than the first: the last.
                return sortedStore().lastKey();
            }

            return sortedStore().firstKey();
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns the last (highest) key currently in this map. The behavior can be modified
    /// by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #LAST_KEY_THROWS_EXCEPTION} - Throws NoSuchElementException even when elements exist
    /// - {@link #LAST_KEY_RETURNS_RANDOM_KEY} - Returns arbitrary key instead of last
    ///
    /// **Normal Behavior:**
    /// When no breaks are applied, this method delegates to the underlying SortedMap's
    /// lastKey() method and returns the last key according to the map's ordering.
    ///
    /// **Break Behavior:**
    /// - **LAST_KEY_THROWS_EXCEPTION**: Always throws NoSuchElementException
    /// - **LAST_KEY_RETURNS_RANDOM_KEY**: Returns a random key from the map instead of the last
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - Throws NoSuchElementException if the map is empty or due to LAST_KEY_THROWS_EXCEPTION break
    ///
    /// @return the last (highest) key currently in this map
    /// @throws UnsupportedOperationException if this method is not supported
    /// @throws NoSuchElementException if this map is empty or due to break
    @Override
    public K lastKey() {
        return getWithSafety(() -> {
            if (!supportsMethod(SortedMapMethods.LAST_KEY)) {
                throw new UnsupportedOperationException("lastKey() method is not supported");
            }

            if (hasBreak(LAST_KEY_THROWS_EXCEPTION)) {
                throw new NoSuchElementException("Last key access failed due to break");
            }

            if (hasBreak(LAST_KEY_RETURNS_RANDOM_KEY) && !sortedStore().isEmpty()) {
                // Return an arbitrary key instead of the last
                return sortedStore().keySet().iterator().next();
            }

            return sortedStore().lastKey();
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns a view of the portion of this map whose keys are strictly less than toKey.
    /// The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #HEAD_MAP_RETURNS_EMPTY_MAP} - Returns empty map regardless of content
    /// - {@link #HEAD_MAP_RETURNS_NULL} - Returns null instead of SortedMap
    /// - {@link #HEAD_MAP_THROWS_EXCEPTION} - Throws IllegalArgumentException
    ///
    /// **Normal Behavior:**
    /// When no breaks are applied, this method delegates to the underlying SortedMap's
    /// headMap() method and returns a view of the portion with keys less than toKey.
    ///
    /// **Break Behavior:**
    /// - **HEAD_MAP_RETURNS_EMPTY_MAP**: Returns an empty TreeMap
    /// - **HEAD_MAP_RETURNS_NULL**: Returns null
    /// - **HEAD_MAP_THROWS_EXCEPTION**: Throws IllegalArgumentException
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - Throws IllegalArgumentException due to HEAD_MAP_THROWS_EXCEPTION break
    /// - May throw ClassCastException, NullPointerException, or IllegalArgumentException
    ///   from the underlying implementation
    ///
    /// @param toKey high endpoint (exclusive) of the keys in the returned map
    /// @return a view of the portion of this map whose keys are strictly less than toKey
    /// @throws UnsupportedOperationException if this method is not supported
    /// @throws IllegalArgumentException due to break or if toKey is not compatible with this map's comparator
    /// @throws ClassCastException if toKey is not compatible with this map's comparator
    /// @throws NullPointerException if toKey is null and this map does not permit null keys
    @Override
    public @Nullable SortedMap<K, V> headMap(final K toKey) {
        return getWithSafety(() -> {
            if (!supportsMethod(SortedMapMethods.HEAD_MAP)) {
                throw new UnsupportedOperationException("headMap() method is not supported");
            }

            if (hasBreak(HEAD_MAP_RETURNS_EMPTY_MAP)) {
                //noinspection SortedCollectionWithNonComparableKeys
                return new TreeMap<>();
            }

            if (hasBreak(HEAD_MAP_RETURNS_NULL)) {
                return null;
            }

            if (hasBreak(HEAD_MAP_THROWS_EXCEPTION)) {
                throw new IllegalArgumentException("HeadMap creation failed due to break");
            }

            return view(sortedStore().headMap(toKey));
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns a view of the portion of this map whose keys are greater than or equal to fromKey.
    /// The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #TAIL_MAP_RETURNS_EMPTY_MAP} - Returns empty map regardless of content
    /// - {@link #TAIL_MAP_RETURNS_NULL} - Returns null instead of SortedMap
    /// - {@link #TAIL_MAP_THROWS_EXCEPTION} - Throws IllegalArgumentException
    ///
    /// **Normal Behavior:**
    /// When no breaks are applied, this method delegates to the underlying SortedMap's
    /// tailMap() method and returns a view of the portion with keys greater than or equal to fromKey.
    ///
    /// **Break Behavior:**
    /// - **TAIL_MAP_RETURNS_EMPTY_MAP**: Returns an empty TreeMap
    /// - **TAIL_MAP_RETURNS_NULL**: Returns null
    /// - **TAIL_MAP_THROWS_EXCEPTION**: Throws IllegalArgumentException
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - Throws IllegalArgumentException due to TAIL_MAP_THROWS_EXCEPTION break
    /// - May throw ClassCastException, NullPointerException, or IllegalArgumentException
    ///   from the underlying implementation
    ///
    /// @param fromKey low endpoint (inclusive) of the keys in the returned map
    /// @return a view of the portion of this map whose keys are greater than or equal to fromKey
    /// @throws UnsupportedOperationException if this method is not supported
    /// @throws IllegalArgumentException due to break or if fromKey is not compatible with this map's comparator
    /// @throws ClassCastException if fromKey is not compatible with this map's comparator
    /// @throws NullPointerException if fromKey is null and this map does not permit null keys
    @Override
    public @Nullable SortedMap<K, V> tailMap(final K fromKey) {
        return getWithSafety(() -> {
            if (!supportsMethod(SortedMapMethods.TAIL_MAP)) {
                throw new UnsupportedOperationException("tailMap() method is not supported");
            }

            if (hasBreak(TAIL_MAP_RETURNS_EMPTY_MAP)) {
                //noinspection SortedCollectionWithNonComparableKeys
                return new TreeMap<>();
            }

            if (hasBreak(TAIL_MAP_RETURNS_NULL)) {
                return null;
            }

            if (hasBreak(TAIL_MAP_THROWS_EXCEPTION)) {
                throw new IllegalArgumentException("TailMap creation failed due to break");
            }

            return view(sortedStore().tailMap(fromKey));
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns a view of the portion of this map whose keys range from fromKey (inclusive)
    /// to toKey (exclusive). The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #SUB_MAP_RETURNS_EMPTY_MAP} - Returns empty map regardless of content
    /// - {@link #SUB_MAP_RETURNS_NULL} - Returns null instead of SortedMap
    /// - {@link #SUB_MAP_THROWS_EXCEPTION} - Throws IllegalArgumentException
    ///
    /// **Normal Behavior:**
    /// When no breaks are applied, this method delegates to the underlying SortedMap's
    /// subMap() method and returns a view of the portion with keys in the specified range.
    ///
    /// **Break Behavior:**
    /// - **SUB_MAP_RETURNS_EMPTY_MAP**: Returns an empty TreeMap
    /// - **SUB_MAP_RETURNS_NULL**: Returns null
    /// - **SUB_MAP_THROWS_EXCEPTION**: Throws IllegalArgumentException
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - Throws IllegalArgumentException due to SUB_MAP_THROWS_EXCEPTION break or if
    ///   fromKey is greater than toKey
    /// - May throw ClassCastException or NullPointerException from the underlying implementation
    ///
    /// @param fromKey low endpoint (inclusive) of the keys in the returned map
    /// @param toKey high endpoint (exclusive) of the keys in the returned map
    /// @return a view of the portion of this map whose keys range from fromKey (inclusive)
    ///         to toKey (exclusive)
    /// @throws UnsupportedOperationException if this method is not supported
    /// @throws IllegalArgumentException due to break, if fromKey is greater than toKey, or
    ///         if the keys are not compatible with this map's comparator
    /// @throws ClassCastException if fromKey or toKey is not compatible with this map's comparator
    /// @throws NullPointerException if fromKey or toKey is null and this map does not permit null keys
    @Override
    public @Nullable SortedMap<K, V> subMap(final K fromKey, final K toKey) {
        return getWithSafety(() -> {
            if (!supportsMethod(SortedMapMethods.SUB_MAP)) {
                throw new UnsupportedOperationException("subMap() method is not supported");
            }

            if (hasBreak(SUB_MAP_RETURNS_EMPTY_MAP)) {
                //noinspection SortedCollectionWithNonComparableKeys
                return new TreeMap<>();
            }

            if (hasBreak(SUB_MAP_RETURNS_NULL)) {
                return null;
            }

            if (hasBreak(SUB_MAP_THROWS_EXCEPTION)) {
                throw new IllegalArgumentException("SubMap creation failed due to break");
            }

            return view(sortedStore().subMap(fromKey, toKey));
        });
    }

    /// Returns a view of this map over a view of its store: a map of this map's kind, with its method statuses and
    /// permits and none of its breaks, since a break describes a method of this map, that shares its lock, as
    /// `Collections.synchronizedSortedMap` synchronizes a view on the map's lock (#52).
    ///
    /// @param view the store's view
    /// @return the view
    SortedMap<K, V> view(final SortedMap<K, V> view) {
        return sharingLockOf(
                new BreakableSortedMap<K, V>(view, DEFAULT_BREAKS, methodStatuses(), permits(), false), this);
    }

    // ========== Builder Pattern ==========

    /// Abstract base builder for creating BreakableSortedMap and its subclasses.
    ///
    /// This class provides common builder functionality for sorted maps, including
    /// comparator configuration and map initialization.
    ///
    /// @param <B> the type of the builder subclass
    /// @param <M> the type of BreakableSortedMap being built
    /// @param <K> the type of keys
    /// @param <V> the type of values
    public abstract static class AbstractBuilder<B extends AbstractBuilder<B, M, K, V>,
            M extends BreakableSortedMap<K, V>, K extends @Nullable Object, V extends @Nullable Object>
            extends BreakableMap.AbstractBuilder<B, M, K, V> {

        /// The currently configured comparator, or null for natural ordering.
        private @Nullable Comparator<K> comparator;

        /// Creates a new AbstractBuilder with default configuration.
        public AbstractBuilder() {
            super();
        }

        /// Creates a new AbstractBuilder pre-populated with elements.
        ///
        /// @param map the map containing the elements
        /// @throws NullPointerException if map is null
        public AbstractBuilder(final Map<K, V> map) {
            super(map);
        }

        /// Creates a new AbstractBuilder by copying another builder.
        ///
        /// @param other the builder to copy
        /// @throws NullPointerException if other is null
        public AbstractBuilder(final AbstractBuilder<B, M, K, V> other) {
            super(other);
            this.comparator = other.comparator;
        }

        /// Sets the comparator to be used by the built map.
        ///
        /// @param newComparator the comparator to use, or null for natural ordering, as for
        ///        [java.util.TreeMap#TreeMap(Comparator)]
        /// @return this builder
        public B setComparator(final @Nullable Comparator<K> newComparator) {
            this.comparator = newComparator;
            return self();
        }

        /// Returns the currently configured comparator.
        ///
        /// @return the comparator, or null for natural ordering
        public @Nullable Comparator<K> comparator() {
            return comparator;
        }

        /// Returns a new tree map, ordered by the builder's comparator, that holds the builder's entries and then
        /// `entries`.
        ///
        /// @param entries the entries to add after the builder's own
        /// @return a new tree map
        protected NavigableMap<K, V> newTreeMap(final Map<K, V> entries) {
            NavigableMap<K, V> map = new TreeMap<>(comparator);
            map.putAll(elements());
            map.putAll(entries);
            return map;
        }
    }

    /// Builder for creating BreakableSortedMap instances with custom configuration.
    ///
    /// The Builder pattern allows for fluent, readable construction of BreakableSortedMap instances
    /// with specific breaks, null policies, and method support configuration. This approach
    /// provides better readability and flexibility compared to constructors with many parameters.
    ///
    /// ## Builder Capabilities
    ///
    /// ### Break Configuration
    /// <pre>{@code
    /// BreakableSortedMap<String, Integer> map = new BreakableSortedMap.Builder<String, Integer>()
    ///     .addBreak(FIRST_KEY_THROWS_EXCEPTION)
    ///     .addBreak(HEAD_MAP_RETURNS_EMPTY_MAP)
    ///     .build();
    /// }</pre>
    ///
    /// ### Null Policy Configuration
    /// <pre>{@code
    /// BreakableSortedMap<String, Integer> map = new BreakableSortedMap.Builder<String, Integer>()
    ///     .doesNotPermitNullKeys()
    ///     .doesNotPermitNullValues()
    ///     .build();
    /// }</pre>
    ///
    /// ### Method Support Configuration
    /// <pre>{@code
    /// BreakableSortedMap<String, Integer> map = new BreakableSortedMap.Builder<String, Integer>()
    ///     .doesNotSupport(MapMethods.FirstKey)
    ///     .doesNotSupport(MapMethods.LastKey)
    ///     .build();
    /// }</pre>
    ///
    /// ### Pre-populated Map
    /// <pre>{@code
    /// TreeMap<String, Integer> existingData = new TreeMap<>();
    /// existingData.put("apple", 1);
    /// existingData.put("banana", 2);
    ///
    /// BreakableSortedMap<String, Integer> map = new BreakableSortedMap.Builder<>(existingData)
    ///     .addBreak(LAST_KEY_THROWS_EXCEPTION)
    ///     .build();
    /// }</pre>
    ///
    /// ### Builder Reuse and Copying
    /// <pre>{@code
    /// BreakableSortedMap.Builder<String, Integer> template =
    ///     new BreakableSortedMap.Builder<String, Integer>()
    ///         .doesNotPermitNullKeys()
    ///         .addBreak(COMPARATOR_ALWAYS_RETURNS_NULL);
    ///
    /// BreakableSortedMap<String, Integer> map1 = template.copy()
    ///     .addBreak(FIRST_KEY_THROWS_EXCEPTION)
    ///     .build();
    ///
    /// BreakableSortedMap<String, Integer> map2 = template.copy()
    ///     .addBreak(LAST_KEY_THROWS_EXCEPTION)
    ///     .build();
    /// }</pre>
    ///
    /// @param <K> the type of keys maintained by maps built by this builder
    /// @param <V> the type of mapped values in maps built by this builder
    /// @author evanbergstrom
    /// @since 1.0
    /// @see BreakableSortedMap
    /// @see Break
    /// @see SortedMapMethods
    public static class Builder<K extends @Nullable Object,
            V extends @Nullable Object> extends AbstractBuilder<Builder<K, V>, BreakableSortedMap<K, V>, K, V> {

        /// Creates a new Builder with default configuration.
        ///
        /// **Default Configuration:**
        /// - Empty TreeMap as underlying implementation
        /// - Natural key ordering (Comparable-based)
        /// - Permits null keys: true
        /// - Permits null values: true
        /// - All methods supported
        /// - No breaks applied
        ///
        /// **Usage:**
        /// ```java
        /// BreakableSortedMap<String, Integer> map = new BreakableSortedMap.Builder<String, Integer>()
        ///     .addBreak(FIRST_KEY_THROWS_EXCEPTION)
        ///     .build();
        /// ```
        public Builder() {
            super();
        }

        /// Creates a new Builder that will wrap the specified SortedMap.
        ///
        /// The provided SortedMap will be wrapped directly (not copied), so modifications
        /// through the resulting BreakableSortedMap will affect the original map.
        ///
        /// **Configuration:**
        /// - Uses provided SortedMap as underlying implementation
        /// - Inherits comparator from provided map
        /// - Permits null keys: true (default)
        /// - Permits null values: true (default)
        /// - All methods supported (default)
        /// - No breaks applied (default)
        ///
        /// **Usage:**
        /// ```java
        /// TreeMap<String, Integer> existingMap = new TreeMap<>();
        /// existingMap.put("apple", 1);
        /// BreakableSortedMap<String, Integer> map = new BreakableSortedMap.Builder<>(existingMap)
        ///     .addBreak(LAST_KEY_THROWS_EXCEPTION)
        ///     .build();
        /// ```
        ///
        /// @param elements the map containing the elements
        /// @throws NullPointerException if sortedMap is null
        public Builder(final Map<K, V> elements) {
            super(elements);
        }

        /// Creates a new Builder by copying the configuration from another builder.
        ///
        /// This constructor is primarily used by the {@link #copy()} method to create
        /// an independent builder instance with the same configuration.
        ///
        /// @param other the builder to copy configuration from; must not be null
        /// @throws NullPointerException if other is null
        public Builder(final Builder<K, V> other) {
            super(other);
        }

        /// Returns this builder instance for method chaining.
        ///
        /// This method is used by the abstract base builder to return the correct
        /// builder type for fluent method chaining.
        ///
        /// @return this builder instance
        @Override
        public Builder<K, V> self() {
            return this;
        }

        /// Creates a copy of this Builder with identical configuration.
        ///
        /// The copied Builder is completely independent and can be modified without
        /// affecting the original. This enables template-based construction patterns
        /// where a base configuration is established and then specialized.
        ///
        /// **Copy Behavior:**
        /// - All break configuration is copied
        /// - All method support configuration is copied
        /// - Null policy configuration is copied
        /// - Underlying SortedMap reference is copied (shared)
        /// - Independent modification after copying
        ///
        /// **Usage:**
        /// ```java
        /// BreakableSortedMap.Builder<String, Integer> template =
        ///     new BreakableSortedMap.Builder<String, Integer>()
        ///         .doesNotPermitNullKeys();
        ///
        /// BreakableSortedMap.Builder<String, Integer> specialized = template.copy()
        ///     .addBreak(FIRST_KEY_THROWS_EXCEPTION);
        /// ```
        ///
        /// @return a new Builder instance with identical configuration
        @Override
        public Builder<K, V> copy() {
            return new Builder<>(this);
        }

        @Override
        public BreakableSortedMap<K, V> copy(final BreakableSortedMap<K, V> other) {
            return new BreakableSortedMap<>(other);
        }

        /// Builds the BreakableSortedMap with the configured settings.
        ///
        /// This method creates the final BreakableSortedMap instance using all the configuration
        /// that has been applied to this Builder. The Builder can be reused after calling
        /// build() to create additional instances with the same configuration.
        ///
        /// **Build Process:**
        /// 1. Validates null policy compliance with existing data
        /// 2. Creates BreakableSortedMap with configured SortedMap
        /// 3. Applies all configured breaks
        /// 4. Sets null handling policies
        /// 5. Configures method support
        ///
        /// **Exception Handling:**
        /// - Throws NullPointerException if existing data violates null policies
        ///
        /// **Usage:**
        /// ```java
        /// BreakableSortedMap<String, Integer> map = new BreakableSortedMap.Builder<String, Integer>()
        ///     .addBreak(FIRST_KEY_THROWS_EXCEPTION)
        ///     .doesNotPermitNullKeys()
        ///     .build();
        /// ```
        ///
        /// @return a new BreakableSortedMap configured according to this Builder's settings
        /// @throws NullPointerException if existing data in the underlying map violates
        ///                              the configured null policies
        @Override
        public BreakableSortedMap<K, V> build(final Map<K, V> entries) {
            return new BreakableSortedMap<>(newTreeMap(entries), new HashSet<>(breaks()),
                    new HashMap<>(methodStatuses()), permits(), isSafe());
        }
    }

    // ========== Static Factory Methods ==========

    /// Creates a BreakableSortedMap wrapping the specified SortedMap with the given breaks.
    ///
    /// This static factory method provides a convenient way to create a BreakableSortedMap
    /// that wraps an existing SortedMap with specific breaks applied. The created map
    /// uses permissive null policies by default.
    ///
    /// **Factory Behavior:**
    /// - Wraps the provided SortedMap directly (not copied)
    /// - Applies all specified breaks immediately
    /// - Uses permissive null policies (permits both null keys and values)
    /// - All methods are supported by default
    ///
    /// **Usage:**
    /// ```java
    /// TreeMap<String, Integer> existingMap = new TreeMap<>();
    /// existingMap.put("apple", 1);
    /// existingMap.put("banana", 2);
    ///
    /// Set<Break> breaks = Set.of(
    ///     FIRST_KEY_THROWS_EXCEPTION,
    ///     HEAD_MAP_RETURNS_EMPTY_MAP
    /// );
    ///
    /// BreakableSortedMap<String, Integer> wrapped = BreakableSortedMap.wrap(existingMap, breaks);
    /// ```
    ///
    /// @param <K> the type of keys maintained by the map
    /// @param <V> the type of mapped values
    /// @param sortedMap the SortedMap to wrap; must not be null
    /// @param breaks the collection of breaks to apply, copied; must not be null
    /// @return a new BreakableSortedMap wrapping the specified SortedMap with the given breaks
    /// @throws NullPointerException if sortedMap or breaks is null
    public static <K extends @Nullable Object, V extends @Nullable Object> BreakableSortedMap<K, V> wrap(
            final SortedMap<K, V> sortedMap,
            final Set<Break> breaks) {
        return new BreakableSortedMap<>(sortedMap, breaks, DEFAULT_METHOD_STATUSES, DEFAULT_PERMITS, DEFAULT_SAFETY);
    }

    /// Creates a BreakableSortedMap wrapping the specified SortedMap with the given breaks and policies.
    ///
    /// This static factory method provides complete control over the BreakableSortedMap creation,
    /// allowing specification of both breaks and null handling policies. This is useful when
    /// you need precise control over the map's behavior.
    ///
    /// **Factory Behavior:**
    /// - Wraps the provided SortedMap directly (not copied)
    /// - Applies all specified breaks immediately
    /// - Enforces specified null policies
    /// - Validates existing data against null policies
    /// - All methods are supported by default
    ///
    /// **Usage:**
    /// ```java
    /// TreeMap<String, Integer> existingMap = new TreeMap<>();
    /// existingMap.put("apple", 1);
    /// Set<Break> breaks = Set.of(LAST_KEY_THROWS_EXCEPTION);
    ///
    /// BreakableSortedMap<String, Integer> wrapped = BreakableSortedMap.wrap(
    ///     existingMap, breaks, false, false); // Strict null policies
    /// ```
    ///
    /// @param <K> the type of keys maintained by the map
    /// @param <V> the type of mapped values
    /// @param sortedMap the SortedMap to wrap; must not be null
    /// @param breaks the collection of breaks to apply, copied; must not be null
    /// @param permits the initial permits configuration for the collection
    /// @return a new BreakableSortedMap wrapping the specified SortedMap with the given
    ///         breaks and policies
    /// @throws NullPointerException if sortedMap or breaks is null, or if existing data
    ///                              violates the specified null policies
    public static <K extends @Nullable Object, V extends @Nullable Object> BreakableSortedMap<K, V> wrap(
            final SortedMap<K, V> sortedMap,
            final Set<Break> breaks,
            final int permits) {
        return new BreakableSortedMap<>(sortedMap, breaks, DEFAULT_METHOD_STATUSES, permits,
                DEFAULT_SAFETY);
    }
}
