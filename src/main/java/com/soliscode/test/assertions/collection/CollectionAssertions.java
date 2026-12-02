/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.assertions.collection;

import java.util.Collections;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

/// A collection of utility methods that support asserting conditions on collections in tests.
///
/// @author evanbergstrom
/// @since 1.0.0
public final class CollectionAssertions {

    private CollectionAssertions() {
    }

    /// Assert that the collection is empty.
    ///
    /// @param actual The iterable that should be empty.
    /// @throws org.opentest4j.AssertionFailedError if the iterable is not empty or the iterable is null.
    public static void assertIsEmpty(final Iterable<?> actual) {
        AssertIsEmpty.assertIsEmpty(actual);
    }

    /// Assert that the collection is empty.
    ///
    /// @param actual The iterable that should be empty.
    /// @param message The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable is not empty or the iterable is null.
    public static void assertIsEmpty(final Iterable<?> actual, final @Nullable String message) {
        AssertIsEmpty.assertIsEmpty(actual, message);
    }

    /// Assert that the iterable is empty.
    ///
    /// @param actual The iterable that should be empty.
    /// @param messageSupplier The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable is not empty or the iterable is null.
    public static void assertIsEmpty(final Iterable<?> actual, final @Nullable Supplier<String> messageSupplier) {
        AssertIsEmpty.assertIsEmpty(actual, messageSupplier);
    }

    /// Assert that the collections are the same size.
    ///
    /// @param expected The collection with the expected size.
    /// @param actual The collection with the actual size.
    /// @throws org.opentest4j.AssertionFailedError if the collection is not empty.
    /// @throws NullPointerException is either of the collections are null.
    public static void assertSameSize(final Iterable<?> expected, final Iterable<?> actual) {
        AssertSameSize.assertSameSize(expected, actual);
    }

    /// Assert that the collections are the same size.
    ///
    /// @param expected The collection with the expected size.
    /// @param actual The collection with the actual size.
    /// @param message The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the collection is not empty.
    /// @throws NullPointerException is either of the collections are null.
    public static void assertSameSize(final Iterable<?> expected, final Iterable<?> actual,
                                      final @Nullable String message) {
        AssertSameSize.assertSameSize(expected, actual, message);
    }

    /// Assert that the collections are the same size.
    ///
    /// @param expected The collection with the expected size.
    /// @param actual The collection with the actual size.
    /// @param messageSupplier The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the collection is not empty.
    /// @throws NullPointerException is either of the collections are null.
    public static void assertSameSize(final Iterable<?> expected, final Iterable<?> actual,
            final @Nullable Supplier<String> messageSupplier) {
        AssertSameSize.assertSameSize(expected, actual, messageSupplier);
    }

    /// Test if an iterable contains a specific element. The elements are considered the same if the `equals` method
    /// returns true.
    ///
    /// @param expected  The element it should contain
    /// @param actual    The iterable that should contain the elements.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not the element or if either of the iterable
    ///                              arguments is null.
    public static void assertContains(final Object expected, final Iterable<?> actual) {
        AssertContains.assertContains(expected, actual);
    }

    /// Test if an iterable contains a specific element. The elements are considered the same if the
    /// `equals` method returns true.
    ///
    /// @param expected  The element it should contain
    /// @param actual    The iterable that should contain the element.
    /// @param message   The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not the element or if either of the iterable
    ///                              arguments is null.
    public static void assertContains(final Object expected, final Iterable<?> actual, final @Nullable String message) {
        AssertContains.assertContains(expected, actual, message);
    }

    /// Test if an iterable contains a specific element. The elements are considered the same if the
    /// `equals` method returns true.
    ///
    /// @param expected  The element it should contain
    /// @param actual    The iterable that should contain the element.
    /// @param messageSupplier   The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not the element or if either of the iterable
    ///                              arguments is null.
    public static void assertContains(final Object expected, final Iterable<?> actual,
                                      final @Nullable Supplier<String> messageSupplier) {
        AssertContains.assertContains(expected, actual, messageSupplier);
    }

