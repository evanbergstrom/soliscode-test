/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.provider;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.CharBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Tests for `AppendableProviders`: the standard contents, what each factory makes and reads, and what `of` refuses.
///
/// @see AppendableProviders
@DisplayName("Tests for AppendableProviders")
public class AppendableProvidersTest {

    /// Default constructor.
    public AppendableProvidersTest() {
        super();
    }

    /// Checks that the provider makes new, empty appendables of the given class over the standard contents, and reads
    /// back what is appended.
    private static <T extends Appendable> void assertMakes(final AppendableProvider<T> provider, final Class<?> type)
            throws IOException {
        assertEquals(AppendableProviders.standardContents(), provider.contents());
        T appendable = provider.create();
        assertTrue(type.isInstance(appendable), () -> appendable.getClass() + " is not a " + type);
        assertNotSame(appendable, provider.create());
        assertEquals("", provider.written(appendable));
        appendable.append("ab").append('c');
        assertEquals("abc", provider.written(appendable));
        assertEquals("abc", provider.written(appendable), "reading does not change what it holds");
    }

    @Test
    @DisplayName("The standard contents hold the empty sequence, U+E000, a surrogate pair, and no unpaired surrogate")
    void standardContentsHoldTheCases() {
        List<String> contents = AppendableProviders.standardContents();
        assertEquals(8, contents.size());
        assertTrue(contents.contains(""));
        assertTrue(contents.contains("\uE000")); // U+E000, a private-use char
        assertTrue(contents.contains("a\uD83D\uDE00b")); // U+1F600 as a surrogate pair, between a and b
        for (final String s : contents) {
            assertTrue(s.codePoints().noneMatch(c -> c >= Character.MIN_SURROGATE && c <= Character.MAX_SURROGATE),
                    () -> "an unpaired surrogate in " + s);
        }
        assertThrows(UnsupportedOperationException.class, () -> contents.add("x"));
    }

    @Test
    @DisplayName("stringBuilders(), stringWriters() and charBuffers() make and read their classes")
    void factoriesMakeAndRead() throws IOException {
        assertMakes(AppendableProviders.stringBuilders(), StringBuilder.class);
        assertMakes(AppendableProviders.stringWriters(), StringWriter.class);
        assertMakes(AppendableProviders.charBuffers(), CharBuffer.class);
    }

    @Test
    @DisplayName("charBuffers() reads a buffer without moving its position")
    void charBuffersReadWithoutMovingThePosition() throws IOException {
        AppendableProvider<CharBuffer> provider = AppendableProviders.charBuffers();
        CharBuffer buffer = provider.create();
        buffer.append("hello");
        assertEquals("hello", provider.written(buffer));
        assertEquals(5, buffer.position());
        assertEquals(buffer.capacity(), buffer.limit());
    }

    @Test
    @DisplayName("of(factory, written, contents) copies the contents")
    void ofCopiesTheContents() {
        List<String> contents = new ArrayList<>(List.of("a", "b"));
        AppendableProvider<StringBuilder> provider = AppendableProviders.of(StringBuilder::new,
                StringBuilder::toString, contents);
        contents.clear();
        assertEquals(List.of("a", "b"), provider.contents());
    }

    @Test
    @DisplayName("of() refuses a null factory, reader, contents or content, and no contents")
    void ofRefusesBadArguments() {
        assertThrows(NullPointerException.class, () -> AppendableProviders.of(null, StringBuilder::toString));
        assertThrows(NullPointerException.class, () -> AppendableProviders.of(StringBuilder::new, null));
        assertThrows(NullPointerException.class,
                () -> AppendableProviders.of(StringBuilder::new, StringBuilder::toString, null));
        assertThrows(NullPointerException.class, () -> AppendableProviders.of(StringBuilder::new,
                StringBuilder::toString, Arrays.asList("a", null)));
        assertThrows(IllegalArgumentException.class,
                () -> AppendableProviders.of(StringBuilder::new, StringBuilder::toString, List.of()));
    }
}
