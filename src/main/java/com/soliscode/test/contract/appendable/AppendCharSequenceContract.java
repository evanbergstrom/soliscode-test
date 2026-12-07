/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.appendable;

import java.io.IOException;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.soliscode.test.contract.support.AppendableContractSupport;

import static com.soliscode.test.contract.appendable.AppendableChecks.describe;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/// Contract for the [append(CharSequence)][Appendable#append(CharSequence)] method of an [Appendable].
///
/// It follows the Javadoc: the call appends the sequence's `char`s, a null sequence appends the four `char`s
/// `"null"`, and it returns "a reference to this `Appendable`". Every expectation is what the appendable held before
/// the call, followed by what it appends.
///
/// It reads the Javadoc more strictly in one place: "Depending on which class implements the character sequence csq,
/// the entire sequence may not be appended. For instance, if csq is a CharBuffer then the subsequence to append is
/// defined by the buffer's position and limit." This is read as what a `CharSequence` is: its `char`s are its
/// `charAt(0)` to `charAt(length() - 1)`, whatever its class. The contract appends a `String`, a `StringBuilder`, a
/// `CharBuffer` at a nonzero position and a plain sequence of its own, and expects the same `char`s from each.
///
/// It reads it more loosely in one place: the sequence is not checked for being left unchanged
/// (`CharBuffer.append(CharBuffer)` moves its source's position to the limit). Each call is given a new one, so the
/// Javadoc's "unspecified if the CharSequence is modified during the method call" never applies.
///
/// @param <T> the class under test
/// @since 0.1.8
/// @see Appendable#append(CharSequence)
public interface AppendCharSequenceContract<T extends Appendable> extends AppendableContractSupport<T> {

    /// Tests that `append(csq)` appends the `char`s of `csq`, for every content as each kind of sequence, twice to one
    /// new appendable, so that a call that replaces what was there fails.
    ///
    /// @throws IOException if the appendable throws it
    @Test
    @DisplayName("append(CharSequence) appends its chars after those already there")
    default void appendCharSequenceAppendsItsChars() throws IOException {
        for (final String s : contents()) {
            for (final AppendableChecks.Kind kind : AppendableChecks.wholeKinds()) {
                T appendable = create();
                String expected = written(appendable);
                for (int call = 1; call <= 2; call++) {
                    appendable.append(kind.make().apply(s));
                    expected += s;
                    String what = "call " + call + " of append(" + describe(s) + " as " + kind.name() + ")";
                    assertEquals(expected, written(appendable), what);
                }
            }
        }
    }

    /// Tests that `append(null)` appends `"null"`, twice to one new appendable.
    ///
    /// @throws IOException if the appendable throws it
    @Test
    @DisplayName("append(CharSequence) of null appends \"null\"")
    default void appendNullCharSequenceAppendsNull() throws IOException {
        T appendable = create();
        String expected = written(appendable);
        @Nullable CharSequence none = null;
        for (int call = 1; call <= 2; call++) {
            appendable.append(none);
            expected += "null";
            assertEquals(expected, written(appendable), "call " + call + " of append((CharSequence) null)");
        }
    }

    /// Tests that `append(csq)` returns the appendable itself, for every content, as a `String`, and for null.
    ///
    /// @throws IOException if the appendable throws it
    @Test
    @DisplayName("append(CharSequence) returns this appendable")
    default void appendCharSequenceReturnsThisAppendable() throws IOException {
        for (final String s : contents()) {
            T appendable = create();
            assertSame(appendable, appendable.append(new String(s)), () -> "append(" + describe(s) + ")");
        }
        T appendable = create();
        @Nullable CharSequence none = null;
        assertSame(appendable, appendable.append(none), "append((CharSequence) null)");
    }
}