    /// Test if an iterable contains a specific element and only that element. The elements are considered the same if
    /// the `equals` method returns true.
    ///
    /// @param expected  The only element it should contain
    /// @param actual    The iterable that should contain the elements.
    /// @param message   The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain the element or it contains multiple
    ///                              elements or either of the iterable arguments is null.
    public static void assertContainsOnly(final @Nullable Object expected, final Iterable<?> actual,
                                          final @Nullable String message) {
        assertContainsSame(Collections.singleton(expected), actual, message);
    }

    /// Test if an iterable contains a specific element and only that element. The elements are considered the same if
    /// the `equals` method returns true.
    ///
    /// @param expected  The only element it should contain
    /// @param actual    The iterable that should contain the elements.
    /// @param messageSupplier   The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain the element or it contains multiple
    ///                              elements or either of the iterable arguments is null.
    public static void assertContainsOnly(final @Nullable Object expected, final Iterable<?> actual,
                                          final @Nullable Supplier<String> messageSupplier) {
        assertContainsSame(Collections.singleton(expected), actual, messageSupplier);
    }

    /// Test if an iterable contains a specific element and only that element. The elements are considered the same if
    /// the `equals` method returns true.
    ///
    /// @param expected  The only element it should contain
    /// @param actual    The iterable that should contain the elements.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain the element or it contains multiple
    ///                              elements or either of the iterable arguments is null.
    public static void assertContainsOnly(final @Nullable Object expected, final Iterable<?> actual) {
        assertContainsSame(Collections.singleton(expected), actual);
    }

    /// Tests if an [Iterable] contains all elements from another [Iterable].
    ///
    /// Elements are compared using their [#equals(Object)] method. The assertion
    /// **passes** when the actual iterable contains every element from the expected iterable.
    ///
    /// @param expected the elements that must be present in the actual iterable
    /// @param actual   the iterable to test for containing all expected elements
    /// @throws org.opentest4j.AssertionFailedError if the actual iterable does not contain all expected elements,
    ///                              or if either parameter is `null`
    public static void assertContainsAll(final Iterable<?> expected, final Iterable<?> actual) {
        AssertContainsAll.assertContainsAll(expected, actual);
    }

    /// Tests if an [Iterable] contains all elements from an array.
    ///
    /// Elements are compared using their [#equals(Object)] method. The assertion
    /// **passes** when the actual iterable contains every element from the expected array.
    ///
    /// @param <E>      the type of elements in the array
    /// @param expected the array of elements that must be present in the actual iterable
    /// @param actual   the iterable to test for containing all expected elements
    /// @throws org.opentest4j.AssertionFailedError if the actual iterable does not contain all expected elements,
    ///                              or if either parameter is `null`
    public static <E extends @Nullable Object> void assertContainsAll(final E[] expected, final Iterable<?> actual) {
        AssertContainsAll.assertContainsAll(expected, actual);
    }

    /// Tests if an array contains all elements from an [Iterable].
    ///
    /// Elements are compared using their [#equals(Object)] method. The assertion
    /// **passes** when the actual array contains every element from the expected iterable.
    ///
    /// @param <E>      the type of elements in the array
    /// @param expected the iterable of elements that must be present in the actual array
    /// @param actual   the array to test for containing all expected elements
    /// @throws org.opentest4j.AssertionFailedError if the actual array does not contain all expected elements,
    ///                              or if either parameter is `null`
    public static <E extends @Nullable Object> void assertContainsAll(final Iterable<?> expected, final E[] actual) {
        AssertContainsAll.assertContainsAll(expected, actual);
    }

    /// Test if an iterable contains all of a set of elements. The elements are considered the same if the
    /// `equals` method returns true.
    ///
    /// @param expected  The elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @param message   The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of
    ///                  the iterable arguments is null.
    public static void assertContainsAll(final Iterable<?> expected, final Iterable<?> actual,
                                         final @Nullable String message) {
        AssertContainsAll.assertContainsAll(expected, actual, message);
    }

