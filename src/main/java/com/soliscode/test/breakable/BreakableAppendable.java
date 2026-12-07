/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.breakable;

import java.io.Serial;
import java.nio.CharBuffer;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.jspecify.annotations.Nullable;

/// An appendable that can be broken in well-defined ways, to show that
/// [com.soliscode.test.contract.appendable.AppendableContract] can fail.
///
/// It appends to a `StringBuilder` of its own, which [#written()] and `toString()` give. Unbroken, each `append` is
/// that `StringBuilder`'s, each method on its own, so that a break reaches only its method. It is made with its
/// constructor, and has no builder.
///
/// # Breaks
/// The breaks that are supported for this class are listed in the description of the method that they impact.
///
/// ## Thread Safety
/// None, as `StringBuilder`'s: it must not be shared between threads without a lock of the caller's. Its breaks are a
/// copy of the set it was made with, which `addBreak` changes, unsynchronized.
///
/// ## Serialization
/// It is serializable, as every breakable is, with what it holds.
///
/// @since 0.1.8
/// @see Appendable
public class BreakableAppendable extends AbstractBreakable implements Appendable {

    /// **Purpose:** `append(CharSequence)` replaces what was written, where [Appendable#append(CharSequence)]
    /// appends to it.
    ///
    /// **Effect:** for a `csq` not null, what it holds is emptied before the `char`s of `csq` are appended.
    ///
    /// **Affected Methods:** [#append(CharSequence)]
    public static final Break APPEND_CHAR_SEQUENCE_REPLACES_WHAT_WAS_WRITTEN =
            new Break("append(CharSequence) replaces what was written");

    /// **Purpose:** `append(CharSequence)` ignores a `CharBuffer`'s position, where [Appendable#append(CharSequence)]
    /// says the buffer's position and limit define what is appended.
    ///
    /// **Effect:** a `CharBuffer` `csq` is appended from index 0 to its limit: a `duplicate()` of it, rewound.
    ///
    /// **Affected Methods:** [#append(CharSequence)]
    public static final Break APPEND_CHAR_SEQUENCE_IGNORES_THE_POSITION =
            new Break("append(CharSequence) appends a CharBuffer from index 0");

    /// **Purpose:** `append(CharSequence)` of null appends nothing, where [Appendable#append(CharSequence)] appends
    /// `"null"`.
    ///
    /// **Effect:** `append(null)` appends nothing.
    ///
    /// **Affected Methods:** [#append(CharSequence)]
    public static final Break APPEND_NULL_APPENDS_NOTHING =
            new Break("append(CharSequence) of null appends nothing");

    /// **Purpose:** `append(CharSequence)` returns another appendable, where [Appendable#append(CharSequence)]
    /// returns this one.
    ///
    /// **Effect:** it appends as documented, then returns a new `StringBuilder` of what it holds.
    ///
    /// **Affected Methods:** [#append(CharSequence)]
    public static final Break APPEND_CHAR_SEQUENCE_RETURNS_A_COPY =
            new Break("append(CharSequence) returns a copy");

    /// **Purpose:** `append(CharSequence, int, int)` reads its third argument as a length, where
    /// [Appendable#append(CharSequence, int, int)] takes an end index.
    ///
    /// **Effect:** for a `csq` not null, the bounds are checked as documented; then the `char`s from `start` to
    /// `min(start + end, length) - 1` are appended. From `start` 0 it is right.
    ///
    /// **Affected Methods:** [#append(CharSequence, int, int)]
    public static final Break APPEND_RANGE_TREATS_END_AS_A_LENGTH =
            new Break("append(CharSequence, int, int) treats its end as a length");

    /// **Purpose:** `append(CharSequence, int, int)` reads a `CharBuffer` from its absolute index, where
    /// [Appendable#append(CharSequence, int, int)] behaves as `append(csq.subSequence(start, end))`, which is relative
    /// to the buffer's position. JDK 25's `CharBuffer` has this fault.
    ///
    /// **Effect:** for a `CharBuffer` `csq`, the bounds are checked as documented; then the `char`s at its absolute
    /// indexes `start` to `end - 1` are appended (a `duplicate()` of it, rewound).
    ///
    /// **Affected Methods:** [#append(CharSequence, int, int)]
    public static final Break APPEND_RANGE_IGNORES_THE_POSITION =
            new Break("append(CharSequence, int, int) reads a CharBuffer from its absolute index");

    /// **Purpose:** `append(CharSequence, int, int)` of null appends nothing, where
    /// [Appendable#append(CharSequence, int, int)] appends as if `csq` were `"null"`.
    ///
    /// **Effect:** for a null `csq`, the bounds are checked as for `"null"`; then nothing is appended.
    ///
    /// **Affected Methods:** [#append(CharSequence, int, int)]
    public static final Break APPEND_RANGE_OF_NULL_APPENDS_NOTHING =
            new Break("append(CharSequence, int, int) of null appends nothing");

