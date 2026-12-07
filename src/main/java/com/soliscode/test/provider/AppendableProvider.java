/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.provider;

import java.io.IOException;
import java.util.List;

/// Makes what a [com.soliscode.test.contract.appendable.AppendableContract] tests: new appendables of the class under
/// test, a way to read back the `char`s each holds, and the contents to append to them.
///
/// The contract checks what an appendable holds after each call against the content it appended, so `written` must
/// give exactly the `char`s appended since `create`, after whatever a new appendable already holds, and must not
/// change them. The tests of ranges append every range of a content to one appendable, quadratic in its length: keep
/// the contents short.
///
/// ## Usage Examples
/// ```java
/// class StringWriterTest extends AbstractTest implements AppendableContract<StringWriter> {
///     @Override
///     public AppendableProvider<StringWriter> appendableProvider() {
///         return AppendableProviders.stringWriters();
///     }
/// }
///
/// class LogBufferTest extends AbstractTest implements AppendableContract<LogBuffer> {
///     @Override
///     public AppendableProvider<LogBuffer> appendableProvider() {
///         return AppendableProviders.of(LogBuffer::new, LogBuffer::text);
///     }
/// }
/// ```
///
/// @param <T> the class under test
/// @since 0.1.8
/// @see AppendableProviders
public interface AppendableProvider<T extends Appendable> {

    /// Returns a new appendable of the class under test.
    ///
    /// @return the appendable
    T create();

    /// Returns the `char`s the given appendable holds, without changing them. A writer over a stream flushes it
    /// first.
    ///
    /// @param appendable one of [#create()]'s appendables
    /// @return its `char`s
    /// @throws IOException if reading them fails
    String written(T appendable) throws IOException;

    /// Returns the contents to append. There is at least one, none is null, and each should be valid Unicode, as
    /// [Appendable] asks of what is appended: no unpaired surrogate. A contract does not change them.
    ///
    /// @return the contents
    List<String> contents();
}