    /// Tests if an [Iterable] contains all elements from from an array with a custom message.
    ///
    /// Elements are compared using their [#equals(Object)] method. The assertion
    /// **passes** when the actual iterable contains every element from the expected iterable.
    ///
    /// @param <E>      the type of elements in the array
    /// @param expected the array of elements that must be present in the actual iterable
    /// @param actual   the iterable to test for containing all expected elements
    /// @param message  the custom message to include in the failure exception
    /// @throws org.opentest4j.AssertionFailedError if the actual iterable does not contain all expected elements,
    ///                              or if either parameter is `null`
    public static <E extends @Nullable Object> void assertContainsAll(final E[] expected, final Iterable<?> actual,
                                                                      final @Nullable String message) {
        AssertContainsAll.assertContainsAll(expected, actual, message);
    }

    /// Tests if an array contains all elements from another [Iterable] with a custom message.
    ///
    /// Elements are compared using their [#equals(Object)] method. The assertion
    /// **passes** when the actual array contains every element from the expected iterable.
    ///
    /// @param <E>      the type of elements in the array
    /// @param expected the elements that must be present in the actual iterable
    /// @param actual   the array to test for containing all expected elements
    /// @param message  the custom message to include in the failure exception
    /// @throws org.opentest4j.AssertionFailedError if the actual iterable does not contain all expected elements,
    ///                              or if either parameter is `null`
    public static <E extends @Nullable Object> void assertContainsAll(final Iterable<?> expected, final E[] actual,
                                                                      final @Nullable String message) {
        AssertContainsAll.assertContainsAll(expected, actual, message);
    }

    /// Test if an iterable contains all of a set of elements. The elements are considered the same if the
    /// `equals` method returns true.
    ///
    /// @param expected  The elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @param messageSupplier   The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of
    ///      the iterable arguments is null.
    public static void assertContainsAll(final Iterable<?> expected, final Iterable<?> actual,
            final @Nullable Supplier<String> messageSupplier) {
        AssertContainsAll.assertContainsAll(expected, actual, messageSupplier);
    }

    /// Tests if an [Iterable] contains all elements from an array with a message supplier.
    ///
    /// Elements are compared using their [#equals(Object)] method. The assertion
    /// **passes** when the actual iterable contains every element from the expected array.
    /// The message supplier is only called if the assertion fails, enabling lazy message generation.
    ///
    /// @param <E>      the type of elements in the array
    /// @param expected        the array of elements that must be present in the actual iterable
    /// @param actual          the iterable to test for containing all expected elements
    /// @param messageSupplier the supplier to generate a custom failure message
    /// @throws org.opentest4j.AssertionFailedError if the actual array does not contain all expected elements,
    ///                              or if either parameter is `null`
    public static <E extends @Nullable Object> void assertContainsAll(final E[] expected, final Iterable<?> actual,
            final @Nullable Supplier<String> messageSupplier) {
        AssertContainsAll.assertContainsAll(expected, actual, messageSupplier);
    }

    /// Tests if an array contains all elements from an [Iterable] with a message supplier.
    ///
    /// Elements are compared using their [#equals(Object)] method. The assertion
    /// **passes** when the actual array contains every element from the expected iterable.
    /// The message supplier is only called if the assertion fails, enabling lazy message generation.
    ///
    /// @param <E>      the type of elements in the array
    /// @param expected        the elements that must be present in the actual iterable
    /// @param actual          the array to test for containing all expected elements
    /// @param messageSupplier the supplier to generate a custom failure message
    /// @throws org.opentest4j.AssertionFailedError if the actual iterable does not contain all expected elements,
    ///                              or if either parameter is `null`
    public static <E extends @Nullable Object> void assertContainsAll(final Iterable<?> expected, final E[] actual,
            final @Nullable Supplier<String> messageSupplier) {
        AssertContainsAll.assertContainsAll(expected, actual, messageSupplier);
    }

