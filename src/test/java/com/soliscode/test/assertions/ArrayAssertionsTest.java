/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.assertions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import static com.soliscode.test.assertions.ArrayAssertions.assertLengthEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/// Tests of [ArrayAssertions]: `assertLengthEquals` passing and failing, and its failure message.
public class ArrayAssertionsTest {

    /// Default constructor.
    public ArrayAssertionsTest() {}

    /// `assertLengthEquals` passes for an array of the expected length, the empty array included.
    @Test
    @DisplayName("assertLengthEquals passes for an array of the expected length")
    void assertLengthEqualsPasses() {
        assertLengthEquals(0, new Object[0]);
        assertLengthEquals(3, new String[] {"a", "b", "c"});
        assertLengthEquals(2, new Integer[] {null, null});
    }

    /// `assertLengthEquals` fails for a shorter or a longer array, and its message gives both lengths.
    @Test
    @DisplayName("assertLengthEquals fails for an array of another length and gives both lengths in its message")
    void assertLengthEqualsFails() {
        AssertionFailedError shorter = assertThrows(AssertionFailedError.class,
                () -> assertLengthEquals(3, new String[] {"a", "b"}));
        assertEquals("array length ==> expected: <3> but was: <2>", shorter.getMessage());
        assertEquals(3, shorter.getExpected().getValue());
        assertEquals(2, shorter.getActual().getValue());

        AssertionFailedError longer = assertThrows(AssertionFailedError.class,
                () -> assertLengthEquals(0, new Object[] {"a"}));
        assertEquals("array length ==> expected: <0> but was: <1>", longer.getMessage());
    }

    /// `assertLengthEquals` refuses a null array.
    @Test
    @DisplayName("assertLengthEquals throws NullPointerException for a null array")
    void assertLengthEqualsOnNullArray() {
        assertThrows(NullPointerException.class, () -> assertLengthEquals(0, null));
    }
}
