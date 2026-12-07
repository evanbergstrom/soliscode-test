/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.breakable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.CharBuffer;
import java.util.HashSet;
import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.soliscode.test.breakable.BreakableAppendable.APPEND_CHAR_RETURNS_A_COPY;
import static com.soliscode.test.breakable.BreakableAppendable.APPEND_CHAR_SEQUENCE_IGNORES_THE_POSITION;
import static com.soliscode.test.breakable.BreakableAppendable.APPEND_CHAR_SEQUENCE_REPLACES_WHAT_WAS_WRITTEN;
import static com.soliscode.test.breakable.BreakableAppendable.APPEND_CHAR_SEQUENCE_RETURNS_A_COPY;
import static com.soliscode.test.breakable.BreakableAppendable.APPEND_CHAR_TRUNCATES_TO_A_BYTE;
import static com.soliscode.test.breakable.BreakableAppendable.APPEND_NULL_APPENDS_NOTHING;
import static com.soliscode.test.breakable.BreakableAppendable.APPEND_RANGE_ALLOWS_A_NEGATIVE_END;
import static com.soliscode.test.breakable.BreakableAppendable.APPEND_RANGE_ALLOWS_A_NEGATIVE_START;
import static com.soliscode.test.breakable.BreakableAppendable.APPEND_RANGE_ALLOWS_END_PAST_THE_LENGTH;
import static com.soliscode.test.breakable.BreakableAppendable.APPEND_RANGE_ALLOWS_START_AFTER_END;
import static com.soliscode.test.breakable.BreakableAppendable.APPEND_RANGE_IGNORES_THE_POSITION;
import static com.soliscode.test.breakable.BreakableAppendable.APPEND_RANGE_OF_NULL_APPENDS_NOTHING;
import static com.soliscode.test.breakable.BreakableAppendable.APPEND_RANGE_RETURNS_A_COPY;
import static com.soliscode.test.breakable.BreakableAppendable.APPEND_RANGE_TREATS_END_AS_A_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Tests for `BreakableAppendable`: unbroken it appends as `StringBuilder` does, and each break does what its
/// description says, and only on its own method.
///
/// @see BreakableAppendable
@DisplayName("Tests for BreakableAppendable")
public class BreakableAppendableTest {

    /// No `csq`.
    private static final @Nullable CharSequence NONE = null;

    /// Default constructor.
    public BreakableAppendableTest() {
        super();
    }

    private static BreakableAppendable of(final Break... breaks) {
        return new BreakableAppendable(Set.of(breaks));
    }

    /// A `CharBuffer` over `"##abc##"` at position 2, limit 5: the sequence `"abc"`.
    private static CharBuffer positioned() {
        return CharBuffer.wrap("##abc##".toCharArray(), 2, 3);
    }

    @Test
    @DisplayName("Unbroken, it appends as StringBuilder does and returns itself")
    void unbrokenAppendsAsStringBuilderDoes() throws IOException {
        BreakableAppendable a = of();
        assertSame(a, a.append("ab"));
        assertSame(a, a.append(NONE));
        assertSame(a, a.append("xyz", 1, 3));
        assertSame(a, a.append(NONE, 1, 3));
        assertSame(a, a.append('\uE000')); // U+E000
        a.append(positioned()).append(positioned(), 1, 3);
        assertEquals("abnullyzul\uE000abcbc", a.written()); // U+E000 after the null
        assertEquals(a.written(), a.toString());
        for (final int[] r : new int[][] {{-1, 0}, {0, -1}, {1, 0}, {0, 4}}) {
            assertThrows(IndexOutOfBoundsException.class, () -> a.append("abc", r[0], r[1]));
            assertThrows(IndexOutOfBoundsException.class, () -> a.append(NONE, r[0], r[1] == 4 ? 5 : r[1]));
        }
        assertEquals("abnullyzul\uE000abcbc", a.written(), "a refused range appends nothing"); // U+E000 after the null
    }

    @Test
    @DisplayName("Its breaks are distinct, and copied from the set it is made with")
    void breaksAreDistinctAndCopied() {
        Set<Break> all = Set.of(APPEND_CHAR_SEQUENCE_REPLACES_WHAT_WAS_WRITTEN,
                APPEND_CHAR_SEQUENCE_IGNORES_THE_POSITION, APPEND_NULL_APPENDS_NOTHING,
                APPEND_CHAR_SEQUENCE_RETURNS_A_COPY, APPEND_RANGE_TREATS_END_AS_A_LENGTH,
                APPEND_RANGE_IGNORES_THE_POSITION, APPEND_RANGE_OF_NULL_APPENDS_NOTHING,
                APPEND_RANGE_ALLOWS_A_NEGATIVE_START, APPEND_RANGE_ALLOWS_A_NEGATIVE_END,
                APPEND_RANGE_ALLOWS_START_AFTER_END, APPEND_RANGE_ALLOWS_END_PAST_THE_LENGTH,
                APPEND_RANGE_RETURNS_A_COPY, APPEND_CHAR_TRUNCATES_TO_A_BYTE, APPEND_CHAR_RETURNS_A_COPY);
        assertEquals(14, all.size());
        Set<Break> breaks = new HashSet<>(Set.of(APPEND_NULL_APPENDS_NOTHING));
        BreakableAppendable a = new BreakableAppendable(breaks);
        breaks.clear();
        assertEquals(Set.of(APPEND_NULL_APPENDS_NOTHING), a.breaks());
    }

