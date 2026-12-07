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
import static org.junit.jupiter.api.Assertions.assertThrows;

/// Contract for the [append(CharSequence, int, int)][Appendable#append(CharSequence, int, int)] method of an
/// [Appendable].
///
/// It follows the Javadoc: with `csq` not null, the call "behaves in exactly the same way as" `append(csq.subSequence(
/// start, end))`, so it appends the `char`s of `csq` from `start` to `end - 1`; a null `csq` appends "as if csq
/// contained the four characters "null""; it throws [IndexOutOfBoundsException] "If start or end are negative, start
/// is greater than end, or end is greater than csq.length()"; and it returns "a reference to this `Appendable`".
///
/// It reads the Javadoc more strictly in one place, as [AppendCharSequenceContract] does: a sequence's `char`s are its
/// `charAt(0)` to `charAt(length() - 1)`, whatever its class, and `start` and `end` are indexes of them. It appends
/// from a `String`, a `StringBuilder`, a `CharBuffer` at a nonzero position and a plain sequence of its own. A class
/// that reads a `CharBuffer` from the buffer's absolute index instead, as JDK 25's `CharBuffer` does, opts out through
/// [AppendableContractSupport#appendRangeReadsACharBufferFromItsPosition()], and is then given a `CharBuffer` at
/// position 0.
///
/// It reads it more loosely in three places:
/// - What a refused call leaves in the appendable is not checked, nor which exception comes first where a call breaks
///   several rules. A refused range throws from `csq.subSequence`, and the Javadoc leaves the contents unspecified
///   where "an exception is thrown when accessing the CharSequence".
/// - `csq` is not checked for being left unchanged; each call is given a new one.
/// - Only valid Unicode is appended, as the Javadoc asks of the caller: a range whose `start` or `end` falls between a
///   surrogate pair's two `char`s is not appended.
///
/// @param <T> the class under test
/// @since 0.1.8
/// @see Appendable#append(CharSequence, int, int)
public interface AppendRangeContract<T extends Appendable> extends AppendableContractSupport<T> {

    /// Tests that `append(csq, start, end)` appends the `char`s of `csq` from `start` to `end - 1`, for every
    /// `0 <= start <= end <= length` that does not split a surrogate pair, of every content as each kind of sequence,
    /// all appended in turn to one new appendable per content and kind.
    ///
    /// @throws IOException if the appendable throws it
    @Test
    @DisplayName("append(CharSequence, int, int) appends the chars from start to end - 1")
    default void appendRangeAppendsTheCharsFromStartToEnd() throws IOException {
        boolean positioned = appendRangeReadsACharBufferFromItsPosition();
        for (final String s : contents()) {
            for (final AppendableChecks.Kind kind : AppendableChecks.rangeKinds(positioned)) {
                T appendable = create();
                String expected = written(appendable);
                for (int start = 0; start <= s.length(); start++) {
                    for (int end = start; end <= s.length(); end++) {
                        if (AppendableChecks.splitsAPair(s, start) || AppendableChecks.splitsAPair(s, end)) {
                            continue;
                        }
                        appendable.append(kind.make().apply(s), start, end);
                        expected += s.substring(start, end);
                        assertEquals(expected, written(appendable), "append(" + describe(s) + " as " + kind.name()
                                + ", " + start + ", " + end + ")");
                    }
                }
            }
        }
    }

    /// Tests that `append(null, start, end)` appends the `char`s of `"null"` from `start` to `end - 1`, for every
    /// range of it, all appended in turn to one new appendable.
    ///
    /// @throws IOException if the appendable throws it
    @Test
    @DisplayName("append(CharSequence, int, int) of null appends the chars of \"null\"")
    default void appendRangeOfNullAppendsTheCharsOfNull() throws IOException {
        T appendable = create();
        String expected = written(appendable);
        @Nullable CharSequence none = null;
        for (int start = 0; start <= 4; start++) {
            for (int end = start; end <= 4; end++) {
                appendable.append(none, start, end);
                expected += "null".substring(start, end);
                assertEquals(expected, written(appendable), "append(null, " + start + ", " + end + ")");
            }
        }
    }

    /// Tests that `append(csq, start, end)` throws [IndexOutOfBoundsException] for a negative `start` `(-1, 0)`, a
    /// negative `end` `(0, -1)`, a `start` after `end` `(1, 0)`, and an `end` past the length `(0, length + 1)`, for
    /// every content, as a `String`, and for null, whose length is 4.
    @Test
    @DisplayName("append(CharSequence, int, int) out of bounds throws IndexOutOfBoundsException")
    default void appendRangeOutOfBoundsThrowsIndexOutOfBoundsException() {
        for (final String s : contents()) {
            assertOutOfBounds(new String(s), s.length(), describe(s));
        }
        assertOutOfBounds(null, 4, "null");
    }

    /// Tests that `append(csq, start, end)` returns the appendable itself, for every content, as a `String`, over
    /// its whole length, and for null.
    ///
    /// @throws IOException if the appendable throws it
    @Test
    @DisplayName("append(CharSequence, int, int) returns this appendable")
    default void appendRangeReturnsThisAppendable() throws IOException {
        for (final String s : contents()) {
            T appendable = create();
            assertSame(appendable, appendable.append(new String(s), 0, s.length()),
                    () -> "append(" + describe(s) + ", 0, " + s.length() + ")");
        }
        T appendable = create();
        @Nullable CharSequence none = null;
        assertSame(appendable, appendable.append(none, 0, 4), "append(null, 0, 4)");
    }

    /// Asserts that each out-of-bounds range of `csq` throws [IndexOutOfBoundsException], each on a new appendable.
    private void assertOutOfBounds(final @Nullable CharSequence csq, final int length, final String description) {
        int[][] ranges = {{-1, 0}, {0, -1}, {1, 0}, {0, length + 1}};
        for (final int[] r : ranges) {
            T appendable = create();
            assertThrows(IndexOutOfBoundsException.class, () -> appendable.append(csq, r[0], r[1]),
                    () -> "append(" + description + ", " + r[0] + ", " + r[1] + ")");
        }
    }
}
