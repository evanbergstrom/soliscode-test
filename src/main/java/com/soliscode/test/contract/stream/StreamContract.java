/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.stream;

import org.jspecify.annotations.Nullable;

/// **Contract for the [java.util.stream.Stream] interface.**
///
/// A test class implements it with a [com.soliscode.test.provider.StreamProvider] of new streams of the class under
/// test, the elements each holds and whether they are ordered; JUnit runs its test methods as the class's own. A class
/// whose streams detect reuse overrides
/// [com.soliscode.test.contract.support.StreamContractSupport#streamDetectsReuse()], and one whose second `close()`
/// runs no handler again overrides
/// [com.soliscode.test.contract.support.StreamContractSupport#closeRunsHandlersOnce()], to have them tested; the
/// JDK's streams do both.
///
/// It has a method contract for each method of `Stream` and `BaseStream`, overloads together, and [SingleUseContract];
/// each says how it reads the Javadoc of its method and of the `java.util.stream` package summary. The intermediate
/// operations are tested to be lazy, and for their results; the terminal ones for their results, in encounter order
/// where the stream is ordered, and the short-circuiting ones to end on an infinite stream; a parallel stream is
/// tested to give the results a sequential one does, where they do not depend on order.
///
/// Its functions work on any element type through an element's rank, its index among the provider's distinct elements
/// in first-occurrence order, and its expected results are computed from those elements with plain loops, never through
/// a stream. It reads the Javadoc more loosely in four places:
/// - The primitive streams are not tested: `mapToInt` and the other methods that return one are tested for their
///   results only.
/// - How often a function is called is not tested: `Stream`'s Javadoc lets an implementation "elide operations (or
///   entire stages)", and so their functions' calls.
/// - The threads a parallel stream runs on, and `forEach`'s order, are not tested.
/// - The static methods (`of`, `empty`, `iterate`, `generate`, `concat`, `builder`, `ofNullable`) are not tested: they
///   consult no stream under test.
///
/// ## Usage Examples
/// ```java
/// class ArrayListStreamTest extends AbstractTest implements StreamContract<Integer> {
///     @Override
///     public StreamProvider<Integer> streamProvider() {
///         return StreamProviders.stream(new ArrayList<>(List.of(3, 1, 4, 5, 9, 2, 6, 8)));
///     }
///
///     @Override
///     public boolean streamDetectsReuse() {
///         return true;
///     }
///
///     @Override
///     public boolean closeRunsHandlersOnce() {
///         return true;
///     }
/// }
/// ```
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see java.util.stream.Stream
public interface StreamContract<T extends @Nullable Object>
        extends FilterContract<T>, MapContract<T>, MapToIntContract<T>, MapToLongContract<T>, MapToDoubleContract<T>,
        FlatMapContract<T>, FlatMapToIntContract<T>, FlatMapToLongContract<T>, FlatMapToDoubleContract<T>,
        MapMultiContract<T>, MapMultiToIntContract<T>, MapMultiToLongContract<T>, MapMultiToDoubleContract<T>,
        DistinctContract<T>, SortedContract<T>, PeekContract<T>, LimitContract<T>, SkipContract<T>,
        TakeWhileContract<T>, DropWhileContract<T>, GatherContract<T>, ForEachContract<T>,
        ForEachOrderedContract<T>, ToArrayContract<T>, ReduceContract<T>, CollectContract<T>,
        ToListContract<T>, MinContract<T>, MaxContract<T>, CountContract<T>, AnyMatchContract<T>,
        AllMatchContract<T>, NoneMatchContract<T>, FindFirstContract<T>, FindAnyContract<T>,
        IteratorContract<T>, SpliteratorContract<T>, IsParallelContract<T>, SequentialContract<T>,
        ParallelContract<T>, UnorderedContract<T>, OnCloseContract<T>, CloseContract<T>, SingleUseContract<T> {
}