    @Test
    @DisplayName("The append(CharSequence) breaks replace, ignore the position, drop null and return a copy")
    void appendCharSequenceBreaks() throws IOException {
        assertEquals("cd", of(APPEND_CHAR_SEQUENCE_REPLACES_WHAT_WAS_WRITTEN).append("ab").append("cd").toString());
        BreakableAppendable position = of(APPEND_CHAR_SEQUENCE_IGNORES_THE_POSITION);
        position.append(positioned()).append("!");
        assertEquals("##abc!", position.written());
        BreakableAppendable none = of(APPEND_NULL_APPENDS_NOTHING);
        none.append(NONE).append("x").append(NONE, 0, 4);
        assertEquals("xnull", none.written(), "only append(CharSequence) of null drops it");
        BreakableAppendable copy = of(APPEND_CHAR_SEQUENCE_RETURNS_A_COPY);
        Appendable returned = copy.append("ab");
        assertNotSame(copy, returned);
        assertEquals("ab", returned.toString());
        assertEquals("ab", copy.written());
        assertSame(copy, copy.append('c'));
    }

    @Test
    @DisplayName("The append(CharSequence, int, int) breaks append the wrong range, or nothing, or return a copy")
    void appendRangeBreaks() throws IOException {
        BreakableAppendable length = of(APPEND_RANGE_TREATS_END_AS_A_LENGTH);
        length.append("hello", 0, 2).append("hello", 1, 2).append(NONE, 1, 2);
        assertEquals("heelu", length.written(), "from 0 it is right; null is not reached");
        assertThrows(IndexOutOfBoundsException.class, () -> length.append("hello", 1, 6));
        BreakableAppendable position = of(APPEND_RANGE_IGNORES_THE_POSITION);
        position.append(positioned(), 1, 3).append("abc", 1, 3);
        assertEquals("#abc", position.written());
        BreakableAppendable none = of(APPEND_RANGE_OF_NULL_APPENDS_NOTHING);
        none.append(NONE, 1, 3).append(NONE);
        assertEquals("null", none.written());
        assertThrows(IndexOutOfBoundsException.class, () -> none.append(NONE, 0, 5));
        BreakableAppendable copy = of(APPEND_RANGE_RETURNS_A_COPY);
        assertNotSame(copy, copy.append("abc", 0, 2));
        assertEquals("ab", copy.written());
    }

    @Test
    @DisplayName("Each bounds break accepts only its own out-of-bounds index")
    void appendRangeBoundsBreaks() throws IOException {
        assertEquals("ab", of(APPEND_RANGE_ALLOWS_A_NEGATIVE_START).append("abc", -1, 2).toString());
        assertEquals("", of(APPEND_RANGE_ALLOWS_A_NEGATIVE_END).append("abc", 0, -1).toString());
        assertEquals("", of(APPEND_RANGE_ALLOWS_START_AFTER_END).append("abc", 2, 1).toString());
        assertEquals("bc", of(APPEND_RANGE_ALLOWS_END_PAST_THE_LENGTH).append("abc", 1, 9).toString());
        assertEquals("nu", of(APPEND_RANGE_ALLOWS_A_NEGATIVE_START).append(NONE, -1, 2).toString());
        assertThrows(IndexOutOfBoundsException.class,
                () -> of(APPEND_RANGE_ALLOWS_A_NEGATIVE_START).append("abc", 0, -1));
        assertThrows(IndexOutOfBoundsException.class,
                () -> of(APPEND_RANGE_ALLOWS_A_NEGATIVE_START).append("abc", -1, 4));
        assertThrows(IndexOutOfBoundsException.class,
                () -> of(APPEND_RANGE_ALLOWS_A_NEGATIVE_END).append("abc", -1, -1));
        assertThrows(IndexOutOfBoundsException.class,
                () -> of(APPEND_RANGE_ALLOWS_START_AFTER_END).append("abc", 4, 1));
        assertThrows(IndexOutOfBoundsException.class,
                () -> of(APPEND_RANGE_ALLOWS_END_PAST_THE_LENGTH).append("abc", 2, 1));
    }

    @Test
    @DisplayName("The append(char) breaks truncate to a byte and return a copy")
    void appendCharBreaks() throws IOException {
        BreakableAppendable truncates = of(APPEND_CHAR_TRUNCATES_TO_A_BYTE);
        truncates.append('é').append('\uE041').append("\uE041"); // U+E041, whose low byte is A
        assertEquals("éA\uE041", truncates.written()); // U+E041 by append(CharSequence)
        BreakableAppendable copy = of(APPEND_CHAR_RETURNS_A_COPY);
        assertNotSame(copy, copy.append('a'));
        assertEquals("a", copy.written());
        assertSame(copy, copy.append("b"));
    }

    @Test
    @DisplayName("It is serializable, with its breaks and what it holds")
    void serializable() throws IOException, ClassNotFoundException {
        BreakableAppendable a = of(APPEND_NULL_APPENDS_NOTHING);
        a.append("ab");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(a);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            BreakableAppendable copy = (BreakableAppendable) in.readObject();
            assertEquals("ab", copy.written());
            assertTrue(copy.hasBreak(APPEND_NULL_APPENDS_NOTHING));
        }
    }
}