    /// **Purpose:** `append(CharSequence, int, int)` accepts a negative `start`, where
    /// [Appendable#append(CharSequence, int, int)] throws [IndexOutOfBoundsException].
    ///
    /// **Effect:** where `start < 0` and `end` is in `[0, length]`, `start` is taken as 0.
    ///
    /// **Affected Methods:** [#append(CharSequence, int, int)]
    public static final Break APPEND_RANGE_ALLOWS_A_NEGATIVE_START =
            new Break("append(CharSequence, int, int) takes a negative start as zero");

    /// **Purpose:** `append(CharSequence, int, int)` accepts a negative `end`, where
    /// [Appendable#append(CharSequence, int, int)] throws [IndexOutOfBoundsException].
    ///
    /// **Effect:** where `end < 0` and `start` is in `[0, length]`, it appends nothing.
    ///
    /// **Affected Methods:** [#append(CharSequence, int, int)]
    public static final Break APPEND_RANGE_ALLOWS_A_NEGATIVE_END =
            new Break("append(CharSequence, int, int) of a negative end appends nothing");

    /// **Purpose:** `append(CharSequence, int, int)` accepts a `start` after `end`, where
    /// [Appendable#append(CharSequence, int, int)] throws [IndexOutOfBoundsException].
    ///
    /// **Effect:** where `start > end` and both are in `[0, length]`, it appends nothing.
    ///
    /// **Affected Methods:** [#append(CharSequence, int, int)]
    public static final Break APPEND_RANGE_ALLOWS_START_AFTER_END =
            new Break("append(CharSequence, int, int) of a start after the end appends nothing");

    /// **Purpose:** `append(CharSequence, int, int)` accepts an `end` past the length, where
    /// [Appendable#append(CharSequence, int, int)] throws [IndexOutOfBoundsException].
    ///
    /// **Effect:** where `end > length` and `start` is in `[0, length]`, `end` is taken as `length`.
    ///
    /// **Affected Methods:** [#append(CharSequence, int, int)]
    public static final Break APPEND_RANGE_ALLOWS_END_PAST_THE_LENGTH =
            new Break("append(CharSequence, int, int) clamps an end past the length");

    /// **Purpose:** `append(CharSequence, int, int)` returns another appendable, where
    /// [Appendable#append(CharSequence, int, int)] returns this one.
    ///
    /// **Effect:** it appends as documented, then returns a new `StringBuilder` of what it holds.
    ///
    /// **Affected Methods:** [#append(CharSequence, int, int)]
    public static final Break APPEND_RANGE_RETURNS_A_COPY =
            new Break("append(CharSequence, int, int) returns a copy");

    /// **Purpose:** `append(char)` keeps only the low byte of the `char`, as a Latin-1 writer might, where
    /// [Appendable#append(char)] appends the `char`.
    ///
    /// **Effect:** it appends `(char) (c & 0xFF)`: right up to U+00FF, wrong above it, the surrogates included.
    ///
    /// **Affected Methods:** [#append(char)]
    public static final Break APPEND_CHAR_TRUNCATES_TO_A_BYTE =
            new Break("append(char) truncates the char to a byte");

    /// **Purpose:** `append(char)` returns another appendable, where [Appendable#append(char)] returns this one.
    ///
    /// **Effect:** it appends as documented, then returns a new `StringBuilder` of what it holds.
    ///
    /// **Affected Methods:** [#append(char)]
    public static final Break APPEND_CHAR_RETURNS_A_COPY =
            new Break("append(char) returns a copy");

    @Serial
    private static final long serialVersionUID = 1L;

    /// What `null` appends as.
    private static final String NULL = "null";

    /// What was appended.
    private final StringBuilder chars = new StringBuilder();

    /// Creates an empty `BreakableAppendable` with the given breaks.
    ///
    /// @param breaks the set of breaks to apply, copied
    public BreakableAppendable(final Set<Break> breaks) {
        super(breaks, Map.of(), false);
    }

    /// Returns the `char`s appended to it.
    ///
    /// @return what was written
    public String written() {
        return chars.toString();
    }

    /// Returns the `char`s appended to it, as [#written()] does.
    ///
    /// @return what was written
    @Override
    public String toString() {
        return written();
    }

    /// Implements [Appendable#append(CharSequence)]: `StringBuilder`'s.
    ///
    /// # Breaks
    /// - [#APPEND_CHAR_SEQUENCE_REPLACES_WHAT_WAS_WRITTEN]
    /// - [#APPEND_CHAR_SEQUENCE_IGNORES_THE_POSITION]
    /// - [#APPEND_NULL_APPENDS_NOTHING]
    /// - [#APPEND_CHAR_SEQUENCE_RETURNS_A_COPY]
    ///
    /// @param csq the sequence to append; if null, `"null"` is appended
    /// @return this appendable, unless broken
    @Override
    public Appendable append(final @Nullable CharSequence csq) {
        if (csq == null) {
            if (!hasBreak(APPEND_NULL_APPENDS_NOTHING)) {
                chars.append(NULL);
            }
        } else {
            if (hasBreak(APPEND_CHAR_SEQUENCE_REPLACES_WHAT_WAS_WRITTEN)) {
                chars.setLength(0);
            }
            if (csq instanceof CharBuffer cb && hasBreak(APPEND_CHAR_SEQUENCE_IGNORES_THE_POSITION)) {
                chars.append(cb.duplicate().rewind());
            } else {
                chars.append(csq);
            }
        }
        return returned(APPEND_CHAR_SEQUENCE_RETURNS_A_COPY);
    }