    /// Test if an iterable contains all of a set of elements in the same order. The elements are considered the same if
    /// the `equals` method returns true.
    ///
    /// @param expected  The elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of
    ///      the iterable arguments is null.
    public static void assertEquals(final Iterable<?> expected, final Iterable<?> actual) {
        AssertEquals.assertEquals(expected, actual);
    }

    /// Test if an iterable contains all of an array of elements in the same order. The elements are considered the same
    /// if the `equals` method returns true.
    ///
    /// @param <E> the type of the element.
    /// @param expected  An array of the elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of
    ///      the iterable arguments is null.
    public static <E extends @Nullable Object> void assertEquals(final E[] expected, final Iterable<?> actual) {
        AssertEquals.assertEquals(expected, actual);
    }

    /// Test if an array contains all of a list of elements in the same order. The elements are considered the same
    /// if the `equals` method returns true.
    ///
    /// @param <E> the type of the element.
    /// @param expected  The elements the array must contain.
    /// @param actual    The array that should contain the elements.
    /// @throws org.opentest4j.AssertionFailedError if the array does not contain all the elements or if either of the
    ///                              arguments is null.
    public static <E extends @Nullable Object> void assertEquals(final Iterable<?> expected, final E[] actual) {
        AssertEquals.assertEquals(expected, actual);
    }

    /// Test if an array contains all of a list of elements in the same order. The elements are considered the same
    /// if the `equals` method returns true.
    ///
    /// @param <E> the type of the element.
    /// @param expected  The elements the array must contain.
    /// @param actual    The array that should contain the elements.
    /// @param message   The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the array does not contain all the elements or if either of the
    ///                              arguments is null.
    public static <E extends @Nullable Object> void assertEquals(final Iterable<?> expected, final E[] actual,
                                                                 final @Nullable String message) {
        AssertEquals.assertEquals(expected, actual, message);
    }

    /// Test if an array contains all of a list of elements in the same order. The elements are considered the same
    /// if the `equals` method returns true.
    ///
    /// @param <E> the type of the element.
    /// @param expected  The elements the array must contain.
    /// @param actual    The array that should contain the elements.
    /// @param messageSupplier   The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the array does not contain all the elements or if either of the
    ///                              arguments is null.
    public static <E extends @Nullable Object> void assertEquals(final Iterable<?> expected, final E[] actual,
                                                                 final @Nullable Supplier<String> messageSupplier) {
        AssertEquals.assertEquals(expected, actual, messageSupplier);
    }

    /// Test if an iterable contains all of a set of elements in the same order. The elements are considered the same if
    ///  the `equals` method returns true.
    ///
    /// @param expected  The elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @param message   The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of
    ///      the iterable arguments is null.
    public static void assertEquals(final Iterable<?> expected, final Iterable<?> actual,
                                    final @Nullable String message) {
        AssertEquals.assertEquals(expected, actual, message);
    }

    /// Test if an iterable contains all of an array of elements in the same order. The elements are considered the same
    /// if the `equals` method returns true.
    ///
    /// @param <E> the type of the element.
    /// @param expected  An array of the elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @param message   The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of
    ///      the iterable arguments is `null`.
    public static <E extends @Nullable Object> void assertEquals(final E[] expected, final Iterable<?> actual,
                                                                 final @Nullable String message) {
        AssertEquals.assertEquals(expected, actual, message);
    }

    /// Test if an iterable contains all of a set of elements in the same order. The elements are considered the same if
    /// the `equals` method returns true.
    ///
    /// @param expected  The elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @param messageSupplier   The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of
    ///      the iterable arguments is `null`.
    public static void assertEquals(final Iterable<?> expected, final Iterable<?> actual,
                                    final @Nullable Supplier<String> messageSupplier) {
        AssertEquals.assertEquals(expected, actual, messageSupplier);
    }

