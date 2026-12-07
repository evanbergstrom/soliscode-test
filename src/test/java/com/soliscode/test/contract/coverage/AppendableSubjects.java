/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.coverage;

import java.io.ByteArrayOutputStream;
import java.io.CharArrayWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DynamicNode;

import com.soliscode.test.AbstractTest;
import com.soliscode.test.breakable.Break;
import com.soliscode.test.breakable.BreakableAppendable;
import com.soliscode.test.contract.appendable.AppendableContract;
import com.soliscode.test.provider.AppendableProvider;
import com.soliscode.test.provider.AppendableProviders;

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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

/// The subjects `ContractCoverageTest` runs `AppendableContract` against: `StringBuilder`, `StringWriter`,
/// `CharBuffer` (opting out of a positioned `CharBuffer` in the range form), `StringBuffer`, `CharArrayWriter`, a
/// `PrintStream` and an `OutputStreamWriter` in UTF-8, and `BreakableAppendable` (#48).
///
/// Beyond the coverage test's own checks, it shows by name that the test each break targets fails for it, so that
/// every test method is shown to fail, and that every other test passes with it; and that `CharBuffer` without the
/// opt-out fails the range test, as long as the JDK has that fault.
final class AppendableSubjects {

    private static final String APPEND = "appendCharSequenceAppendsItsChars";
    private static final String APPEND_NULL = "appendNullCharSequenceAppendsNull";
    private static final String APPEND_RETURNS = "appendCharSequenceReturnsThisAppendable";
    private static final String RANGE = "appendRangeAppendsTheCharsFromStartToEnd";
    private static final String RANGE_NULL = "appendRangeOfNullAppendsTheCharsOfNull";
    private static final String RANGE_BOUNDS = "appendRangeOutOfBoundsThrowsIndexOutOfBoundsException";
    private static final String RANGE_RETURNS = "appendRangeReturnsThisAppendable";
    private static final String CHAR = "appendCharAppendsTheChar";
    private static final String CHAR_RETURNS = "appendCharReturnsThisAppendable";

    /// The test each break targets. No break reaches another test.
    private static final Map<Break, String> TARGETS = Map.ofEntries(
            Map.entry(APPEND_CHAR_SEQUENCE_REPLACES_WHAT_WAS_WRITTEN, APPEND),
            Map.entry(APPEND_CHAR_SEQUENCE_IGNORES_THE_POSITION, APPEND),
            Map.entry(APPEND_NULL_APPENDS_NOTHING, APPEND_NULL),
            Map.entry(APPEND_CHAR_SEQUENCE_RETURNS_A_COPY, APPEND_RETURNS),
            Map.entry(APPEND_RANGE_TREATS_END_AS_A_LENGTH, RANGE),
            Map.entry(APPEND_RANGE_IGNORES_THE_POSITION, RANGE),
            Map.entry(APPEND_RANGE_OF_NULL_APPENDS_NOTHING, RANGE_NULL),
            Map.entry(APPEND_RANGE_ALLOWS_A_NEGATIVE_START, RANGE_BOUNDS),
            Map.entry(APPEND_RANGE_ALLOWS_A_NEGATIVE_END, RANGE_BOUNDS),
            Map.entry(APPEND_RANGE_ALLOWS_START_AFTER_END, RANGE_BOUNDS),
            Map.entry(APPEND_RANGE_ALLOWS_END_PAST_THE_LENGTH, RANGE_BOUNDS),
            Map.entry(APPEND_RANGE_RETURNS_A_COPY, RANGE_RETURNS),
            Map.entry(APPEND_CHAR_TRUNCATES_TO_A_BYTE, CHAR),
            Map.entry(APPEND_CHAR_RETURNS_A_COPY, CHAR_RETURNS));

    private AppendableSubjects() { }

    /// `AppendableContract` on a provider, reading a positioned `CharBuffer` in the range form or opting out.
    static class Subject<T extends Appendable> extends AbstractTest implements AppendableContract<T> {
        private final AppendableProvider<T> provider;
        private final boolean positioned;

        Subject(final AppendableProvider<T> providerArg, final boolean positionedArg) {
            this.provider = providerArg;
            this.positioned = positionedArg;
        }

        @Override
        public AppendableProvider<T> appendableProvider() {
            return provider;
        }

        @Override
        public boolean appendRangeReadsACharBufferFromItsPosition() {
            return positioned;
        }
    }

    /// A `PrintStream` in UTF-8 over bytes it keeps.
    static final class Utf8PrintStream extends PrintStream {
        private final ByteArrayOutputStream bytes;

        Utf8PrintStream() {
            this(new ByteArrayOutputStream());
        }

        private Utf8PrintStream(final ByteArrayOutputStream bytesArg) {
            super(bytesArg, false, StandardCharsets.UTF_8);
            this.bytes = bytesArg;
        }

        /// What was printed, after a flush.
        String written() {
            flush();
            return bytes.toString(StandardCharsets.UTF_8);
        }
    }

    /// An `OutputStreamWriter` in UTF-8 over bytes it keeps.
    static final class Utf8Writer extends OutputStreamWriter {
        private final ByteArrayOutputStream bytes;

        Utf8Writer() {
            this(new ByteArrayOutputStream());
        }

