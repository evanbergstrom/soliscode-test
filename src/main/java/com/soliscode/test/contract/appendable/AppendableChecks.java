/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.appendable;

import java.nio.CharBuffer;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/// What the appendable contracts share: the kinds of `CharSequence` they append, each holding a content's `char`s;
/// whether an index splits a surrogate pair; and the form a failure message gives a content.
final class AppendableChecks {

    /// A `String`, a new object.
    static final Kind STRING = new Kind("a String", String::new);

    /// A `StringBuilder`.
    static final Kind STRING_BUILDER = new Kind("a StringBuilder", StringBuilder::new);

    /// A `CharBuffer` at a nonzero position: the content between two `char`s on each side, which its position and
    /// limit leave out, the Javadoc's own example of a sequence whose position matters.
    static final Kind POSITIONED_CHAR_BUFFER = new Kind("a CharBuffer at position 2",
            s -> CharBuffer.wrap(("##" + s + "##").toCharArray(), 2, s.length()));

    /// A `CharBuffer` at position 0, over an array of the content alone.
    static final Kind CHAR_BUFFER = new Kind("a CharBuffer at position 0", s -> CharBuffer.wrap(s.toCharArray()));

    /// A sequence of the contract's own, with only the four abstract methods of `CharSequence`.
    static final Kind PLAIN = new Kind("a plain CharSequence", Plain::new);

    private AppendableChecks() { }

    /// A kind of `CharSequence` to append, and how to make one holding a content's `char`s.
    ///
    /// @param name what a failure message calls it
    /// @param make makes a new one of a content
    record Kind(String name, Function<String, CharSequence> make) {
    }

    /// The kinds `append(csq)` appends: each whole, the `CharBuffer` at a nonzero position.
    ///
    /// @return the kinds
    static List<Kind> wholeKinds() {
        return List.of(STRING, STRING_BUILDER, POSITIONED_CHAR_BUFFER, PLAIN);
    }

    /// The kinds `append(csq, start, end)` appends from.
    ///
    /// @param positioned whether the class reads a `CharBuffer` from its position, so that the buffer may be at a
    ///                   nonzero one
    /// @return the kinds
    static List<Kind> rangeKinds(final boolean positioned) {
        return List.of(STRING, STRING_BUILDER, positioned ? POSITIONED_CHAR_BUFFER : CHAR_BUFFER, PLAIN);
    }

    /// Whether index `i` of a content falls between a surrogate pair's two `char`s, so that a range starting or
    /// ending there would append an unpaired surrogate.
    ///
    /// @param s the content
    /// @param i an index in `[0, s.length()]`
    /// @return whether it splits a pair
    static boolean splitsAPair(final String s, final int i) {
        return i > 0 && i < s.length() && Character.isHighSurrogate(s.charAt(i - 1))
                && Character.isLowSurrogate(s.charAt(i));
    }

    /// A content as a failure message gives it: quoted, with every `char` that is not printable ASCII, and the
    /// backslash and quote, written as a Java escape (a backslash, `u` and four hexadecimal digits).
    ///
    /// @param s the content
    /// @return its description
    static String describe(final String s) {
        StringBuilder b = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= ' ' && c <= '~' && c != '\\' && c != '"') {
                b.append(c);
            } else {
                b.append(String.format(Locale.ROOT, "\\u%04X", (int) c));
            }
        }
        return b.append('"').toString();
    }

    /// A sequence over a `String` that implements only the four abstract methods of `CharSequence`.
    private static final class Plain implements CharSequence {
        private final String chars;

        Plain(final String charsArg) {
            this.chars = charsArg;
        }

        @Override
        public int length() {
            return chars.length();
        }

        @Override
        public char charAt(final int index) {
            return chars.charAt(index);
        }

        @Override
        public CharSequence subSequence(final int start, final int end) {
            return new Plain(chars.substring(start, end));
        }

        @Override
        public String toString() {
            return chars;
        }
    }
}
