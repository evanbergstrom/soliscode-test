/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.breakable;

import java.io.Serial;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

import org.jspecify.annotations.Nullable;

import com.soliscode.test.InterfaceMethod;
import com.soliscode.test.MethodStatus;
import com.soliscode.test.methods.NavigableMapMethods;

/// A NavigableMap implementation that can be programmatically broken for testing purposes.
///
/// This class extends BreakableSortedMap and implements the NavigableMap interface, providing
/// additional break constants for testing NavigableMap-specific functionality. It wraps
/// an existing NavigableMap and allows specific behaviors to be "broken" through the
/// Break mechanism.
///
/// ## Overview
///
/// BreakableNavigableMap provides comprehensive testing capabilities for code that works with
/// NavigableMap implementations. It supports all standard NavigableMap operations while enabling
/// controlled behavioral modifications through break constants. This is particularly useful for:
///
/// - **Testing NavigableMap Contract Compliance**: Verifying that code correctly handles NavigableMap operations
/// - **Error Condition Simulation**: Testing how code responds to navigation failures and edge cases
/// - **Boundary Testing**: Ensuring proper handling of map boundaries and navigation limits
/// - **Performance Testing**: Simulating slow or failing navigation operations
/// - **Robustness Testing**: Verifying code resilience against unexpected NavigableMap behaviors
///
/// ## NavigableMap-Specific Break Constants
///
/// This class provides break constants for all NavigableMap-specific methods:
///
/// ### Navigation Breaks
/// - **LOWER_ENTRY_***: Control lowerEntry() behavior - returns null, throws exceptions, or returns the first
///   entry (`LOWER_ENTRY_RETURNS_RANDOM_ENTRY`, which despite its name is not random)
/// - **LOWER_KEY_***: Control lowerKey() behavior - returns null, throws exceptions, or returns the first key
///   (`LOWER_KEY_RETURNS_RANDOM_KEY`, which despite its name is not random)
/// - **FLOOR_ENTRY_***: Control floorEntry() behavior - similar patterns for floor navigation
/// - **FLOOR_KEY_***: Control floorKey() behavior - similar patterns for floor navigation
/// - **CEILING_ENTRY_***: Control ceilingEntry() behavior - similar patterns for ceiling navigation
/// - **CEILING_KEY_***: Control ceilingKey() behavior - similar patterns for ceiling navigation
/// - **HIGHER_ENTRY_***: Control higherEntry() behavior - similar patterns for higher navigation
/// - **HIGHER_KEY_***: Control higherKey() behavior - similar patterns for higher navigation
///
/// ### Entry Access Breaks
/// - **FIRST_ENTRY_***: Control firstEntry() behavior - returns null, throws exceptions, or returns the last
///   entry (`FIRST_ENTRY_RETURNS_RANDOM_ENTRY`, which despite its name is not random)
/// - **LAST_ENTRY_***: Control lastEntry() behavior - similar patterns for last entry access
/// - **POLL_FIRST_ENTRY_***: Control pollFirstEntry() behavior - affects removal of first entries
/// - **POLL_LAST_ENTRY_***: Control pollLastEntry() behavior - affects removal of last entries
///
/// ### View and Collection Breaks
/// - **DESCENDING_MAP_***: Control descendingMap() behavior - returns empty maps, null, or throws exceptions
/// - **NAVIGABLE_KEY_SET_***: Control navigableKeySet() behavior - affects navigable key set access
/// - **DESCENDING_KEY_SET_***: Control descendingKeySet() behavior - affects descending key set access
///
/// ### Enhanced Sub-Map Breaks
/// - **SUB_MAP_FOUR_ARG_***: Control the four-argument subMap() method behavior
/// - **HEAD_MAP_TWO_ARG_***: Control the two-argument headMap() method behavior
/// - **TAIL_MAP_TWO_ARG_***: Control the two-argument tailMap() method behavior
///
/// ## Usage Examples
///
/// ### Basic NavigableMap Testing
/// ```java
/// BreakableNavigableMap<String, Integer> map = new BreakableNavigableMap<>();
/// map.put("apple", 1);
/// map.put("banana", 2);
/// map.put("cherry", 3);
///
/// // Normal navigation
/// assertEquals("banana", map.higherKey("apple"));
/// assertEquals("apple", map.lowerKey("banana"));
/// ```
///
/// ### Navigation Failure Testing
/// ```java
/// BreakableNavigableMap<String, Integer> brokenMap = new BreakableNavigableMap.Builder<String, Integer>()
///     .addBreak(HIGHER_KEY_ALWAYS_RETURNS_NULL)
///     .addBreak(LOWER_ENTRY_THROWS_EXCEPTION)
///     .build();
///
/// brokenMap.put("apple", 1);
/// brokenMap.put("banana", 2);
///
/// assertNull(brokenMap.higherKey("apple")); // Break causes null return
/// assertThrows(NoSuchElementException.class, () -> brokenMap.lowerEntry("banana")); // Break causes exception
/// ```
///
/// ### Builder Pattern with NavigableMap
/// ```java
/// BreakableNavigableMap<Integer, String> map = new BreakableNavigableMap.Builder<Integer, String>()
///     .addBreak(DESCENDING_MAP_RETURNS_EMPTY_MAP)
///     .addBreak(POLL_FIRST_ENTRY_THROWS_EXCEPTION)
///     .doesNotPermitNullKeys()
///     .build();
/// ```
///
/// ## Inheritance Hierarchy
///
/// ```
/// BreakableMap<K, V>
///     ↓
/// BreakableSortedMap<K, V>
///     ↓
/// BreakableNavigableMap<K, V>
/// ```
///
/// This class inherits all Map and SortedMap functionality from its parent classes while adding
/// NavigableMap-specific capabilities. All inherited break constants and behaviors remain available.
///
/// ## Thread Safety
///
/// Built with `setSafe(true)`, the map runs each of its methods under a lock of its own, and so do its views (#52):
/// `descendingMap()`, the ranged `subMap`, `headMap` and `tailMap` and the one-bound ones are navigable maps over the
/// store's views, and `navigableKeySet()` and `descendingKeySet()` navigable sets, that share this map's lock, as
/// `Collections.synchronizedNavigableMap`'s views synchronize on the map. A map view carries this map's method statuses
/// and none of its breaks; a key set takes the statuses mapped as [BreakableMap]'s collection views do. A traversal of
/// an iterator or spliterator is not made under the lock. Built otherwise, the map and its views take no lock.
///
/// ## Performance Considerations
///
/// Navigation operations delegate to the underlying NavigableMap implementation unless breaks
/// are applied. Break checking adds minimal overhead. The class maintains the performance
/// characteristics of the underlying NavigableMap for non-broken operations.
///
/// @param <K> the type of keys maintained by this map
/// @param <V> the type of mapped values
/// @author evanbergstrom
/// @since 1.0
/// @see BreakableSortedMap
/// @see NavigableMap
/// @see Break
public class BreakableNavigableMap<K extends @Nullable Object, V extends @Nullable Object>
        extends BreakableSortedMap<K, V> implements NavigableMap<K, V> {

    // ========== Navigation Entry Breaks ==========

    /// Break constant that causes lowerEntry() to always return null.
    ///
    /// When this break is applied, the lowerEntry() method will return null regardless
    /// of whether there are entries with keys less than the specified key.
    ///
    /// **Affected Methods:**
    /// - {@link #lowerEntry(Object)} - Returns null
    ///
    /// **Use Cases:**
    /// - Testing navigation failure handling
    /// - Simulating empty map conditions
    /// - Testing boundary condition logic
    public static final Break LOWER_ENTRY_ALWAYS_RETURNS_NULL =
            new Break("LOWER_ENTRY_ALWAYS_RETURNS_NULL");

    /// Break constant that causes lowerEntry() to throw NoSuchElementException.
    ///
    /// When this break is applied, the lowerEntry() method will throw NoSuchElementException
    /// instead of returning the appropriate entry or null.
    ///
    /// **Affected Methods:**
    /// - {@link #lowerEntry(Object)} - Throws NoSuchElementException
    ///
    /// **Use Cases:**
    /// - Testing exception handling in navigation
    /// - Simulating navigation failures
    /// - Testing robustness against unexpected exceptions
    public static final Break LOWER_ENTRY_THROWS_EXCEPTION =
            new Break("LOWER_ENTRY_THROWS_EXCEPTION");

    /// Break constant that causes lowerEntry() to return the map's first entry, whatever the key.
    ///
    /// When this break is applied, the lowerEntry() method returns a copy of the entry with the lowest key
    /// instead of the correct lower entry (which is the same entry only when the key is just above the lowest).
    /// It is not random. An empty map still returns null.
    ///
    /// **Affected Methods:**
    /// - {@link #lowerEntry(Object)} - Returns the first entry
    ///
    /// **Use Cases:**
    /// - Testing ordering assumptions
    /// - Simulating corrupted navigation
    /// - Testing robustness against incorrect results
    public static final Break LOWER_ENTRY_RETURNS_RANDOM_ENTRY =
            new Break("LOWER_ENTRY_RETURNS_RANDOM_ENTRY");

    // ========== Navigation Key Breaks ==========

    /// Break constant that causes lowerKey() to always return null.
    ///
    /// **Affected Methods:**
    /// - {@link #lowerKey(Object)} - Returns null
    public static final Break LOWER_KEY_ALWAYS_RETURNS_NULL =
            new Break("LOWER_KEY_ALWAYS_RETURNS_NULL");

    /// Break constant that causes lowerKey() to throw NoSuchElementException.
    ///
    /// **Affected Methods:**
    /// - {@link #lowerKey(Object)} - Throws NoSuchElementException
    public static final Break LOWER_KEY_THROWS_EXCEPTION =
            new Break("LOWER_KEY_THROWS_EXCEPTION");

    /// Break constant that causes lowerKey() to return the map's first (lowest) key, whatever the key given;
    /// not a random key. An empty map still returns null.
    ///
    /// **Affected Methods:**
    /// - {@link #lowerKey(Object)} - Returns the first key
    public static final Break LOWER_KEY_RETURNS_RANDOM_KEY =
            new Break("LOWER_KEY_RETURNS_RANDOM_KEY");

    // ========== Floor Navigation Breaks ==========

    /// Break constant that causes floorEntry() to always return null.
    ///
    /// **Affected Methods:**
    /// - {@link #floorEntry(Object)} - Returns null
    public static final Break FLOOR_ENTRY_ALWAYS_RETURNS_NULL =
            new Break("FLOOR_ENTRY_ALWAYS_RETURNS_NULL");

    /// Break constant that causes floorEntry() to throw NoSuchElementException.
    ///
    /// **Affected Methods:**
    /// - {@link #floorEntry(Object)} - Throws NoSuchElementException
    public static final Break FLOOR_ENTRY_THROWS_EXCEPTION =
            new Break("FLOOR_ENTRY_THROWS_EXCEPTION");

    /// Break constant that causes floorEntry() to return a copy of the map's first (lowest) entry, whatever
    /// the key given; not a random entry. An empty map still returns null.
    ///
    /// **Affected Methods:**
    /// - {@link #floorEntry(Object)} - Returns the first entry
    public static final Break FLOOR_ENTRY_RETURNS_RANDOM_ENTRY =
            new Break("FLOOR_ENTRY_RETURNS_RANDOM_ENTRY");

    /// Break constant that causes floorKey() to always return null.
    ///
    /// **Affected Methods:**
    /// - {@link #floorKey(Object)} - Returns null
    public static final Break FLOOR_KEY_ALWAYS_RETURNS_NULL =
            new Break("FLOOR_KEY_ALWAYS_RETURNS_NULL");

    /// Break constant that causes floorKey() to throw NoSuchElementException.
    ///
    /// **Affected Methods:**
    /// - {@link #floorKey(Object)} - Throws NoSuchElementException
    public static final Break FLOOR_KEY_THROWS_EXCEPTION =
            new Break("FLOOR_KEY_THROWS_EXCEPTION");

    /// Break constant that causes floorKey() to return the map's first (lowest) key, whatever the key given;
    /// not a random key. An empty map still returns null.
    ///
    /// **Affected Methods:**
    /// - {@link #floorKey(Object)} - Returns the first key
    public static final Break FLOOR_KEY_RETURNS_RANDOM_KEY =
            new Break("FLOOR_KEY_RETURNS_RANDOM_KEY");

    // ========== Ceiling Navigation Breaks ==========

    /// Break constant that causes ceilingEntry() to always return null.
    ///
    /// **Affected Methods:**
    /// - {@link #ceilingEntry(Object)} - Returns null
    public static final Break CEILING_ENTRY_ALWAYS_RETURNS_NULL =
            new Break("CEILING_ENTRY_ALWAYS_RETURNS_NULL");

    /// Break constant that causes ceilingEntry() to throw NoSuchElementException.
    ///
    /// **Affected Methods:**
    /// - {@link #ceilingEntry(Object)} - Throws NoSuchElementException
    public static final Break CEILING_ENTRY_THROWS_EXCEPTION =
            new Break("CEILING_ENTRY_THROWS_EXCEPTION");

    /// Break constant that causes ceilingEntry() to return a copy of the map's first (lowest) entry,
    /// whatever the key given; not a random entry. An empty map still returns null.
    ///
    /// **Affected Methods:**
    /// - {@link #ceilingEntry(Object)} - Returns the first entry
    public static final Break CEILING_ENTRY_RETURNS_RANDOM_ENTRY =
            new Break("CEILING_ENTRY_RETURNS_RANDOM_ENTRY");

    /// Break constant that causes ceilingKey() to always return null.
    ///
    /// **Affected Methods:**
    /// - {@link #ceilingKey(Object)} - Returns null
    public static final Break CEILING_KEY_ALWAYS_RETURNS_NULL =
            new Break("CEILING_KEY_ALWAYS_RETURNS_NULL");

    /// Break constant that causes ceilingKey() to throw NoSuchElementException.
    ///
    /// **Affected Methods:**
    /// - {@link #ceilingKey(Object)} - Throws NoSuchElementException
    public static final Break CEILING_KEY_THROWS_EXCEPTION =
            new Break("CEILING_KEY_THROWS_EXCEPTION");

    /// Break constant that causes ceilingKey() to return the map's first (lowest) key, whatever the key given;
    /// not a random key. An empty map still returns null.
    ///
    /// **Affected Methods:**
    /// - {@link #ceilingKey(Object)} - Returns the first key
    public static final Break CEILING_KEY_RETURNS_RANDOM_KEY =
            new Break("CEILING_KEY_RETURNS_RANDOM_KEY");

    // ========== Higher Navigation Breaks ==========

    /// Break constant that causes higherEntry() to always return null.
    ///
    /// **Affected Methods:**
    /// - {@link #higherEntry(Object)} - Returns null
    public static final Break HIGHER_ENTRY_ALWAYS_RETURNS_NULL =
            new Break("HIGHER_ENTRY_ALWAYS_RETURNS_NULL");

    /// Break constant that causes higherEntry() to throw NoSuchElementException.
    ///
    /// **Affected Methods:**
    /// - {@link #higherEntry(Object)} - Throws NoSuchElementException
    public static final Break HIGHER_ENTRY_THROWS_EXCEPTION =
            new Break("HIGHER_ENTRY_THROWS_EXCEPTION");

    /// Break constant that causes higherEntry() to return a copy of the map's first (lowest) entry,
    /// whatever the key given; not a random entry. An empty map still returns null.
    ///
    /// **Affected Methods:**
    /// - {@link #higherEntry(Object)} - Returns the first entry
    public static final Break HIGHER_ENTRY_RETURNS_RANDOM_ENTRY =
            new Break("HIGHER_ENTRY_RETURNS_RANDOM_ENTRY");

    /// Break constant that causes higherKey() to always return null.
    ///
    /// **Affected Methods:**
    /// - {@link #higherKey(Object)} - Returns null
    public static final Break HIGHER_KEY_ALWAYS_RETURNS_NULL =
            new Break("HIGHER_KEY_ALWAYS_RETURNS_NULL");

    /// Break constant that causes higherKey() to throw NoSuchElementException.
    ///
    /// **Affected Methods:**
    /// - {@link #higherKey(Object)} - Throws NoSuchElementException
    public static final Break HIGHER_KEY_THROWS_EXCEPTION =
            new Break("HIGHER_KEY_THROWS_EXCEPTION");

    /// Break constant that causes higherKey() to return the map's first (lowest) key, whatever the key given;
    /// not a random key. An empty map still returns null.
    ///
    /// **Affected Methods:**
    /// - {@link #higherKey(Object)} - Returns the first key
    public static final Break HIGHER_KEY_RETURNS_RANDOM_KEY =
            new Break("HIGHER_KEY_RETURNS_RANDOM_KEY");

    // ========== Entry Access Breaks ==========

    /// Break constant that causes firstEntry() to always return null.
    ///
    /// **Affected Methods:**
    /// - {@link #firstEntry()} - Returns null
    public static final Break FIRST_ENTRY_ALWAYS_RETURNS_NULL =
            new Break("FIRST_ENTRY_ALWAYS_RETURNS_NULL");

    /// Break constant that causes firstEntry() to throw NoSuchElementException.
    ///
    /// **Affected Methods:**
    /// - {@link #firstEntry()} - Throws NoSuchElementException
    public static final Break FIRST_ENTRY_THROWS_EXCEPTION =
            new Break("FIRST_ENTRY_THROWS_EXCEPTION");

    /// Break constant that causes firstEntry() to return the last entry instead of the first, when the map has
    /// more than one entry; not a random entry.
    ///
    /// **Affected Methods:**
    /// - {@link #firstEntry()} - Returns the last entry when there is more than one
    public static final Break FIRST_ENTRY_RETURNS_RANDOM_ENTRY =
            new Break("FIRST_ENTRY_RETURNS_RANDOM_ENTRY");

    /// Break constant that causes lastEntry() to always return null.
    ///
    /// **Affected Methods:**
    /// - {@link #lastEntry()} - Returns null
    public static final Break LAST_ENTRY_ALWAYS_RETURNS_NULL =
            new Break("LAST_ENTRY_ALWAYS_RETURNS_NULL");

    /// Break constant that causes lastEntry() to throw NoSuchElementException.
    ///
    /// **Affected Methods:**
    /// - {@link #lastEntry()} - Throws NoSuchElementException
    public static final Break LAST_ENTRY_THROWS_EXCEPTION =
            new Break("LAST_ENTRY_THROWS_EXCEPTION");

    /// Break constant that causes lastEntry() to return a copy of the first entry instead of the last (the
    /// same entry when the map has one); not a random entry.
    ///
    /// **Affected Methods:**
    /// - {@link #lastEntry()} - Returns the first entry
    public static final Break LAST_ENTRY_RETURNS_RANDOM_ENTRY =
            new Break("LAST_ENTRY_RETURNS_RANDOM_ENTRY");

    // ========== Poll Entry Breaks ==========

    /// Break constant that causes pollFirstEntry() to always return null without removing anything.
    ///
    /// **Affected Methods:**
    /// - {@link #pollFirstEntry()} - Returns null
    public static final Break POLL_FIRST_ENTRY_ALWAYS_RETURNS_NULL =
            new Break("POLL_FIRST_ENTRY_ALWAYS_RETURNS_NULL");

    /// Break constant that causes pollFirstEntry() to throw NoSuchElementException.
    ///
    /// **Affected Methods:**
    /// - {@link #pollFirstEntry()} - Throws NoSuchElementException
    public static final Break POLL_FIRST_ENTRY_THROWS_EXCEPTION =
            new Break("POLL_FIRST_ENTRY_THROWS_EXCEPTION");

    /// Break constant that causes pollFirstEntry() to return an entry without removing it.
    ///
    /// **Affected Methods:**
    /// - {@link #pollFirstEntry()} - Returns the entry without removing it
    public static final Break POLL_FIRST_ENTRY_DOES_NOT_REMOVE =
            new Break("POLL_FIRST_ENTRY_DOES_NOT_REMOVE");

    /// Break constant that causes pollLastEntry() to always return null without removing anything.
    ///
    /// **Affected Methods:**
    /// - {@link #pollLastEntry()} - Returns null
    public static final Break POLL_LAST_ENTRY_ALWAYS_RETURNS_NULL =
            new Break("POLL_LAST_ENTRY_ALWAYS_RETURNS_NULL");

    /// Break constant that causes pollLastEntry() to throw NoSuchElementException.
    ///
    /// **Affected Methods:**
    /// - {@link #pollLastEntry()} - Throws NoSuchElementException
    public static final Break POLL_LAST_ENTRY_THROWS_EXCEPTION =
            new Break("POLL_LAST_ENTRY_THROWS_EXCEPTION");

    /// Break constant that causes pollLastEntry() to return an entry without removing it.
    ///
    /// **Affected Methods:**
    /// - {@link #pollLastEntry()} - Returns the entry without removing it
    public static final Break POLL_LAST_ENTRY_DOES_NOT_REMOVE =
            new Break("POLL_LAST_ENTRY_DOES_NOT_REMOVE");

    // ========== Map View Breaks ==========

    /// Break constant that causes descendingMap() to return an empty map.
    ///
    /// **Affected Methods:**
    /// - {@link #descendingMap()} - Returns an empty map
    public static final Break DESCENDING_MAP_RETURNS_EMPTY_MAP =
            new Break("DESCENDING_MAP_RETURNS_EMPTY_MAP");

    /// Break constant that causes descendingMap() to return null.
    ///
    /// **Affected Methods:**
    /// - {@link #descendingMap()} - Returns null
    public static final Break DESCENDING_MAP_RETURNS_NULL =
            new Break("DESCENDING_MAP_RETURNS_NULL");

    /// Break constant that causes descendingMap() to throw UnsupportedOperationException.
    ///
    /// **Affected Methods:**
    /// - {@link #descendingMap()} - Throws UnsupportedOperationException
    public static final Break DESCENDING_MAP_THROWS_EXCEPTION =
            new Break("DESCENDING_MAP_THROWS_EXCEPTION");

    // ========== Key Set Breaks ==========

    /// Break constant that causes navigableKeySet() to return an empty set.
    ///
    /// **Affected Methods:**
    /// - {@link #navigableKeySet()} - Returns an empty set
    public static final Break NAVIGABLE_KEY_SET_RETURNS_EMPTY_SET =
            new Break("NAVIGABLE_KEY_SET_RETURNS_EMPTY_SET");

    /// Break constant that causes navigableKeySet() to return null.
    ///
    /// **Affected Methods:**
    /// - {@link #navigableKeySet()} - Returns null
    public static final Break NAVIGABLE_KEY_SET_RETURNS_NULL =
            new Break("NAVIGABLE_KEY_SET_RETURNS_NULL");

    /// Break constant that causes navigableKeySet() to throw UnsupportedOperationException.
    ///
    /// **Affected Methods:**
    /// - {@link #navigableKeySet()} - Throws UnsupportedOperationException
    public static final Break NAVIGABLE_KEY_SET_THROWS_EXCEPTION =
            new Break("NAVIGABLE_KEY_SET_THROWS_EXCEPTION");

    /// Break constant that causes descendingKeySet() to return an empty set.
    ///
    /// **Affected Methods:**
    /// - {@link #descendingKeySet()} - Returns an empty set
    public static final Break DESCENDING_KEY_SET_RETURNS_EMPTY_SET =
            new Break("DESCENDING_KEY_SET_RETURNS_EMPTY_SET");

    /// Break constant that causes descendingKeySet() to return null.
    ///
    /// **Affected Methods:**
    /// - {@link #descendingKeySet()} - Returns null
    public static final Break DESCENDING_KEY_SET_RETURNS_NULL =
            new Break("DESCENDING_KEY_SET_RETURNS_NULL");

    /// Break constant that causes descendingKeySet() to throw UnsupportedOperationException.
    ///
    /// **Affected Methods:**
    /// - {@link #descendingKeySet()} - Throws UnsupportedOperationException
    public static final Break DESCENDING_KEY_SET_THROWS_EXCEPTION =
            new Break("DESCENDING_KEY_SET_THROWS_EXCEPTION");

    // ========== Enhanced Sub-Map Breaks ==========

    /// Break constant that causes the four-argument subMap() to return an empty map.
    ///
    /// **Affected Methods:**
    /// - {@link #subMap(Object, boolean, Object, boolean)} - Returns an empty map
    public static final Break SUB_MAP_FOUR_ARG_RETURNS_EMPTY_MAP =
            new Break("SUB_MAP_FOUR_ARG_RETURNS_EMPTY_MAP");

    /// Break constant that causes the four-argument subMap() to return null.
    ///
    /// **Affected Methods:**
    /// - {@link #subMap(Object, boolean, Object, boolean)} - Returns null
    public static final Break SUB_MAP_FOUR_ARG_RETURNS_NULL =
            new Break("SUB_MAP_FOUR_ARG_RETURNS_NULL");

    /// Break constant that causes the four-argument subMap() to throw IllegalArgumentException.
    ///
    /// **Affected Methods:**
    /// - {@link #subMap(Object, boolean, Object, boolean)} - Throws IllegalArgumentException
    public static final Break SUB_MAP_FOUR_ARG_THROWS_EXCEPTION =
            new Break("SUB_MAP_FOUR_ARG_THROWS_EXCEPTION");

    /// Break constant that causes the two-argument headMap() to return an empty map.
    ///
    /// **Affected Methods:**
    /// - {@link #headMap(Object, boolean)} - Returns an empty map
    public static final Break HEAD_MAP_TWO_ARG_RETURNS_EMPTY_MAP =
            new Break("HEAD_MAP_TWO_ARG_RETURNS_EMPTY_MAP");

    /// Break constant that causes the two-argument headMap() to return null.
    ///
    /// **Affected Methods:**
    /// - {@link #headMap(Object, boolean)} - Returns null
    public static final Break HEAD_MAP_TWO_ARG_RETURNS_NULL =
            new Break("HEAD_MAP_TWO_ARG_RETURNS_NULL");

    /// Break constant that causes the two-argument headMap() to throw IllegalArgumentException.
    ///
    /// **Affected Methods:**
    /// - {@link #headMap(Object, boolean)} - Throws IllegalArgumentException
    public static final Break HEAD_MAP_TWO_ARG_THROWS_EXCEPTION =
            new Break("HEAD_MAP_TWO_ARG_THROWS_EXCEPTION");

    /// Break constant that causes the two-argument tailMap() to return an empty map.
    ///
    /// **Affected Methods:**
    /// - {@link #tailMap(Object, boolean)} - Returns an empty map
    public static final Break TAIL_MAP_TWO_ARG_RETURNS_EMPTY_MAP =
            new Break("TAIL_MAP_TWO_ARG_RETURNS_EMPTY_MAP");

    /// Break constant that causes the two-argument tailMap() to return null.
    ///
    /// **Affected Methods:**
    /// - {@link #tailMap(Object, boolean)} - Returns null
    public static final Break TAIL_MAP_TWO_ARG_RETURNS_NULL =
            new Break("TAIL_MAP_TWO_ARG_RETURNS_NULL");

    /// Break constant that causes the two-argument tailMap() to throw IllegalArgumentException.
    ///
    /// **Affected Methods:**
    /// - {@link #tailMap(Object, boolean)} - Throws IllegalArgumentException
    public static final Break TAIL_MAP_TWO_ARG_THROWS_EXCEPTION =
            new Break("TAIL_MAP_TWO_ARG_THROWS_EXCEPTION");

    @Serial
    private static final long serialVersionUID = 1L;

    // ========== Constructors ==========

    /// Creates an empty BreakableNavigableMap with natural ordering.
    ///
    /// This constructor creates a new BreakableNavigableMap backed by an empty TreeMap.
    /// The map will use natural ordering for keys and have default null policies.
    ///
    /// **Default Configuration:**
    /// - Empty NavigableMap (TreeMap implementation)
    /// - Natural key ordering (Comparable-based)
    /// - Permits null keys: true
    /// - Permits null values: true
    /// - No breaks applied
    ///
    /// **Usage:**
    /// ```java
    /// BreakableNavigableMap<String, Integer> map = new BreakableNavigableMap<>();
    /// map.put("apple", 1);
    /// map.put("banana", 2);
    /// ```
    @SuppressWarnings("SortedCollectionWithNonComparableKeys")
    public BreakableNavigableMap() {
        this(new TreeMap<>(), DEFAULT_BREAKS, DEFAULT_METHOD_STATUSES, DEFAULT_PERMITS, DEFAULT_SAFETY);
    }

    /// Creates a BreakableNavigableMap by copying another BreakableNavigableMap.
    ///
    /// This constructor copies the source map's entries into a new `TreeMap` and inherits all configuration
    /// from the source map.
    ///
    /// **Inherited Configuration:**
    /// - All break settings from source
    /// - Null key and value policies
    /// - Method support configuration
    /// - The entries (copied, not shared: changes to one map do not reach the other)
    ///
    /// **Usage:**
    /// ```java
    /// BreakableNavigableMap<String, Integer> original = new BreakableNavigableMap<>();
    /// BreakableNavigableMap<String, Integer> copy = new BreakableNavigableMap<>(original);
    /// ```
    ///
    /// @param other the BreakableNavigableMap to copy configuration from
    /// @throws NullPointerException if other is null
    public BreakableNavigableMap(final BreakableNavigableMap<K, V> other) {
        this(new TreeMap<>(other.navigableStore()), new HashSet<>(other.breaks()),
                new HashMap<>(other.methodStatuses()), other.permits(), other.isSafe());
    }

    /// Constructs a `BreakableNavigableMap` instance for managing a navigable map with
    /// additional controls such as breaks, method statuses, and permits for controlled operations.
    /// This class extends functionality to allow introducing "break points" and method behavior
    /// control to the wrapped navigable map. These features support use cases such as controlled
    /// testing, debugging, and safe manipulation of data within strict operational constraints.
    ///
    /// @param navigableMapArg The underlying [NavigableMap] that will be wrapped and managed by
    ///                     this `BreakableNavigableMap`. Must not be `null`.
    /// @param breaks       The set of [Break] instances defining interruption or control points
    ///                     for the navigable map's methods. Must not be `null`. Copied.
    /// @param methodStatuses A mapping of [InterfaceMethod] to [MethodStatus] to specify
    ///                       the behavioral state of each supported method in the wrapped map (e.g.,
    ///                       enabled, disabled, or overridden). Must not be `null`.
    /// @param permits      The flags that say which keys and values the map permits (`PERMITS_NULL_KEYS`,
    ///                     `PERMITS_NULL_VALUES` and the others in [BreakableMap]).
    /// @param isSafe       A flag indicating whether the map's operations should run in a safe
    ///                     mode, ensuring all safety checks are applied to avoid unintended failures.
    protected BreakableNavigableMap(
            final NavigableMap<K, V> navigableMapArg,
            final Set<Break> breaks,
            final Map<InterfaceMethod, MethodStatus> methodStatuses,
            final int permits,
            final boolean isSafe) {
        super(navigableMapArg, breaks, methodStatuses, permits, isSafe);
    }

    /// Returns the store as the navigable map it is. A clone's store is a `TreeMap`, from
    /// [BreakableSortedMap#copyOfStore(Map)], so it is navigable too.
    ///
    /// @return the store
    private NavigableMap<K, V> navigableStore() {
        return (NavigableMap<K, V>) store();
    }

    // ========== NavigableMap Interface Implementation ==========

    /// {@inheritDoc}
    ///
    /// Returns a key-value mapping associated with the greatest key strictly less than the given key,
    /// or null if there is no such key. The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #LOWER_ENTRY_ALWAYS_RETURNS_NULL} - Returns null regardless of actual content
    /// - {@link #LOWER_ENTRY_THROWS_EXCEPTION} - Throws NoSuchElementException
    /// - {@link #LOWER_ENTRY_RETURNS_RANDOM_ENTRY} - Returns the first entry
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - May throw NoSuchElementException due to LOWER_ENTRY_THROWS_EXCEPTION break
    @Override
    public Map.@Nullable Entry<K, V> lowerEntry(final K key) {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.LOWER_ENTRY)) {
                throw new UnsupportedOperationException("lowerEntry() method is not supported");
            }
            if (hasBreak(LOWER_ENTRY_ALWAYS_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(LOWER_ENTRY_THROWS_EXCEPTION)) {
                throw new NoSuchElementException("LowerEntry access failed due to break");
            }
            if (hasBreak(LOWER_ENTRY_RETURNS_RANDOM_ENTRY) && !navigableStore().isEmpty()) {
                K randomKey = navigableStore().keySet().iterator().next();
                return Map.entry(randomKey, navigableStore().get(randomKey));
            }
            return navigableStore().lowerEntry(key);
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns the greatest key strictly less than the given key, or `null` if there is no such key.
    /// The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #LOWER_KEY_ALWAYS_RETURNS_NULL} - Returns null regardless of actual content
    /// - {@link #LOWER_KEY_THROWS_EXCEPTION} - Throws NoSuchElementException
    /// - {@link #LOWER_KEY_RETURNS_RANDOM_KEY} - Returns the first key
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - May throw NoSuchElementException due to LOWER_KEY_THROWS_EXCEPTION break
    ///
    /// @param key the key
    /// @return the greatest key less than `key`, or `null` if there is no such key
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#lowerKey(Object)
    @Override
    public @Nullable K lowerKey(final K key) {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.LOWER_KEY)) {
                throw new UnsupportedOperationException("lowerKey() method is not supported");
            }
            if (hasBreak(LOWER_KEY_ALWAYS_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(LOWER_KEY_THROWS_EXCEPTION)) {
                throw new NoSuchElementException("LowerKey access failed due to break");
            }
            if (hasBreak(LOWER_KEY_RETURNS_RANDOM_KEY) && !navigableStore().isEmpty()) {
                return navigableStore().keySet().iterator().next();
            }
            return navigableStore().lowerKey(key);
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns a key-value mapping associated with the greatest key less than or equal to the
    /// given key, or `null` if there is no such key. The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #FLOOR_ENTRY_ALWAYS_RETURNS_NULL} - Returns null regardless of actual content
    /// - {@link #FLOOR_ENTRY_THROWS_EXCEPTION} - Throws NoSuchElementException
    /// - {@link #FLOOR_ENTRY_RETURNS_RANDOM_ENTRY} - Returns the first entry
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - May throw NoSuchElementException due to FLOOR_ENTRY_THROWS_EXCEPTION break
    ///
    /// @param key the key
    /// @return an entry with the greatest key less than or equal to `key`, or `null` if there is no such key
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#floorEntry(Object)
    @Override
    public Map.@Nullable Entry<K, V> floorEntry(final K key) {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.FLOOR_ENTRY)) {
                throw new UnsupportedOperationException("floorEntry() method is not supported");
            }
            if (hasBreak(FLOOR_ENTRY_ALWAYS_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(FLOOR_ENTRY_THROWS_EXCEPTION)) {
                throw new NoSuchElementException("FloorEntry access failed due to break");
            }
            if (hasBreak(FLOOR_ENTRY_RETURNS_RANDOM_ENTRY) && !navigableStore().isEmpty()) {
                K randomKey = navigableStore().keySet().iterator().next();
                return Map.entry(randomKey, navigableStore().get(randomKey));
            }
            return navigableStore().floorEntry(key);
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns the greatest key less than or equal to the given key, or `null` if there is no such key.
    /// The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #FLOOR_KEY_ALWAYS_RETURNS_NULL} - Returns null regardless of actual content
    /// - {@link #FLOOR_KEY_THROWS_EXCEPTION} - Throws NoSuchElementException
    /// - {@link #FLOOR_KEY_RETURNS_RANDOM_KEY} - Returns the first key
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - May throw NoSuchElementException due to FLOOR_KEY_THROWS_EXCEPTION break
    ///
    /// @param key the key
    /// @return the greatest key less than or equal to `key`, or `null` if there is no such key
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#floorKey(Object)
    @Override
    public @Nullable K floorKey(final K key) {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.FLOOR_KEY)) {
                throw new UnsupportedOperationException("floorKey() method is not supported");
            }
            if (hasBreak(FLOOR_KEY_ALWAYS_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(FLOOR_KEY_THROWS_EXCEPTION)) {
                throw new NoSuchElementException("FloorKey access failed due to break");
            }
            if (hasBreak(FLOOR_KEY_RETURNS_RANDOM_KEY) && !navigableStore().isEmpty()) {
                return navigableStore().keySet().iterator().next();
            }
            return navigableStore().floorKey(key);
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns a key-value mapping associated with the least key greater than or equal to the
    /// given key, or `null` if there is no such key. The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #CEILING_ENTRY_ALWAYS_RETURNS_NULL} - Returns null regardless of actual content
    /// - {@link #CEILING_ENTRY_THROWS_EXCEPTION} - Throws NoSuchElementException
    /// - {@link #CEILING_ENTRY_RETURNS_RANDOM_ENTRY} - Returns the first entry
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - May throw NoSuchElementException due to CEILING_ENTRY_THROWS_EXCEPTION break
    ///
    /// @param key the key
    /// @return an entry with the least key greater than or equal to `key`, or `null` if there is no such key
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#ceilingEntry(Object)
    @Override
    public Map.@Nullable Entry<K, V> ceilingEntry(final K key) {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.CEILING_ENTRY)) {
                throw new UnsupportedOperationException("ceilingEntry() method is not supported");
            }
            if (hasBreak(CEILING_ENTRY_ALWAYS_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(CEILING_ENTRY_THROWS_EXCEPTION)) {
                throw new NoSuchElementException("CeilingEntry access failed due to break");
            }
            if (hasBreak(CEILING_ENTRY_RETURNS_RANDOM_ENTRY) && !navigableStore().isEmpty()) {
                K randomKey = navigableStore().keySet().iterator().next();
                return Map.entry(randomKey, navigableStore().get(randomKey));
            }
            return navigableStore().ceilingEntry(key);
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns the least key greater than or equal to the given key, or `null` if there is no such key.
    /// The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #CEILING_KEY_ALWAYS_RETURNS_NULL} - Returns null regardless of actual content
    /// - {@link #CEILING_KEY_THROWS_EXCEPTION} - Throws NoSuchElementException
    /// - {@link #CEILING_KEY_RETURNS_RANDOM_KEY} - Returns the first key
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - May throw NoSuchElementException due to CEILING_KEY_THROWS_EXCEPTION break
    ///
    /// @param key the key
    /// @return the least key greater than or equal to `key`, or `null` if there is no such key
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#ceilingKey(Object)
    @Override
    public @Nullable K ceilingKey(final K key) {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.CEILING_KEY)) {
                throw new UnsupportedOperationException("ceilingKey() method is not supported");
            }
            if (hasBreak(CEILING_KEY_ALWAYS_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(CEILING_KEY_THROWS_EXCEPTION)) {
                throw new NoSuchElementException("CeilingKey access failed due to break");
            }
            if (hasBreak(CEILING_KEY_RETURNS_RANDOM_KEY) && !navigableStore().isEmpty()) {
                return navigableStore().keySet().iterator().next();
            }
            return navigableStore().ceilingKey(key);
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns a key-value mapping associated with the least key strictly greater than the given key,
    /// or `null` if there is no such key. The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #HIGHER_ENTRY_ALWAYS_RETURNS_NULL} - Returns null regardless of actual content
    /// - {@link #HIGHER_ENTRY_THROWS_EXCEPTION} - Throws NoSuchElementException
    /// - {@link #HIGHER_ENTRY_RETURNS_RANDOM_ENTRY} - Returns the first entry
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - May throw NoSuchElementException due to HIGHER_ENTRY_THROWS_EXCEPTION break
    ///
    /// @param key the key
    /// @return an entry with the least key greater than `key`, or `null` if there is no such key
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#higherEntry(Object)
    @Override
    public Map.@Nullable Entry<K, V> higherEntry(final K key) {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.HIGHER_ENTRY)) {
                throw new UnsupportedOperationException("higherEntry() method is not supported");
            }
            if (hasBreak(HIGHER_ENTRY_ALWAYS_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(HIGHER_ENTRY_THROWS_EXCEPTION)) {
                throw new NoSuchElementException("HigherEntry access failed due to break");
            }
            if (hasBreak(HIGHER_ENTRY_RETURNS_RANDOM_ENTRY) && !navigableStore().isEmpty()) {
                K randomKey = navigableStore().keySet().iterator().next();
                return Map.entry(randomKey, navigableStore().get(randomKey));
            }
            return navigableStore().higherEntry(key);
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns the least key strictly greater than the given key, or `null` if there is no such key.
    /// The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #HIGHER_KEY_ALWAYS_RETURNS_NULL} - Returns null regardless of actual content
    /// - {@link #HIGHER_KEY_THROWS_EXCEPTION} - Throws NoSuchElementException
    /// - {@link #HIGHER_KEY_RETURNS_RANDOM_KEY} - Returns the first key
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - May throw NoSuchElementException due to HIGHER_KEY_THROWS_EXCEPTION break
    ///
    /// @param key the key
    /// @return the least key greater than `key`, or `null` if there is no such key
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#higherKey(Object)
    @Override
    public @Nullable K higherKey(final K key) {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.HIGHER_KEY)) {
                throw new UnsupportedOperationException("higherKey() method is not supported");
            }
            if (hasBreak(HIGHER_KEY_ALWAYS_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(HIGHER_KEY_THROWS_EXCEPTION)) {
                throw new NoSuchElementException("HigherKey access failed due to break");
            }
            if (hasBreak(HIGHER_KEY_RETURNS_RANDOM_KEY) && !navigableStore().isEmpty()) {
                return navigableStore().keySet().iterator().next();
            }
            return navigableStore().higherKey(key);
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns a key-value mapping associated with the least key in this map,
    /// or `null` if the map is empty. The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #FIRST_ENTRY_ALWAYS_RETURNS_NULL} - Returns null regardless of actual content
    /// - {@link #FIRST_ENTRY_THROWS_EXCEPTION} - Throws NoSuchElementException
    /// - {@link #FIRST_ENTRY_RETURNS_RANDOM_ENTRY} - Returns the last entry
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - May throw NoSuchElementException due to FIRST_ENTRY_THROWS_EXCEPTION break
    ///
    /// @return an entry with the least key, or `null` if this map is empty
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#firstEntry()
    @Override
    public Map.@Nullable Entry<K, V> firstEntry() {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.FIRST_ENTRY)) {
                throw new UnsupportedOperationException("firstEntry() method is not supported");
            }
            if (hasBreak(FIRST_ENTRY_ALWAYS_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(FIRST_ENTRY_THROWS_EXCEPTION)) {
                throw new NoSuchElementException("FirstEntry access failed due to break");
            }
            if (hasBreak(FIRST_ENTRY_RETURNS_RANDOM_ENTRY) && navigableStore().size() > 1) {
                // Return another entry than the first: the last.
                return navigableStore().lastEntry();
            }
            return navigableStore().firstEntry();
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns a key-value mapping associated with the greatest key in this map,
    /// or `null` if the map is empty. The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #LAST_ENTRY_ALWAYS_RETURNS_NULL} - Returns null regardless of actual content
    /// - {@link #LAST_ENTRY_THROWS_EXCEPTION} - Throws NoSuchElementException
    /// - {@link #LAST_ENTRY_RETURNS_RANDOM_ENTRY} - Returns the first entry
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - May throw NoSuchElementException due to LAST_ENTRY_THROWS_EXCEPTION break
    ///
    /// @return an entry with the greatest key, or `null` if this map is empty
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#lastEntry()
    @Override
    public Map.@Nullable Entry<K, V> lastEntry() {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.LAST_ENTRY)) {
                throw new UnsupportedOperationException("lastEntry() method is not supported");
            }
            if (hasBreak(LAST_ENTRY_ALWAYS_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(LAST_ENTRY_THROWS_EXCEPTION)) {
                throw new NoSuchElementException("LastEntry access failed due to break");
            }
            if (hasBreak(LAST_ENTRY_RETURNS_RANDOM_ENTRY) && !navigableStore().isEmpty()) {
                K randomKey = navigableStore().keySet().iterator().next();
                return Map.entry(randomKey, navigableStore().get(randomKey));
            }
            return navigableStore().lastEntry();
        });
    }

    /// {@inheritDoc}
    ///
    /// Retrieves and removes the key-value mapping associated with the least key in this map,
    /// or `null` if the map is empty. The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #POLL_FIRST_ENTRY_ALWAYS_RETURNS_NULL} - Returns null regardless of content
    /// - {@link #POLL_FIRST_ENTRY_THROWS_EXCEPTION} - Throws NoSuchElementException
    /// - {@link #POLL_FIRST_ENTRY_DOES_NOT_REMOVE} - Returns entry but doesn't remove it
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - May throw NoSuchElementException due to POLL_FIRST_ENTRY_THROWS_EXCEPTION break
    ///
    /// @return the removed first entry of this map, or `null` if this map is empty
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#pollFirstEntry()
    @Override
    public Map.@Nullable Entry<K, V> pollFirstEntry() {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.POLL_FIRST_ENTRY)) {
                throw new UnsupportedOperationException("pollFirstEntry() method is not supported");
            }
            if (hasBreak(POLL_FIRST_ENTRY_ALWAYS_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(POLL_FIRST_ENTRY_THROWS_EXCEPTION)) {
                throw new NoSuchElementException("PollFirstEntry access failed due to break");
            }
            if (hasBreak(POLL_FIRST_ENTRY_DOES_NOT_REMOVE)) {
                return navigableStore().firstEntry(); // Return but don't remove
            }
            return navigableStore().pollFirstEntry();
        });
    }

    /// {@inheritDoc}
    ///
    /// Retrieves and removes the key-value mapping associated with the greatest key in this map,
    /// or `null` if the map is empty. The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #POLL_LAST_ENTRY_ALWAYS_RETURNS_NULL} - Returns null regardless of content
    /// - {@link #POLL_LAST_ENTRY_THROWS_EXCEPTION} - Throws NoSuchElementException
    /// - {@link #POLL_LAST_ENTRY_DOES_NOT_REMOVE} - Returns entry but doesn't remove it
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - May throw NoSuchElementException due to POLL_LAST_ENTRY_THROWS_EXCEPTION break
    ///
    /// @return the removed last entry of this map, or `null` if this map is empty
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#pollLastEntry()
    @Override
    public Map.@Nullable Entry<K, V> pollLastEntry() {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.POLL_LAST_ENTRY)) {
                throw new UnsupportedOperationException("pollLastEntry() method is not supported");
            }
            if (hasBreak(POLL_LAST_ENTRY_ALWAYS_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(POLL_LAST_ENTRY_THROWS_EXCEPTION)) {
                throw new NoSuchElementException("PollLastEntry access failed due to break");
            }
            if (hasBreak(POLL_LAST_ENTRY_DOES_NOT_REMOVE)) {
                return navigableStore().lastEntry(); // Return but don't remove
            }
            return navigableStore().pollLastEntry();
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns a reverse order view of the mappings contained in this map.
    /// The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #DESCENDING_MAP_RETURNS_EMPTY_MAP} - Returns an empty navigable map
    /// - {@link #DESCENDING_MAP_RETURNS_NULL} - Returns null
    /// - {@link #DESCENDING_MAP_THROWS_EXCEPTION} - Throws UnsupportedOperationException
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported or due to break
    ///
    /// @return a reverse order view of this map
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#descendingMap()
    @Override
    public @Nullable NavigableMap<K, V> descendingMap() {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.DESCENDING_MAP)) {
                throw new UnsupportedOperationException("descendingMap() method is not supported");
            }
            if (hasBreak(DESCENDING_MAP_RETURNS_EMPTY_MAP)) {
                //noinspection SortedCollectionWithNonComparableKeys
                return new TreeMap<>();
            }
            if (hasBreak(DESCENDING_MAP_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(DESCENDING_MAP_THROWS_EXCEPTION)) {
                throw new UnsupportedOperationException("DescendingMap access failed due to break");
            }
            return view(navigableStore().descendingMap());
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns a {@link NavigableSet} view of the keys contained in this map.
    /// The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #NAVIGABLE_KEY_SET_RETURNS_EMPTY_SET} - Returns an empty navigable set
    /// - {@link #NAVIGABLE_KEY_SET_RETURNS_NULL} - Returns null
    /// - {@link #NAVIGABLE_KEY_SET_THROWS_EXCEPTION} - Throws UnsupportedOperationException
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported or due to break
    ///
    /// @return a navigable set view of the keys in this map
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#navigableKeySet()
    @SuppressWarnings("SortedCollectionWithNonComparableKeys")
    @Override
    public @Nullable NavigableSet<K> navigableKeySet() {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.NAVIGABLE_KEY_SET)) {
                throw new UnsupportedOperationException("navigableKeySet() method is not supported");
            }
            if (hasBreak(NAVIGABLE_KEY_SET_RETURNS_EMPTY_SET)) {
                return new TreeMap<K, Object>().navigableKeySet();
            }
            if (hasBreak(NAVIGABLE_KEY_SET_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(NAVIGABLE_KEY_SET_THROWS_EXCEPTION)) {
                throw new UnsupportedOperationException("NavigableKeySet access failed due to break");
            }
            return keyView(navigableStore().navigableKeySet());
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns a reverse order {@link NavigableSet} view of the keys contained in this map.
    /// The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #DESCENDING_KEY_SET_RETURNS_EMPTY_SET} - Returns an empty navigable set
    /// - {@link #DESCENDING_KEY_SET_RETURNS_NULL} - Returns null
    /// - {@link #DESCENDING_KEY_SET_THROWS_EXCEPTION} - Throws UnsupportedOperationException
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported or due to break
    ///
    /// @return a reverse order navigable set view of the keys in this map
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#descendingKeySet()
    @SuppressWarnings("SortedCollectionWithNonComparableKeys")
    @Override
    public @Nullable NavigableSet<K> descendingKeySet() {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.DESCENDING_KEY_SET)) {
                throw new UnsupportedOperationException("descendingKeySet() method is not supported");
            }
            if (hasBreak(DESCENDING_KEY_SET_RETURNS_EMPTY_SET)) {
                return new TreeMap<K, Object>().descendingKeySet();
            }
            if (hasBreak(DESCENDING_KEY_SET_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(DESCENDING_KEY_SET_THROWS_EXCEPTION)) {
                throw new UnsupportedOperationException("DescendingKeySet access failed due to break");
            }
            return keyView(navigableStore().descendingKeySet());
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns a view of the portion of this map whose keys range from `fromKey` to `toKey`.
    /// The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #SUB_MAP_FOUR_ARG_RETURNS_EMPTY_MAP} - Returns an empty navigable map
    /// - {@link #SUB_MAP_FOUR_ARG_RETURNS_NULL} - Returns null
    /// - {@link #SUB_MAP_FOUR_ARG_THROWS_EXCEPTION} - Throws IllegalArgumentException
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - May throw IllegalArgumentException due to SUB_MAP_FOUR_ARG_THROWS_EXCEPTION break
    ///
    /// @param fromKey low endpoint of the keys in the returned map
    /// @param fromInclusive `true` if the low endpoint is to be included in the returned view
    /// @param toKey high endpoint of the keys in the returned map
    /// @param toInclusive `true` if the high endpoint is to be included in the returned view
    /// @return a view of the portion of this map whose keys range from `fromKey` to `toKey`
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#subMap(Object, boolean, Object, boolean)
    @Override
    public @Nullable NavigableMap<K, V> subMap(final K fromKey, final boolean fromInclusive,
                                             final K toKey, final boolean toInclusive) {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.SUB_MAP_FOUR_ARG)) {
                throw new UnsupportedOperationException("subMap(K, boolean, K, boolean) method is not supported");
            }
            if (hasBreak(SUB_MAP_FOUR_ARG_RETURNS_EMPTY_MAP)) {
                //noinspection SortedCollectionWithNonComparableKeys
                return new TreeMap<>();
            }
            if (hasBreak(SUB_MAP_FOUR_ARG_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(SUB_MAP_FOUR_ARG_THROWS_EXCEPTION)) {
                throw new IllegalArgumentException("SubMap creation failed due to break");
            }
            return view(navigableStore().subMap(fromKey, fromInclusive, toKey, toInclusive));
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns a view of the portion of this map whose keys are less than (or equal to, if `inclusive` is true)
    /// `toKey`. The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #HEAD_MAP_TWO_ARG_RETURNS_EMPTY_MAP} - Returns an empty navigable map
    /// - {@link #HEAD_MAP_TWO_ARG_RETURNS_NULL} - Returns null
    /// - {@link #HEAD_MAP_TWO_ARG_THROWS_EXCEPTION} - Throws IllegalArgumentException
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - May throw IllegalArgumentException due to HEAD_MAP_TWO_ARG_THROWS_EXCEPTION break
    ///
    /// @param toKey high endpoint of the keys in the returned map
    /// @param inclusive `true` if the high endpoint is to be included in the returned view
    /// @return a view of the portion of this map whose keys are less than (or equal to, if `inclusive` is true) `toKey`
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#headMap(Object, boolean)
    @Override
    public @Nullable NavigableMap<K, V> headMap(final K toKey, final boolean inclusive) {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.HEAD_MAP_TWO_ARG)) {
                throw new UnsupportedOperationException("headMap(K, boolean) method is not supported");
            }
            if (hasBreak(HEAD_MAP_TWO_ARG_RETURNS_EMPTY_MAP)) {
                //noinspection SortedCollectionWithNonComparableKeys
                return new TreeMap<>();
            }
            if (hasBreak(HEAD_MAP_TWO_ARG_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(HEAD_MAP_TWO_ARG_THROWS_EXCEPTION)) {
                throw new IllegalArgumentException("HeadMap creation failed due to break");
            }
            return view(navigableStore().headMap(toKey, inclusive));
        });
    }

    /// {@inheritDoc}
    ///
    /// Returns a view of the portion of this map whose keys are greater than (or equal to, if `inclusive` is true)
    /// `fromKey`. The behavior can be modified by the following breaks:
    ///
    /// **Supported Breaks:**
    /// - {@link #TAIL_MAP_TWO_ARG_RETURNS_EMPTY_MAP} - Returns an empty navigable map
    /// - {@link #TAIL_MAP_TWO_ARG_RETURNS_NULL} - Returns null
    /// - {@link #TAIL_MAP_TWO_ARG_THROWS_EXCEPTION} - Throws IllegalArgumentException
    ///
    /// **Exception Handling:**
    /// - Throws UnsupportedOperationException if the method is not supported
    /// - May throw IllegalArgumentException due to TAIL_MAP_TWO_ARG_THROWS_EXCEPTION break
    ///
    /// @param fromKey low endpoint of the keys in the returned map
    /// @param inclusive `true` if the low endpoint is to be included in the returned view
    /// @return a view of the portion of this map whose keys are greater than (or equal to, if `inclusive` is true)
    ///     `fromKey`
    /// @throws UnsupportedOperationException if the method is not supported
    /// @see NavigableMap#tailMap(Object, boolean)
    @Override
    public @Nullable NavigableMap<K, V> tailMap(final K fromKey, final boolean inclusive) {
        return getWithSafety(() -> {
            if (!supportsMethod(NavigableMapMethods.TAIL_MAP_TWO_ARG)) {
                throw new UnsupportedOperationException("tailMap(K, boolean) method is not supported");
            }
            if (hasBreak(TAIL_MAP_TWO_ARG_RETURNS_EMPTY_MAP)) {
                //noinspection SortedCollectionWithNonComparableKeys
                return new TreeMap<>();
            }
            if (hasBreak(TAIL_MAP_TWO_ARG_RETURNS_NULL)) {
                return null;
            }
            if (hasBreak(TAIL_MAP_TWO_ARG_THROWS_EXCEPTION)) {
                throw new IllegalArgumentException("TailMap creation failed due to break");
            }
            return view(navigableStore().tailMap(fromKey, inclusive));
        });
    }

    /// Returns a view of this map over a view of its store, as [BreakableSortedMap] does: a [BreakableNavigableMap]
    /// where the store's view is navigable, as a [java.util.TreeMap]'s are.
    ///
    /// @param view the store's view
    /// @return the view
    @Override
    SortedMap<K, V> view(final SortedMap<K, V> view) {
        return view instanceof NavigableMap<K, V> navigable ? view(navigable) : super.view(view);
    }

    /// Returns a view of this map over a navigable view of its store: a [BreakableNavigableMap] with this map's method
    /// statuses and permits and none of its breaks, that shares its lock (#52).
    ///
    /// @param view the store's view
    /// @return the view
    NavigableMap<K, V> view(final NavigableMap<K, V> view) {
        return sharingLockOf(
                new BreakableNavigableMap<K, V>(view, DEFAULT_BREAKS, methodStatuses(), permits(), false), this);
    }

    /// Returns a key set of this map over the store's: a [BreakableNavigableSet] with the map's statuses mapped onto it
    /// ([MapViews]) and the breaks of [#collectionViewBreaks()], that shares the map's lock (#52).
    ///
    /// @param keys the store's key set
    /// @return the key set
    NavigableSet<K> keyView(final NavigableSet<K> keys) {
        return sharingLockOf(
                new BreakableNavigableSet<K>(keys, collectionViewBreaks(), MapViews.statuses(this, methodStatuses()),
                    BreakableSortedSet.DEFAULT_CHARACTERISTICS, MapViews.keyPermits(this), false, Object.class), this);
    }

    // ========== Builder Class ==========

    /// Builder class for creating BreakableNavigableMap instances with fluent configuration.
    ///
    /// This builder extends BreakableSortedMap.Builder and provides additional configuration
    /// options specific to NavigableMap functionality.
    /// @param <K> the type of keys maintained by this map
    /// @param <V> the type of mapped values
    public static class Builder<K extends @Nullable Object,
            V extends @Nullable Object> extends BreakableSortedMap.AbstractBuilder<Builder<K, V>,
            BreakableNavigableMap<K, V>, K, V> {

        /// Creates a new Builder with default configuration.
        public Builder() {
            super();
        }

        /// Creates a new Builder by copying configuration from another builder.
        ///
        /// @param other the builder to copy configuration from
        /// @throws NullPointerException if other is null
        public Builder(final Builder<K, V> other) {
            super(other);
        }

        /// Creates a new Builder pre-populated with elements from the specified map.
        ///
        /// @param elements the map whose elements are to be placed in the builder
        /// @throws NullPointerException if elements is null
        public Builder(final Map<K, V> elements) {
            super(elements);
        }

        /// {@inheritDoc}
        @Override
        public Builder<K, V> self() {
            return this;
        }

        /// {@inheritDoc}
        @Override
        public Builder<K, V> copy() {
            return new Builder<>(this);
        }

        @Override
        public BreakableNavigableMap<K, V> copy(final BreakableNavigableMap<K, V> other) {
            return new BreakableNavigableMap<>(other);
        }

        /// Builds a new [BreakableNavigableMap] instance with the configured settings.
        ///
        /// @return a new BreakableNavigableMap instance
        @Override
        public BreakableNavigableMap<K, V> build(final Map<K, V> entries) {
            return new BreakableNavigableMap<>(newTreeMap(entries), new HashSet<>(breaks()),
                    new HashMap<>(methodStatuses()), permits(), isSafe());
        }
    }

    // ========== Static Factory Methods ==========

    /// Creates a BreakableNavigableMap that wraps the specified NavigableMap with the given breaks.
    ///
    /// @param <K> the type of keys maintained by the map
    /// @param <V> the type of mapped values
    /// @param navigableMap the NavigableMap to wrap
    /// @param breaks the set of breaks to apply, copied
    /// @return a new BreakableNavigableMap wrapping the specified map
    /// @throws NullPointerException if navigableMap or breaks is null
    /// @since 1.0.0
    public static <K extends @Nullable Object, V extends @Nullable Object> BreakableNavigableMap<K, V> wrap(
            final NavigableMap<K, V> navigableMap,
            final Set<Break> breaks) {
        return new BreakableNavigableMap<>(navigableMap, breaks, DEFAULT_METHOD_STATUSES, DEFAULT_PERMITS,
                DEFAULT_SAFETY);
    }

    /// Creates a BreakableNavigableMap that wraps the specified NavigableMap with the given breaks and null
    /// permissions. The map refuses a null key or value it does not permit with a `NullPointerException`; its other
    /// settings are the defaults.
    ///
    /// @param <K> the type of keys maintained by the map
    /// @param <V> the type of mapped values
    /// @param navigableMap the NavigableMap to wrap
    /// @param breaks the set of breaks to apply, copied
    /// @param permitsNullKeys whether the map permits null keys
    /// @param permitsNullValues whether the map permits null values
    /// @return a new BreakableNavigableMap wrapping the specified map
    /// @throws NullPointerException if navigableMap or breaks is null
    /// @since 1.0.0
    public static <K extends @Nullable Object, V extends @Nullable Object> BreakableNavigableMap<K, V> wrap(
            final NavigableMap<K, V> navigableMap,
            final Set<Break> breaks,
            final boolean permitsNullKeys,
            final boolean permitsNullValues) {
        int permits = DEFAULT_PERMITS & ~(PERMITS_NULL_KEYS | PERMITS_NULL_VALUES);
        if (permitsNullKeys) {
            permits |= PERMITS_NULL_KEYS;
        }
        if (permitsNullValues) {
            permits |= PERMITS_NULL_VALUES;
        }
        return new BreakableNavigableMap<>(navigableMap, breaks, DEFAULT_METHOD_STATUSES, permits, DEFAULT_SAFETY);
    }
}