        private Utf8Writer(final ByteArrayOutputStream bytesArg) {
            super(bytesArg, StandardCharsets.UTF_8);
            this.bytes = bytesArg;
        }

        /// What was written, after a flush, which may throw.
        String written() throws IOException {
            flush();
            return bytes.toString(StandardCharsets.UTF_8);
        }
    }

    /// `AppendableContract` on `StringBuilder`.
    static Subject<StringBuilder> stringBuilders() {
        return new Subject<>(AppendableProviders.stringBuilders(), true);
    }

    /// `AppendableContract` on `BreakableAppendable`, with a break or none.
    static Subject<BreakableAppendable> broken(final @Nullable Break b) {
        Set<Break> breaks = b == null ? Set.of() : Set.of(b);
        return new Subject<>(AppendableProviders.of(() -> new BreakableAppendable(breaks),
                BreakableAppendable::written), true);
    }

    /// The JDK subjects beyond `StringBuilder`, and `CharBuffer` without the opt-out, which fails.
    ///
    /// @return the checks
    static Stream<DynamicNode> moreSubjects() {
        List<Method> methods = ContractRuns.testMethods(AppendableContract.class, false);
        return Stream.of(
                ContractRuns.passes("StringWriter",
                        () -> new Subject<>(AppendableProviders.stringWriters(), true), methods),
                ContractRuns.passes("CharBuffer, opting out of a positioned CharBuffer in the range form",
                        () -> new Subject<>(AppendableProviders.charBuffers(), false), methods),
                ContractRuns.passes("StringBuffer",
                        () -> new Subject<>(AppendableProviders.of(StringBuffer::new, StringBuffer::toString), true),
                        methods),
                ContractRuns.passes("CharArrayWriter", () -> new Subject<>(AppendableProviders.of(
                        CharArrayWriter::new, CharArrayWriter::toString), true), methods),
                ContractRuns.passes("a PrintStream in UTF-8", () -> new Subject<>(AppendableProviders.of(
                        Utf8PrintStream::new, Utf8PrintStream::written), true), methods),
                ContractRuns.passes("an OutputStreamWriter in UTF-8",
                        () -> new Subject<>(utf8Writers(), true), methods),
                ContractRuns.passes("a StringBuilder that already holds a header", () -> new Subject<>(
                        AppendableProviders.of(() -> new StringBuilder("header"), StringBuilder::toString), true),
                        methods),
                dynamicTest("CharBuffer without the opt-out fails " + RANGE, () -> assertFalse(
                        ContractRuns.failures(() -> new Subject<>(AppendableProviders.charBuffers(), true),
                                ContractRuns.named(AppendableContract.class, RANGE)).isEmpty(),
                        "the JDK's CharBuffer.append(csq, start, end) now reads a CharBuffer csq from its position:"
                                + " the JDK no longer has this fault. Remove the opt-out from CharBuffer's subject"
                                + " here, and every mention of it:"
                                + " grep -rn appendRangeReadsACharBufferFromItsPosition src docs RELEASES.md")));
    }

    /// A provider of `OutputStreamWriter`s in UTF-8, whose reading flushes, and so may throw.
    private static AppendableProvider<Utf8Writer> utf8Writers() {
        return new AppendableProvider<>() {
            @Override
            public Utf8Writer create() {
                return new Utf8Writer();
            }

            @Override
            public String written(final Utf8Writer appendable) throws IOException {
                return appendable.written();
            }

            @Override
            public List<String> contents() {
                return AppendableProviders.standardContents();
            }
        };
    }

    /// The checks by name: for each break, that the test it targets fails, and that every other test passes. Every
    /// break of `BreakableAppendable` must have a target, and every test method must be one.
    ///
    /// @param breaks the breakable's breaks, by key
    /// @return the checks
    static Stream<DynamicNode> namedChecks(final Map<String, Break> breaks) {
        List<Method> methods = ContractRuns.testMethods(AppendableContract.class, false);
        Set<String> names = methods.stream().map(Method::getName).collect(Collectors.toSet());
        Stream<DynamicNode> complete = Stream.of(dynamicTest("every break has a target, and every test is one", () -> {
            assertEquals(Set.copyOf(breaks.values()), TARGETS.keySet(), "the breaks with a target");
            assertEquals(names, Set.copyOf(TARGETS.values()), "the tests some break targets");
        }));
        Stream<DynamicNode> targets = TARGETS.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .map(e -> dynamicTest(e.getValue() + " fails with " + e.getKey().description(), () ->
                        assertFalse(ContractRuns.failures(() -> broken(e.getKey()),
                                ContractRuns.named(AppendableContract.class, e.getValue())).isEmpty(),
                                () -> e.getValue() + " passes with the break: it cannot see it")));
        Stream<DynamicNode> kept = TARGETS.entrySet().stream().map(e -> {
            List<Method> rest = methods.stream().filter(m -> !m.getName().equals(e.getValue())).toList();
            return dynamicTest("the other tests pass with " + e.getKey().description(), () -> {
                List<String> failures = ContractRuns.failures(() -> broken(e.getKey()), rest);
                assertTrue(failures.isEmpty(), () -> "the break should not reach them, but:\n  "
                        + String.join("\n  ", failures));
            });
        });
        return Stream.of(complete, targets, kept).flatMap(s -> s);
    }
}