    /// Test if an iterable contains all of an array of elements in the same order. The elements are considered the same
    /// if the `equals` method returns true.
    ///
    /// @param <E> the type of the element.
    /// @param expected  An array of the elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @param messageSupplier   The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of
    ///      the arguments is null.
    public static <E extends @Nullable Object> void assertEquals(final E[] expected, final Iterable<?> actual,
                                                                 final @Nullable Supplier<String> messageSupplier) {
        AssertEquals.assertEquals(expected, actual, messageSupplier);
    }

    /// Test if an iterable contains all of a set of elements in the same order. The elements are considered the same if
    /// only if they same object.
    ///
    /// @param expected  The elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of
    ///      the iterable arguments is null.
    public static void assertEqualsByIdentity(final Iterable<?> expected, final Iterable<?> actual) {
        AssertEqualsByIdentity.assertEqualsByIdentity(expected, actual);
    }

    /// Test if an iterable contains all of an array of elements in the same order. The elements are considered the same
    /// only if they same object.
    ///
    /// @param <E> the type of the element.
    /// @param expected  An array of the elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of
    ///      the iterable arguments is null.
    public static <E extends @Nullable Object> void assertEqualsByIdentity(final E[] expected,
            final Iterable<?> actual) {
        AssertEqualsByIdentity.assertEqualsByIdentity(expected, actual);
    }

    /// Test if an array contains all of a list of elements in the same order. The elements are considered the same
    /// only if they same object.
    ///
    /// @param <E> the type of the element.
    /// @param expected  The elements the array must contain.
    /// @param actual    The array that should contain the elements.
    /// @throws org.opentest4j.AssertionFailedError if the array does not contain all the elements or if either of the
    ///                              arguments is null.
    public static <E extends @Nullable Object> void assertEqualsByIdentity(final Iterable<?> expected,
            final E[] actual) {
        AssertEqualsByIdentity.assertEqualsByIdentity(expected, actual);
    }

    /// Test if an array contains all of a list of elements in the same order. The elements are considered the same
    /// only if they same object.
    ///
    /// @param <E> the type of the element.
    /// @param expected  The elements the array must contain.
    /// @param actual    The array that should contain the elements.
    /// @param message   The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the array does not contain all the elements or if either of the
    ///                              arguments is null.
    public static <E extends @Nullable Object> void assertEqualsByIdentity(final Iterable<?> expected, final E[] actual,
                                                                           final @Nullable String message) {
        AssertEqualsByIdentity.assertEqualsByIdentity(expected, actual, message);
    }

    /// Test if an array contains all of a list of elements in the same order. The elements are considered the same
    /// only if they same object.
    ///
    /// @param <E> the type of the element.
    /// @param expected  The elements the array must contain.
    /// @param actual    The array that should contain the elements.
    /// @param messageSupplier   The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the array does not contain all the elements or if either of the
    ///                              arguments is null.
    public static <E extends @Nullable Object> void assertEqualsByIdentity(final Iterable<?> expected, final E[] actual,
            final @Nullable Supplier<String> messageSupplier) {
        AssertEqualsByIdentity.assertEqualsByIdentity(expected, actual, messageSupplier);
    }

    /// Test if an iterable contains all of a set of elements in the same order. The elements are considered the same
    /// only if they same object.
    ///
    /// @param expected  The elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @param message   The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of \
    ///      the iterable arguments is null.
    public static void assertEqualsByIdentity(final Iterable<?> expected, final Iterable<?> actual,
                                              final @Nullable String message) {
        AssertEqualsByIdentity.assertEqualsByIdentity(expected, actual, message);
    }

    /// Test if an iterable contains all of an array of elements in the same order. The elements are considered the same
    /// only if they same object.
    ///
    /// @param <E> the type of the element.
    /// @param expected  An array of the elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @param message   The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of
    ///      the iterable arguments is `null`.
    public static <E extends @Nullable Object> void assertEqualsByIdentity(final E[] expected, final Iterable<?> actual,
                                                                           final @Nullable String message) {
        AssertEqualsByIdentity.assertEqualsByIdentity(expected, actual, message);
    }

