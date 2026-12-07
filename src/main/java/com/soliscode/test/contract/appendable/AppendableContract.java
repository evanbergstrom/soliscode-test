/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.appendable;

/// **Contract for the [Appendable] interface.**
///
/// A test class implements it with a [com.soliscode.test.provider.AppendableProvider] that makes new appendables of
/// the class under test, reads back the `char`s each holds, and gives the contents to append; JUnit runs its test
/// methods as the class's own. Every expected value is what an appendable held before a call, followed by the content
/// it appended. A class whose `append(csq, start, end)` reads a `CharBuffer` `csq` from the buffer's absolute index,
/// as `CharBuffer`'s own does, overrides
/// [com.soliscode.test.contract.support.AppendableContractSupport#appendRangeReadsACharBufferFromItsPosition()] to
/// return `false`.
///
/// It has a method contract for each of `Appendable`'s three methods: [AppendCharSequenceContract],
/// [AppendRangeContract] and [AppendCharContract]. Each says how it reads the Javadoc. The three forms agree because
/// each is checked against the one content. What the Javadoc does not promise is not tested: thread safety ("not
/// necessarily safe for multithreaded access") and error propagation ("no guarantee that errors will be propagated").
/// An [java.io.IOException] fails the test that meets it.
///
/// ## Usage Examples
/// ```java
/// class StringBuilderAppendableTest extends AbstractTest implements AppendableContract<StringBuilder> {
///     @Override
///     public AppendableProvider<StringBuilder> appendableProvider() {
///         return AppendableProviders.stringBuilders();
///     }
/// }
///
/// class CharBufferAppendableTest extends AbstractTest implements AppendableContract<CharBuffer> {
///     @Override
///     public AppendableProvider<CharBuffer> appendableProvider() {
///         return AppendableProviders.charBuffers();
///     }
///
///     @Override
///     public boolean appendRangeReadsACharBufferFromItsPosition() {
///         return false;
///     }
/// }
/// ```
///
/// @param <T> the class under test
/// @since 0.1.8
/// @see Appendable
public interface AppendableContract<T extends Appendable> extends AppendCharSequenceContract<T>,
        AppendRangeContract<T>, AppendCharContract<T> {
}
