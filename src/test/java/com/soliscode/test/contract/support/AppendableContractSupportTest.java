/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.support;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import com.soliscode.test.contract.appendable.AppendableContract;
import com.soliscode.test.provider.AppendableProvider;
import com.soliscode.test.provider.AppendableProviders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Tests for `AppendableContractSupport`: its default, and its checks of a hand-written provider, which blame the
/// provider.
///
/// @see AppendableContractSupport
@DisplayName("Tests for AppendableContractSupport")
public class AppendableContractSupportTest {

    /// Default constructor.
    public AppendableContractSupportTest() {
        super();
    }

    /// A contract on a provider, with the support's defaults.
    private static <T extends Appendable> AppendableContract<T> bare(final AppendableProvider<T> provider) {
        return () -> provider;
    }

    /// A provider of contents, which may be bad, whose appendables, or what they hold, may be null.
    private static AppendableProvider<StringBuilder> handWritten(final @Nullable List<String> contents,
                                                                 final boolean givesNull,
                                                                 final boolean readsNull) {
        return new AppendableProvider<>() {
            @Override
            public StringBuilder create() {
                return givesNull ? null : new StringBuilder();
            }

            @Override
            public String written(final StringBuilder appendable) {
                return readsNull ? null : appendable.toString();
            }

            @Override
            public List<String> contents() {
                return contents;
            }
        };
    }

    @Test
    @DisplayName("appendRangeReadsACharBufferFromItsPosition() is true by default")
    void appendRangeReadsACharBufferFromItsPositionByDefault() {
        assertTrue(bare(AppendableProviders.stringBuilders()).appendRangeReadsACharBufferFromItsPosition());
    }

    @Test
    @DisplayName("contents(), create() and written() are the provider's")
    void contentsCreateAndWrittenAreTheProviders() throws IOException {
        AppendableContract<StringBuilder> contract = bare(AppendableProviders.stringBuilders());
        assertEquals(AppendableProviders.standardContents(), contract.contents());
        StringBuilder appendable = contract.create();
        appendable.append("ab");
        assertEquals("ab", contract.written(appendable));
    }

    @Test
    @DisplayName("contents() blames a provider that gives no contents, an empty list, or a null content")
    void contentsBlamesABadProvider() {
        for (final List<String> bad : Arrays.asList(null, List.<String>of(), Arrays.asList("a", null))) {
            AssertionFailedError e = assertThrows(AssertionFailedError.class,
                    () -> bare(handWritten(bad, false, false)).contents());
            assertTrue(e.getMessage().startsWith("the appendable provider is at fault"), e.getMessage());
        }
    }

    @Test
    @DisplayName("create() blames a provider that gives no appendable")
    void createBlamesAProviderThatGivesNone() {
        AssertionFailedError e = assertThrows(AssertionFailedError.class,
                () -> bare(handWritten(List.of("a"), true, false)).create());
        assertEquals("the appendable provider is at fault: it gave no appendable", e.getMessage());
    }

    @Test
    @DisplayName("written() blames a provider that reads null")
    void writtenBlamesAProviderThatReadsNull() {
        AssertionFailedError e = assertThrows(AssertionFailedError.class,
                () -> bare(handWritten(List.of("a"), false, true)).written(new StringBuilder()));
        assertEquals("the appendable provider is at fault: it gave null for what was written", e.getMessage());
    }
}