    /// Implements [Appendable#append(CharSequence, int, int)]: `StringBuilder`'s.
    ///
    /// # Breaks
    /// - [#APPEND_RANGE_TREATS_END_AS_A_LENGTH]
    /// - [#APPEND_RANGE_IGNORES_THE_POSITION]
    /// - [#APPEND_RANGE_OF_NULL_APPENDS_NOTHING]
    /// - [#APPEND_RANGE_ALLOWS_A_NEGATIVE_START]
    /// - [#APPEND_RANGE_ALLOWS_A_NEGATIVE_END]
    /// - [#APPEND_RANGE_ALLOWS_START_AFTER_END]
    /// - [#APPEND_RANGE_ALLOWS_END_PAST_THE_LENGTH]
    /// - [#APPEND_RANGE_RETURNS_A_COPY]
    ///
    /// @param csq   the sequence to append from; if null, as if it were `"null"`
    /// @param start the index of the first `char` to append
    /// @param end   the index after the last `char` to append
    /// @return this appendable, unless broken
    /// @throws IndexOutOfBoundsException if `start` or `end` is negative, `start` is greater than `end`, or `end` is
    ///         greater than the length of `csq`, unless broken
    @Override
    public Appendable append(final @Nullable CharSequence csq, final int start, final int end) {
        CharSequence source = csq == null ? NULL : csq;
        int n = source.length();
        int from = start;
        int to = end;
        if (start < 0 && inRange(end, n) && hasBreak(APPEND_RANGE_ALLOWS_A_NEGATIVE_START)) {
            from = 0;
        } else if (allowsAnEmptyRange(start, end, n)) {
            return returned(APPEND_RANGE_RETURNS_A_COPY);
        } else if (end > n && inRange(start, n) && hasBreak(APPEND_RANGE_ALLOWS_END_PAST_THE_LENGTH)) {
            to = n;
        }
        Objects.checkFromToIndex(from, to, n);
        if (csq == null && hasBreak(APPEND_RANGE_OF_NULL_APPENDS_NOTHING)) {
            return returned(APPEND_RANGE_RETURNS_A_COPY);
        }
        if (csq != null && hasBreak(APPEND_RANGE_TREATS_END_AS_A_LENGTH)) {
            to = (int) Math.min((long) from + to, n);
        }
        if (csq instanceof CharBuffer cb && hasBreak(APPEND_RANGE_IGNORES_THE_POSITION)) {
            chars.append(cb.duplicate().rewind(), from, to);
        } else {
            chars.append(source, from, to);
        }
        return returned(APPEND_RANGE_RETURNS_A_COPY);
    }

    /// Implements [Appendable#append(char)]: `StringBuilder`'s.
    ///
    /// # Breaks
    /// - [#APPEND_CHAR_TRUNCATES_TO_A_BYTE]
    /// - [#APPEND_CHAR_RETURNS_A_COPY]
    ///
    /// @param c the `char` to append
    /// @return this appendable, unless broken
    @Override
    public Appendable append(final char c) {
        chars.append(hasBreak(APPEND_CHAR_TRUNCATES_TO_A_BYTE) ? (char) (c & 0xFF) : c);
        return returned(APPEND_CHAR_RETURNS_A_COPY);
    }

    /// What an `append` returns: this appendable, or, with the given break, a new `StringBuilder` of what it holds.
    private Appendable returned(final Break copy) {
        return hasBreak(copy) ? new StringBuilder(chars) : this;
    }

    /// Whether [#APPEND_RANGE_ALLOWS_A_NEGATIVE_END] or [#APPEND_RANGE_ALLOWS_START_AFTER_END] applies to the range
    /// `[start, end)` of a sequence of length `n`, so that nothing is appended.
    private boolean allowsAnEmptyRange(final int start, final int end, final int n) {
        if (end < 0 && inRange(start, n)) {
            return hasBreak(APPEND_RANGE_ALLOWS_A_NEGATIVE_END);
        }
        return start > end && inRange(start, n) && inRange(end, n) && hasBreak(APPEND_RANGE_ALLOWS_START_AFTER_END);
    }

    /// Whether `i` is in `[0, n]`.
    private static boolean inRange(final int i, final int n) {
        return 0 <= i && i <= n;
    }
}