    /// Test if an iterable contains all of a set of elements in the same order. The elements are considered the same
    /// only if they same object.
    ///
    /// @param expected  The elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @param messageSupplier   The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of
    ///     the iterable arguments is `null`.
    public static void assertEqualsByIdentity(final Iterable<?> expected, final Iterable<?> actual,
                                    final @Nullable Supplier<String> messageSupplier) {
        AssertEqualsByIdentity.assertEqualsByIdentity(expected, actual, messageSupplier);
    }

    /// Test if an iterable contains all of an array of elements in the same order. The elements are considered the same
    /// only if they same object.
    ///
    /// @param <E> the type of the element.
    /// @param expected  An array of the elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @param messageSupplier   The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of
    ///      the arguments is null.
    public static <E extends @Nullable Object> void assertEqualsByIdentity(final E[] expected, final Iterable<?> actual,
            final @Nullable Supplier<String> messageSupplier) {
        AssertEqualsByIdentity.assertEqualsByIdentity(expected, actual, messageSupplier);
    }


    /// Test if an iterable contains all of a set of elements. Two elements are only considered the same is they
    /// have the same identity (*i.e* they are the same object).
    ///
    /// @param expected  The elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of
    ///     the iterable arguments is null.
    public static void assertContainsAllByIdentity(final Iterable<?> expected, final Iterable<?> actual) {
        AssertContainsAllByIdentity.assertContainsAllByIdentity(expected, actual);
    }

    /// Test if an iterable contains all of a set of elements. Two elements are only considered the same is they
    /// have the same identity (*i.e* they are the same object).
    ///
    /// @param expected  The elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @param message   The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of
    ///     the iterable arguments is null.
    public static void assertContainsAllByIdentity(final Iterable<?> expected, final Iterable<?> actual,
                                                   final @Nullable String message) {
        AssertContainsAllByIdentity.assertContainsAllByIdentity(expected, actual, message);
    }

    /// Test if an iterable contains all of a set of elements. Two elements are only considered the same is they
    /// have the same identity (*i.e* they are the same object).
    ///
    /// @param expected  The elements the iterable must contain.
    /// @param actual    The iterable that should contain the elements.
    /// @param messageSupplier   The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements or if either of
    ///      the iterable arguments is null.
    public static void assertContainsAllByIdentity(final Iterable<?> expected, final Iterable<?> actual,
            final @Nullable Supplier<String> messageSupplier) {
        AssertContainsAllByIdentity.assertContainsAllByIdentity(expected, actual, messageSupplier);
    }

    /// Test if an iterable contains no element from a set of elements. The elements are considered the same if the
    /// `equals` method returns true.
    ///
    /// @param excluded  The elements the iterable must not contain.
    /// @param actual    The iterable that should not contain the elements.
    /// @throws org.opentest4j.AssertionFailedError if the iterable contains any of the elements or if either of the
    ///     iterable arguments is null.
    public static void assertContainsNone(final Iterable<?> excluded, final Iterable<?> actual) {
        AssertContainsNone.assertContainsNone(excluded, actual);
    }

    /// Test if an iterable contains no element from a set of elements. The elements are considered the same if the
    /// `equals` method returns true.
    ///
    /// @param excluded  The elements the iterable must not contain.
    /// @param actual    The iterable that should not contain the elements.
    /// @param message   The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable contains any of the elements or if either of the
    /// iterable
    ///     arguments is null.
    public static void assertContainsNone(final Iterable<?> excluded, final Iterable<?> actual,
                                          final @Nullable String message) {
        AssertContainsNone.assertContainsNone(excluded, actual, message);
    }

    /// Test if an iterable contains no element from a set of elements. The elements are considered the same if the
    /// `equals` method returns true.
    ///
    /// @param excluded          The elements the iterable must not contain.
    /// @param actual            The iterable that should not contain the elements.
    /// @param messageSupplier   The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable contains any of the elements or if either of the
    /// iterable
    ///    arguments is null.
    public static void assertContainsNone(final Iterable<?> excluded, final Iterable<?> actual,
            final @Nullable Supplier<String> messageSupplier) {
        AssertContainsNone.assertContainsNone(excluded, actual, messageSupplier);
    }

