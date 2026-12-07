/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.provider;

import java.io.StringWriter;
import java.nio.CharBuffer;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

/// Factory methods for [AppendableProvider]s: of a factory and a reader over the standard contents or given ones,
/// and of `StringBuilder`, `StringWriter` and `CharBuffer`.
///
/// @since 0.1.8
/// @see AppendableProvider
public final class AppendableProviders {

    /// The capacity of [#charBuffers()]' buffers: more than the standard contents need, the most being `"hello,
    /// world"`'s 364 `char`s from every range, as a `String`, a `StringBuilder`, a `CharBuffer` and a plain sequence
    /// each on a new buffer.
    private static final int CHAR_BUFFER_CAPACITY = 4096;

    /// The standard contents, as [#standardContents()] lists them.
    private static final List<String> STANDARD_CONTENTS = List.of(
            "", "a", "hello, world", "é", "\u0000",
            "\uE000", // U+E000: a private-use char above the surrogates
            "\uD83D\uDE00", "a\uD83D\uDE00b"); // U+1F600 as a surrogate pair, alone and between "a" and "b"

    private AppendableProviders() { }

    /// Returns the standard contents, in this order. Each is there for a fault:
    /// - `""`: nothing to append;
    /// - `"a"`: one `char`, the smallest range with an out-of-bounds index on each side;
    /// - `"hello, world"`: several `char`s, for the sub-ranges;
    /// - `"é"` (U+00E9): a `char` above ASCII that fits in a byte;
    /// - U+0000: the least `char`, which an appendable that ends at `'\0'` mistakes;
    /// - U+E000, a private-use `char` above the surrogates, which does not fit in a byte;
    /// - U+1F600, a surrogate pair, alone and between `"a"` and `"b"`, with ranges either side of it.
    ///
    /// Each is valid Unicode, as [Appendable] asks of what is appended.
    ///
    /// @return the standard contents, unmodifiable
    public static List<String> standardContents() {
        return STANDARD_CONTENTS;
    }

    /// A provider of the given factory and reader over the standard contents. A reader that must flush, and so may
    /// throw [java.io.IOException], implements [AppendableProvider] itself, or wraps the exception in
    /// [java.io.UncheckedIOException].
    ///
    /// @param factory makes a new appendable of the class under test
    /// @param written gives the `char`s an appendable holds, without changing them
    /// @param <T> the class under test
    /// @return the provider
    /// @throws NullPointerException if `factory` or `written` is null
    public static <T extends Appendable> AppendableProvider<T> of(final Supplier<T> factory,
                                                                  final Function<T, String> written) {
        return of(factory, written, STANDARD_CONTENTS);
    }

    /// A provider of the given factory and reader over the given contents, copied. The tests of ranges are quadratic
    /// in a content's length: keep the contents short.
    ///
    /// @param factory  makes a new appendable of the class under test
    /// @param written  gives the `char`s an appendable holds, without changing them
    /// @param contents the contents: at least one, each valid Unicode
    /// @param <T> the class under test
    /// @return the provider
    /// @throws NullPointerException if `factory`, `written`, `contents` or a content is null
    /// @throws IllegalArgumentException if there are no contents
    public static <T extends Appendable> AppendableProvider<T> of(final Supplier<T> factory,
                                                                  final Function<T, String> written,
                                                                  final List<String> contents) {
        Objects.requireNonNull(factory, "factory");
        Objects.requireNonNull(written, "written");
        Objects.requireNonNull(contents, "contents");
        for (int i = 0; i < contents.size(); i++) {
            Objects.requireNonNull(contents.get(i), "content " + i);
        }
        if (contents.isEmpty()) {
            throw new IllegalArgumentException("contents: there must be at least one");
        }
        List<String> copy = List.copyOf(contents);
        return new AppendableProvider<>() {
            @Override
            public T create() {
                return factory.get();
            }

            @Override
            public String written(final T appendable) {
                return written.apply(appendable);
            }

            @Override
            public List<String> contents() {
                return copy;
            }
        };
    }

    /// `StringBuilder`s over the standard contents, read by `toString()`.
    ///
    /// @return the provider
    public static AppendableProvider<StringBuilder> stringBuilders() {
        return of(StringBuilder::new, StringBuilder::toString);
    }

    /// `StringWriter`s over the standard contents, read by `toString()`.
    ///
    /// @return the provider
    public static AppendableProvider<StringWriter> stringWriters() {
        return of(StringWriter::new, StringWriter::toString);
    }

    /// Heap `CharBuffer`s over the standard contents, each `CharBuffer.allocate(4096)`, more than they need; what one
    /// holds is its `char`s before its position, read through a `duplicate()`, so that the buffer is not changed.
    ///
    /// A test class of `CharBuffer` overrides
    /// [com.soliscode.test.contract.support.AppendableContractSupport#appendRangeReadsACharBufferFromItsPosition()]
    /// to return `false`: JDK 25's `CharBuffer.append(csq, start, end)` reads a `CharBuffer` `csq` from its absolute
    /// index `start`, not from its position.
    ///
    /// @return the provider
    public static AppendableProvider<CharBuffer> charBuffers() {
        return of(() -> CharBuffer.allocate(CHAR_BUFFER_CAPACITY), b -> b.duplicate().flip().toString());
    }
}
