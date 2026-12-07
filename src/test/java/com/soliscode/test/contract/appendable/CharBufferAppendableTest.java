/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.appendable;

import java.nio.CharBuffer;

import org.junit.jupiter.api.DisplayName;

import com.soliscode.test.AbstractTest;
import com.soliscode.test.provider.AppendableProvider;
import com.soliscode.test.provider.AppendableProviders;

/// `AppendableContract` run by JUnit on `CharBuffer`, as a user's test class runs it. It opts out of a positioned
/// `CharBuffer` in the range form: JDK 25's `CharBuffer.append(csq, start, end)` reads a `CharBuffer` `csq` from its
/// absolute index (#48).
@DisplayName("AppendableContract on CharBuffer")
public class CharBufferAppendableTest extends AbstractTest implements AppendableContract<CharBuffer> {

    /// Default constructor.
    public CharBufferAppendableTest() {
        super();
    }

    @Override
    public AppendableProvider<CharBuffer> appendableProvider() {
        return AppendableProviders.charBuffers();
    }

    @Override
    public boolean appendRangeReadsACharBufferFromItsPosition() {
        return false;
    }
}