    /// Test if an iterable contains no element from a set of elements by identity. Two elements are only considered the
    /// same if they have the same identity (*i.e* they are the same object).
    ///
    /// @param excluded  The elements the iterable must not contain.
    /// @param actual    The iterable that should not contain the elements.
    /// @throws org.opentest4j.AssertionFailedError if the iterable contains any of the elements or if either of the
    ///     iterable arguments is null.
    public static void assertContainsNoneByIdentity(final Iterable<?> excluded, final Iterable<?> actual) {
        AssertContainsNoneByIdentity.assertContainsNoneByIdentity(excluded, actual);
    }

    /// Test if an iterable contains no element from a set of elements by identity. Two elements are only considered the
    /// same if they have the same identity (*i.e* they are the same object).
    ///
    /// @param excluded  The elements the iterable must not contain.
    /// @param actual    The iterable that should not contain the elements.
    /// @param message   The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable contains any of the elements or if either of the
    /// iterable
    ///     arguments is null.
    public static void assertContainsNoneByIdentity(final Iterable<?> excluded, final Iterable<?> actual,
                                                    final @Nullable String message) {
        AssertContainsNoneByIdentity.assertContainsNoneByIdentity(excluded, actual, message);
    }

    /// Test if an iterable contains no element from a set of elements by identity. Two elements are only considered the
    /// same if they have the same identity (*i.e* they are the same object).
    ///
    /// @param excluded          The elements the iterable must not contain.
    /// @param actual            The iterable that should not contain the elements.
    /// @param messageSupplier   The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable contains any of the elements or if either of the
    /// iterable
    ///    arguments is null.
    public static void assertContainsNoneByIdentity(final Iterable<?> excluded, final Iterable<?> actual,
            final @Nullable Supplier<String> messageSupplier) {
        AssertContainsNoneByIdentity.assertContainsNoneByIdentity(excluded, actual, messageSupplier);
    }

    /// A collection of utility methods that support asserting that two collections contain the same elements.
    /// The iterators must have the same number of elements, and for each element in the iterator being tested
    /// (actual), there must be an element in the comparison iterator (expected) that returns true when the
    /// equals()` method is called.
    ///
    /// This function should be called through the [CollectionAssertions] class:
    /// ```java
    ///    Iterable<Integer> actual = ...
    ///    Iterable<Integer> expected = ...
    ///    CollectionAssertions.assertContainsSame(expected, actual);
    /// ```
    ///
    /// @param expected  The iterable with the expected set of elements.
    /// @param actual    The iterable with the actual set of elements.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements.
    public static void assertContainsSame(final Iterable<?> expected, final Iterable<?> actual) {
        AssertContainsSame.assertContainsSame(expected, actual);
    }

    /// A collection of utility methods that support asserting that two collections contain the same elements.
    /// The iterators must have the same number of elements, and for each element in the iterator being tested
    /// (actual), there must be an element in the comparison iterator (expected) that returns true when the
    /// equals()` method is called.
    ///
    /// This function should be called through the [CollectionAssertions] class:
    /// ```java
    ///    Iterable<Integer> actual = ...
    ///    Iterable<Integer> expected = ...
    ///    CollectionAssertions.assertContainsSame(expected, actual, "Iterators are not the same");
    /// ```
    ///
    /// @param expected  The iterable with the expected set of elements.
    /// @param actual    The iterable with the actual set of elements.
    /// @param message   The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements.
    public static void assertContainsSame(final Iterable<?> expected, final Iterable<?> actual,
                                          final @Nullable String message) {
        AssertContainsSame.assertContainsSame(expected, actual, message);
    }

