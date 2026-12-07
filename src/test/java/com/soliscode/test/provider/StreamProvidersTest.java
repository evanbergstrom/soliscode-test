/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.provider;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Tests for `StreamProviders`: the elements are copied and checked, each call makes a new stream, and a
/// collection's streams are ordered as its spliterator says.
///
/// @see StreamProviders
@DisplayName("Tests for StreamProviders")
public class StreamProvidersTest {

    /// Default constructor.
    public StreamProvidersTest() {
        super();
    }

    @Test
    @DisplayName("of(streams, elements) is ordered, copies the elements, keeps nulls, and makes a new stream each call")
    void ofCopiesTheElements() {
        List<String> elements = new ArrayList<>(Arrays.asList("a", null, "b", "a"));
        StreamProvider<String> provider = StreamProviders.of(() -> Stream.of("a", null, "b", "a"), elements);
        elements.clear();
        assertEquals(Arrays.asList("a", null, "b", "a"), provider.elements());
        assertTrue(provider.ordered());
        assertNotSame(provider.stream(), provider.stream());
        assertThrows(UnsupportedOperationException.class, () -> provider.elements().add("c"));
    }

    @Test
    @DisplayName("ofUnordered(streams, elements) is unordered")
    void ofUnorderedIsUnordered() {
        assertFalse(StreamProviders.ofUnordered(() -> Stream.of(1, 2, 3), List.of(1, 2, 3)).ordered());
    }

    @Test
    @DisplayName("stream(collection) and parallelStream(collection) give its streams, ordered as its spliterator is")
    void streamOfACollection() {
        List<Integer> list = new ArrayList<>(List.of(3, 1, 2));
        StreamProvider<Integer> sequential = StreamProviders.stream(list);
        assertEquals(List.of(3, 1, 2), sequential.elements());
        assertEquals(List.of(3, 1, 2), sequential.stream().toList());
        assertFalse(sequential.stream().isParallel());
        assertTrue(sequential.ordered());
        StreamProvider<Integer> parallel = StreamProviders.parallelStream(list);
        assertTrue(parallel.stream().isParallel());
        assertTrue(parallel.ordered());
        assertTrue(StreamProviders.stream(new LinkedHashSet<>(list)).ordered());
        Set<Integer> hashed = new HashSet<>(list);
        assertFalse(StreamProviders.stream(hashed).ordered());
        assertFalse(StreamProviders.parallelStream(hashed).ordered());
    }

    @Test
    @DisplayName("the factories refuse a null argument, and elements with fewer than three that differ")
    void factoriesCheckTheirArguments() {
        List<Integer> three = List.of(1, 2, 3);
        assertThrows(NullPointerException.class, () -> StreamProviders.of(null, three));
        assertThrows(NullPointerException.class, () -> StreamProviders.of(three::stream, null));
        assertThrows(NullPointerException.class, () -> StreamProviders.stream(null));
        assertThrows(NullPointerException.class, () -> StreamProviders.parallelStream(null));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> StreamProviders.of(() -> Stream.of(1, 2, 1), List.of(1, 2, 1)));
        assertEquals("elements has 2 distinct elements: a stream provider needs at least 3", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> StreamProviders.stream(List.of(1, 1, 1, 1)));
    }
}
