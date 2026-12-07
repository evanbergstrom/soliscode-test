/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.appendable;

import org.junit.jupiter.api.DisplayName;

import com.soliscode.test.AbstractTest;
import com.soliscode.test.provider.AppendableProvider;
import com.soliscode.test.provider.AppendableProviders;

/// `AppendableContract` run by JUnit on `StringBuilder`, as a user's test class runs it.
@DisplayName("AppendableContract on StringBuilder")
public class StringBuilderAppendableTest extends AbstractTest implements AppendableContract<StringBuilder> {

    /// Default constructor.
    public StringBuilderAppendableTest() {
        super();
    }

    @Override
    public AppendableProvider<StringBuilder> appendableProvider() {
        return AppendableProviders.stringBuilders();
    }
}