    /// A collection of utility methods that support asserting that two collections contain the same elements.
    /// The iterators must have the same number of elements, and for each element in the iterator being tested
    /// (actual), there must be an element in the comparison iterator (expected) that returns true when the
    /// equals()` method is called.
    ///
    /// This function should be called through the [CollectionAssertions] class:
    /// ```java
    ///    Iterable<Integer> actual = ...
    ///    Iterable<Integer> expected = ...
    ///    CollectionAssertions.assertContainsSame(expected, actual, () -> "Iterators are not the same");
    /// ```
    ///
    /// @param expected  The iterable with the expected set of elements.
    /// @param actual    The iterable with the actual set of elements.
    /// @param messageSupplier   The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements.
    public static void assertContainsSame(final Iterable<?> expected, final Iterable<?> actual,
            final @Nullable Supplier<String> messageSupplier) {
        AssertContainsSame.assertContainsSame(expected, actual, messageSupplier);
    }

    /// Test if two iterables contain the same set of elements. Two elements are only considered the same is they
    /// have the same identity (*i.e* they are the same object).
    ///
    /// @param expected  The iterable with the expected set of elements.
    /// @param actual    The iterable with the actual set of elements.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements.
    public static void assertContainsSameByIdentity(final Iterable<?> expected, final Iterable<?> actual) {
        AssertContainsSameByIdentity.assertContainsSameByIdentity(expected, actual);
    }

    /// Test if two iterables contain the same set of elements. Two elements are only considered the same is they
    /// have the same identity (*i.e* they are the same object).
    ///
    /// @param expected  The iterable with the expected set of elements.
    /// @param actual    The iterable with the actual set of elements.
    /// @param message   The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements.
    public static void assertContainsSameByIdentity(final Iterable<?> expected, final Iterable<?> actual,
                                                    final @Nullable String message) {
        AssertContainsSameByIdentity.assertContainsSameByIdentity(expected, actual, message);
    }

    /// Test if two iterables contain the same set of elements. Two elements are only considered the same is they
    /// have the same identity (*i.e* they are the same object).
    ///
    /// @param expected  The iterable with the expected set of elements.
    /// @param actual    The iterable with the actual set of elements.
    /// @param messageSupplier   The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable does not contain all the elements.
    public static void assertContainsSameByIdentity(final Iterable<?> expected, final Iterable<?> actual,
            final @Nullable Supplier<String> messageSupplier) {
        AssertContainsSameByIdentity.assertContainsSameByIdentity(expected, actual, messageSupplier);
    }

    /// Test if an iterable does not contain a specific element. The elements are considered the same if the `equals`
    /// method returns true.
    ///
    /// @param expected  The element it should not contain
    /// @param actual    The iterable that should not contain the elements.
    /// @throws org.opentest4j.AssertionFailedError if the iterable contains the element or if either of the iterable
    ///                              arguments is null.
    public static void assertDoesNotContain(final Object expected, final Iterable<?> actual) {
        AssertDoesNotContain.assertDoesNotContain(expected, actual);
    }
    /// Test if an iterable does not contain a specific element. The elements are considered the same if the
    /// `equals` method returns true.
    ///
    /// @param expected  The element it should not contain
    /// @param actual    The iterable that should not contain the element.
    /// @param message   The message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable contains the element or if either of the iterable
    ///                              arguments is null.
    public static void assertDoesNotContain(final Object expected, final Iterable<?> actual,
                                            final @Nullable String message) {
        AssertDoesNotContain.assertDoesNotContain(expected, actual, message);
    }

    /// Test if an iterable does not contain a specific element. The elements are considered the same if the
    /// `equals` method returns true.
    ///
    /// @param expected  The element it should not contain
    /// @param actual    The iterable that should not contain the element.
    /// @param messageSupplier   The supplier to call top generate  message to supply if the assertion fails.
    /// @throws org.opentest4j.AssertionFailedError if the iterable contains the element or if either of the iterable
    ///                              arguments is null.
    public static void assertDoesNotContain(final Object expected, final Iterable<?> actual,
                                            final @Nullable Supplier<String> messageSupplier) {
        AssertDoesNotContain.assertDoesNotContain(expected, actual, messageSupplier);
    }
}
