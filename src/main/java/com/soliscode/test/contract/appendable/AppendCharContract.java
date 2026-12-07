/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.appendable;

import java.io.IOException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.AppendableContractSupport;

import static com.soliscode.test.contract.appendable.AppendableChecks.describe;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/// Contract for the [append(char)][Appendable#append(char)] method of an [Appendable].
///
/// It follows the Javadoc: the call appends the `char`, and returns "a reference to this `Appendable`".
///
/// It reads the Javadoc more loosely in one place. A supplementary character is appended as its two `char`s, one call
/// at a time, as the Javadoc's note allows ("supplementary characters may be composed of multiple 16-bit char
/// values"), and what was written is checked only at code-point boundaries: after a high surrogate whose low one
/// follows, only after the pair. An appendable that encodes (`PrintStream`, `OutputStreamWriter`) holds a lone high
/// surrogate until its low one comes.
///
/// @param <T> the class under test
/// @since 0.1.8
/// @see Appendable#append(char)
public interface AppendCharContract<T extends Appendable> extends AppendableContractSupport<T> {

    /// Tests that `append(c)` appends `c`, for each `char` of every content in turn on one new appendable, checked at
    /// each code-point boundary.
    ///
    /// @throws IOException if the appendable throws it
    @Test
    @DisplayName("append(char) appends the char after those already there")
    default void appendCharAppendsTheChar() throws IOException {
        for (final String s : contents()) {
            T appendable = create();
            String before = written(appendable);
            for (int i = 0; i < s.length(); i++) {
                appendable.append(s.charAt(i));
                if (!AppendableChecks.splitsAPair(s, i + 1)) {
                    int end = i + 1;
                    assertEquals(before + s.substring(0, end), written(appendable),
                            () -> "append(char) of the chars of " + describe(s) + " up to index " + end);
                }
            }
        }
    }

    /// Tests that `append(c)` returns the appendable itself, for each `char` of every content.
    ///
    /// @throws IOException if the appendable throws it
    @Test
    @DisplayName("append(char) returns this appendable")
    default void appendCharReturnsThisAppendable() throws IOException {
        for (final String s : contents()) {
            T appendable = create();
            for (int i = 0; i < s.length(); i++) {
                int index = i;
                assertSame(appendable, appendable.append(s.charAt(i)),
                        () -> "append(char) of index " + index + " of " + describe(s));
            }
        }
    }
}
