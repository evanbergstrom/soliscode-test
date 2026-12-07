/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.support;

import java.io.IOException;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.opentest4j.AssertionFailedError;

/// The base interface of the appendable contracts: it gives them the contents, checked, the appendables under test
/// and what each holds, and what the class claims of a `CharBuffer` appended by range.
///
/// @param <T> the class under test
/// @since 0.1.8
public interface AppendableContractSupport<T extends Appendable> extends AppendableProviderSupport<T> {

    /// Whether `append(csq, start, end)` reads a `CharBuffer` `csq` from its position, as `Appendable`'s Javadoc
    /// requires: it "behaves in exactly the same way as" `append(csq.subSequence(start, end))`, and a `CharBuffer`'s
    /// subsequence is relative to its position. The range test then appends from a `CharBuffer` at a nonzero position.
    ///
    /// A class that reads it from the buffer's absolute index `start` overrides this to return `false`, and the test
    /// appends from a `CharBuffer` at position 0, where the two agree. JDK 25's `CharBuffer` is such a class: for a
    /// `CharBuffer` `csq` over `"##abc##"` at position 2, `append(csq, 1, 3)` appends `"#a"`, not `"bc"` (the user's
    /// decision on #48).
    ///
    /// @return `true` unless overridden
    default boolean appendRangeReadsACharBufferFromItsPosition() {
        return true;
    }

    /// Returns the provider's contents, checked: at least one, and none null. A provider that breaks these rules
    /// fails the test with a message that says the provider, not the appendable, is at fault.
    ///
    /// @return the contents
    default List<String> contents() {
        @Nullable List<String> contents = appendableProvider().contents();
        if (contents == null || contents.isEmpty()) {
            throw new AssertionFailedError("the appendable provider is at fault: it gave no contents");
        }
        for (int i = 0; i < contents.size(); i++) {
            if (contents.get(i) == null) {
                throw new AssertionFailedError("the appendable provider is at fault: content " + i + " is null");
            }
        }
        return List.copyOf(contents);
    }

    /// Returns a new appendable of the class under test, checked: a provider that gives none fails the test with a
    /// message that says the provider, not the appendable, is at fault.
    ///
    /// @return the appendable under test
    default T create() {
        @Nullable T appendable = appendableProvider().create();
        if (appendable == null) {
            throw new AssertionFailedError("the appendable provider is at fault: it gave no appendable");
        }
        return appendable;
    }

    /// Returns the `char`s the given appendable holds, checked: a provider that gives none fails the test with a
    /// message that says the provider is at fault.
    ///
    /// @param appendable one of [#create()]'s appendables
    /// @return its `char`s
    /// @throws IOException if the provider's reading fails
    default String written(final T appendable) throws IOException {
        @Nullable String written = appendableProvider().written(appendable);
        if (written == null) {
            throw new AssertionFailedError("the appendable provider is at fault: it gave null for what was written");
        }
        return written;
    }
}
