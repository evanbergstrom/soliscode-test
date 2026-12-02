/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.provider;

import java.util.AbstractCollection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.AbstractTest;
import com.soliscode.test.util.RecordingSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Tests for [Providers#nullable(ObjectProvider)]: the provider of a nullable type delegates every method of
/// [ObjectProvider] to the provider it wraps, and copies `null` as `null` (#13).
@DisplayName("Tests for Providers.nullable")
public class NullableProviderTest extends AbstractTest {

    /// The number of unique instances [#BOUNDED] makes.
    private static final long LIMIT = 3;

    /// A provider of integers with a bounded number of unique instances, whose override of `uniqueSizeLimit` the
    /// nullable provider must keep.
    private static final ObjectProvider<Integer> BOUNDED = new ObjectProvider<>() {
        @Override
        public Integer defaultInstance() {
            return -1;
        }

        @Override
        public Integer createInstance(final long seed) {
            return (int) seed;
        }

        @Override
        public Integer copyInstance(final Integer other) {
            return other;
        }

        @Override
        public long uniqueSizeLimit() {
            return LIMIT;
        }
    };

    /// Default constructor.
    public NullableProviderTest() {
        super();
    }

    @Test
    @DisplayName("copyInstance(null) returns null, and copyInstance of an instance is the delegate's copy")
    void copyInstanceOfNullReturnsNull() {
        ObjectProvider<@Nullable String> provider = Providers.nullable(Providers.stringProvider());
        assertNull(provider.copyInstance(null));
        assertEquals("abc", provider.copyInstance("abc"));
    }

    @Test
    @DisplayName("defaultInstance and createInstance return the delegate's instances")
    void createInstanceReturnsDelegateInstances() {
        StringProvider strings = Providers.stringProvider();
        ObjectProvider<@Nullable String> provider = Providers.nullable(strings);
        assertEquals(strings.defaultInstance(), provider.defaultInstance());
        assertEquals(strings.createInstance(), provider.createInstance());
        assertEquals(strings.createInstance(42), provider.createInstance(42));
    }

    @Test
    @DisplayName("uniqueSizeLimit is the delegate's, not the default")
    void uniqueSizeLimitIsDelegates() {
        assertEquals(LIMIT, Providers.nullable(BOUNDED).uniqueSizeLimit());
    }

    @Test
    @DisplayName("createUniqueInstances refuses more instances than the delegate's limit")
    void createUniqueInstancesHonoursDelegateLimit() {
        ObjectProvider<@Nullable Integer> provider = Providers.nullable(BOUNDED);
        assertThrows(IllegalArgumentException.class, () -> provider.createUniqueInstances((int) LIMIT + 1));
    }

    @Test
    @DisplayName("createInstanceNotIn returns an instance the excluded collection does not hold")
    void createInstanceNotInReturnsInstanceNotExcluded() {
        ObjectProvider<@Nullable Integer> provider = Providers.nullable(BOUNDED);
        List<@Nullable Integer> excluded = Arrays.asList(null, 0, 1);
        assertEquals(2, provider.createInstanceNotIn(excluded));
    }

    @Test
    @DisplayName("createInstanceNotIn gives the delegate the excluded collection without its nulls")
    void createInstanceNotInGivesDelegateNoNulls() {
        List<Integer> seen = new ArrayList<>();
        int[] sizes = new int[1];
        ObjectProvider<Integer> iterating = new ObjectProvider<>() {
            @Override
            public Integer defaultInstance() {
                return 0;
            }

            @Override
            public Integer createInstance(final long seed) {
                return (int) seed;
            }

            @Override
            public Integer copyInstance(final Integer other) {
                return other;
            }

            @Override
            public Integer createInstanceNotIn(final Collection<Integer> excluded) {
                seen.addAll(excluded);
                sizes[0] = excluded.size();
                return 7;
            }
        };
        List<@Nullable Integer> excluded = Arrays.asList(null, 3, null, 4);
        assertEquals(7, Providers.nullable(iterating).createInstanceNotIn(excluded));
        assertEquals(List.of(3, 4), seen, "the delegate saw the excluded elements without the nulls");
        assertEquals(2, sizes[0], "the size the delegate saw counts no null");
    }

    @Test
    @DisplayName("createInstanceNotIn asks the excluded collection's own contains")
    void createInstanceNotInUsesExcludedContains() {
        ObjectProvider<@Nullable String> provider = Providers.nullable(Providers.stringProvider());
        AssertionError error = assertThrows(AssertionError.class,
                () -> provider.createInstanceNotIn(new ContainsEverything()));
        assertTrue(error.getMessage().contains("contains(Object) may be broken"), error.getMessage());
    }

    @Test
    @DisplayName("createUniqueInstances returns the delegate's instances in a list that can be changed")
    void createUniqueInstancesReturnsDelegatesInMutableList() {
        StringProvider strings = Providers.stringProvider();
        ObjectProvider<@Nullable String> provider = Providers.nullable(strings);
        List<@Nullable String> made = provider.createUniqueInstances(3);
        assertEquals(strings.createUniqueInstances(3), made);
        assertEquals(strings.createUniqueInstances(3, 7), provider.createUniqueInstances(3, 7));
        made.add(null);
        assertEquals(4, made.size());
    }

    @Test
    @DisplayName("createEqualObjects and createRandomInstances return lists of the delegate's instances")
    void createEqualAndRandomObjectsReturnDelegates() {
        StringProvider strings = Providers.stringProvider();
        ObjectProvider<@Nullable String> provider = Providers.nullable(strings);
        assertEquals(strings.createEqualObjects(2), provider.createEqualObjects(2));
        List<@Nullable String> random = provider.createRandomInstances(4);
        assertEquals(4, random.size());
        for (final @Nullable String instance : random) {
            assertNotNull(instance);
        }
    }

    @Test
    @DisplayName("equalInstanceSupplier supplies equal instances")
    void equalInstanceSupplierSuppliesEqualInstances() {
        Supplier<@Nullable String> supplier = Providers.nullable(Providers.stringProvider()).equalInstanceSupplier();
        assertEquals(supplier.get(), supplier.get());
    }

    @Test
    @DisplayName("the recording suppliers record what they supply")
    void recordingSuppliersRecordWhatTheySupply() {
        ObjectProvider<@Nullable String> provider = Providers.nullable(Providers.stringProvider());
        for (final RecordingSupplier<@Nullable String> supplier : List.of(provider.uniqueInstanceSupplier(),
                provider.uniqueInstanceSupplier(5), provider.randomInstanceSupplier())) {
            List<@Nullable String> supplied = new ArrayList<>();
            supplied.add(supplier.get());
            supplied.add(supplier.get());
            assertEquals(supplied, supplier.recorded());
        }
        RecordingSupplier<@Nullable String> unique = provider.uniqueInstanceSupplier();
        assertFalse(unique.get().equals(unique.get()), "a unique supplier supplied two equal instances");
    }

    @Test
    @DisplayName("the recorded list cannot be changed through the nullable provider's supplier")
    void recordedListIsReadOnly() {
        RecordingSupplier<@Nullable String> supplier =
                Providers.nullable(Providers.stringProvider()).uniqueInstanceSupplier();
        assertNotNull(supplier.get());
        assertThrows(UnsupportedOperationException.class, () -> supplier.recorded().add(null));
    }

    @Test
    @DisplayName("nullable(null) throws NullPointerException")
    void nullableOfNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Providers.nullable(null));
    }

    /// A collection with a `null` and an element, whose `contains` is always `true`: a broken `contains`, which
    /// [ObjectProvider#createInstanceNotIn] reports.
    private static final class ContainsEverything extends AbstractCollection<@Nullable String> {
        @Override
        public boolean contains(final @Nullable Object o) {
            return true;
        }

        @Override
        public Iterator<@Nullable String> iterator() {
            return Arrays.<@Nullable String>asList(null, "a").iterator();
        }

        @Override
        public int size() {
            return 2;
        }
    }
}
