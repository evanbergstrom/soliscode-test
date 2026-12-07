/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.appendable;

import java.io.StringWriter;

import org.junit.jupiter.api.DisplayName;

import com.soliscode.test.AbstractTest;
import com.soliscode.test.provider.AppendableProvider;
import com.soliscode.test.provider.AppendableProviders;

/// `AppendableContract` run by JUnit on `StringWriter`, as a user's test class runs it.
@DisplayName("AppendableContract on StringWriter")
public class StringWriterAppendableTest extends AbstractTest implements AppendableContract<StringWriter> {

    /// Default constructor.
    public StringWriterAppendableTest() {
        super();
    }

    @Override
    public AppendableProvider<StringWriter> appendableProvider() {
        return AppendableProviders.stringWriters();
    }
}
