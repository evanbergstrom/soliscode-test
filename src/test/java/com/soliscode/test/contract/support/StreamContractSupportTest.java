/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.support;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import com.soliscode.test.contract.stream.StreamContract;
import com.soliscode.test.provider.StreamProvider;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Tests for `StreamContractSupport`: its checks of a hand-written provider, which blame the provider, and its
/// defaults.
///
/// @see StreamContractSupport
@DisplayName("Tests for StreamContractSupport")
public class StreamContractSupportTest {

    /// Default constructor.
    public StreamContractSupportTest() {
        super();
    }

    /// A contract on a provider, with the support's defaults.
    private static <T> StreamContract<T> bare(final StreamProvider<T> provider) {
        return () -> provider;
    }

    /// A provider of a stream and elements, either of which may be null, and unordered.
    // NullAway: the provider gives null on purpose, to test that the support blames it.
    @SuppressWarnings("NullAway")
    private static StreamProvider<Integer> handWritten(final @Nullable Stream<Integer> stream,
                                                       final @Nullable List<Integer> elements) {
        return new StreamProvider<>() {
            @Override
            public Stream<Integer> stream() {
                return stream;
            }

            @Override
            public List<Integer> elements() {
                return elements;
            }

            @Override
            public boolean ordered() {
                return false;
            }
        };
    }

    @Test
    @DisplayName("stream(), elements() and ordered() give the provider's, and the claims are false by default")
    void givesTheProvidersValues() {
        Stream<Integer> stream = Stream.of(1, 2, 3);
        StreamContract<Integer> contract = bare(handWritten(stream, Arrays.asList(1, null, 2, 3)));
        assertEquals(stream, contract.stream());
        assertEquals(Arrays.asList(1, null, 2, 3), contract.elements());
        assertFalse(contract.ordered());
        assertFalse(contract.streamDetectsReuse());
        assertFalse(contract.closeRunsHandlersOnce());
    }

    @Test
    @DisplayName("a provider that gives no stream or no elements, or too few distinct, is blamed")
    void blamesABadProvider() {
        AssertionFailedError noStream = assertThrows(AssertionFailedError.class,
                () -> bare(handWritten(null, List.of(1, 2, 3))).stream());
        assertEquals("the stream provider is at fault: it gave no stream", noStream.getMessage());
        AssertionFailedError noElements = assertThrows(AssertionFailedError.class,
                () -> bare(handWritten(Stream.of(1), null)).elements());
        assertEquals("the stream provider is at fault: it gave no elements", noElements.getMessage());
        AssertionFailedError tooFew = assertThrows(AssertionFailedError.class,
                () -> bare(handWritten(Stream.of(1), List.of(1, 2, 2, 1))).elements());
        assertTrue(tooFew.getMessage().contains("its elements have 2 distinct, and a stream contract needs at least "
                + StreamContractSupport.MINIMUM_DISTINCT), tooFew.getMessage());
    }
}
