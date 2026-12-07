/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.provider;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/// Tests for `CollectorProviders`: the lists are copied and checked, and the collector is given back.
///
/// @see CollectorProviders
@DisplayName("Tests for CollectorProviders")
public class CollectorProvidersTest {

    /// Default constructor.
    public CollectorProvidersTest() {
        super();
    }

    @Test
    @DisplayName("of(collector, elements) gives the collector, and a copy of the elements for both tests")
    void ofCopiesTheElements() {
        Collector<Integer, ?, List<Integer>> collector = Collectors.toList();
        List<Integer> elements = new ArrayList<>(List.of(1, 2, 3));
        CollectorProvider<Integer, List<Integer>> provider = CollectorProviders.of(collector, elements);
        elements.add(4);
        assertSame(collector, provider.collector());
        assertEquals(List.of(1, 2, 3), provider.elements());
        assertEquals(List.of(1, 2, 3), provider.concurrentElements());
        assertThrows(UnsupportedOperationException.class, () -> provider.elements().add(5));
    }

    @Test
    @DisplayName("of(collector, elements, concurrentElements) copies each list, and keeps nulls")
    void ofKeepsNulls() {
        List<String> concurrent = new ArrayList<>(Arrays.asList("x", null, "y"));
        CollectorProvider<String, List<String>> provider = CollectorProviders.of(Collectors.toList(),
                Arrays.asList("a", null), concurrent);
        concurrent.clear();
        assertEquals(Arrays.asList("a", null), provider.elements());
        assertEquals(Arrays.asList("x", null, "y"), provider.concurrentElements());
    }

    @Test
    @DisplayName("of refuses a null collector or list, and a list of fewer than two elements")
    void ofChecksItsArguments() {
        List<Integer> two = List.of(1, 2);
        assertThrows(NullPointerException.class, () -> CollectorProviders.of(null, two));
        assertThrows(NullPointerException.class, () -> CollectorProviders.of(Collectors.toList(), null));
        assertThrows(NullPointerException.class, () -> CollectorProviders.of(Collectors.toList(), two, null));
        assertThrows(IllegalArgumentException.class, () -> CollectorProviders.of(Collectors.toList(), List.of(1)));
        assertThrows(IllegalArgumentException.class,
                () -> CollectorProviders.of(Collectors.toList(), two, List.of(1)));
    }
}
