/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.breakable;

import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterator;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.LongConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;
import java.util.function.UnaryOperator;
import java.util.stream.Collector;
import java.util.stream.DoubleStream;
import java.util.stream.Gatherer;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.jspecify.annotations.Nullable;

/// A stream that can be broken in well-defined ways, to show that
/// [com.soliscode.test.contract.stream.StreamContract] can fail.
///
/// It is made over a source of streams, and is the stream the source gives: each operation is its delegate's, and
/// each intermediate one returns a new `BreakableStream` over the delegate's result, with the same breaks. Unbroken,
/// it differs from its delegate in one way: it detects reuse itself, throwing `IllegalStateException` on a second
/// operation, as the JDK's streams do, so that [#REUSE_IS_NOT_DETECTED] can turn that off (each stage keeps how to
/// remake its delegate from the source). `parallel()`, `sequential()`, `unordered()` and `onClose` do not count as a
/// use, as they may return the stream itself, and `close()` may be called on a stream that has been used. It is made
/// with its constructor, and has no builder. An operation that refuses its arguments (a `null` function, a negative
/// `limit`) leaves the stream unused, as the JDK's do.
///
/// # Close handlers
/// Unbroken, `onClose` registers each handler on the delegate, so that closing any stage, a primitive one that
/// `mapToInt` returns included, is exactly the JDK's. Every stage made from one source also records the handlers in
/// one [StreamPipeline]. Where [#CLOSE_RUNS_THE_HANDLERS_IN_REVERSE], [#CLOSE_STOPS_AT_THE_FIRST_EXCEPTION],
/// [#CLOSE_DOES_NOT_SUPPRESS_LATER_EXCEPTIONS] or [#CLOSE_THROWS_ILLEGAL_ARGUMENT_ON_A_REPEATED_EXCEPTION] is set, the
/// handlers are instead run by one runner, which the stream registers on its source's stream when made and which runs
/// them as the break says. A source whose own close handlers throw then sees the runner's first exception added to its
/// own, with the runner's later ones nested under it, not added flat; and, where a handler throws the source's
/// exception again, a suppression cycle. The coverage subjects' sources have no handlers. The runner is set up when
/// the stream is made, so these four breaks work only when given to the constructor, not added later; so do
/// [#TAKE_WHILE_TAKES_NOTHING_WHEN_UNORDERED] and [#DROP_WHILE_DROPS_NOTHING_WHEN_UNORDERED], which read the source's
/// order then.
///
/// # Breaks
/// The breaks that are supported for this class are listed in the description of the method that they impact. A
/// break that reads a whole stream when traversed (a short-circuiting break, or [#SORTED_IS_NOT_STABLE]) reads it
/// through `StreamSupport.stream(Supplier, ...)`, so that it stays lazy; an eager break keeps its delegate's
/// `isParallel()` and closes it when the replacement is closed.
///
/// ## Thread Safety
/// As its delegate's: a stream is used by one caller, and its operations' functions are called as the delegate calls
/// them. The pipeline's handlers are kept in a synchronized list.
///
/// ## Serialization
/// It is not serializable, though every breakable is declared so: a stream cannot be. Serializing one throws
/// [NotSerializableException].
///
/// @param <T> the type of the elements
/// @since 0.1.8
/// @see Stream
public class BreakableStream<T extends @Nullable Object> extends AbstractBreakable implements Stream<T> {

    /// **Purpose:** `filter` runs before a terminal operation, where every intermediate operation is lazy.
    ///
    /// **Effect:** `filter` runs the delegate's `filter` to a list when called, and returns a stream over it.
    ///
    /// **Affected Methods:** `filter`
    public static final Break FILTER_IS_EAGER =
            new Break("filter is eager");

    /// **Purpose:** `map` runs before a terminal operation, where every intermediate operation is lazy.
    ///
    /// **Effect:** `map` runs the delegate's `map` to a list when called, and returns a stream over it.
    ///
    /// **Affected Methods:** `map`
    public static final Break MAP_IS_EAGER =
            new Break("map is eager");

    /// **Purpose:** `flatMap` runs before a terminal operation, where every intermediate operation is lazy.
    ///
    /// **Effect:** `flatMap` runs the delegate's `flatMap` to a list when called, and returns a stream over it.
    ///
    /// **Affected Methods:** `flatMap`
    public static final Break FLAT_MAP_IS_EAGER =
            new Break("flatMap is eager");

    /// **Purpose:** `mapMulti` runs before a terminal operation, where every intermediate operation is lazy.
    ///
    /// **Effect:** `mapMulti` runs the delegate's `mapMulti` to a list when called, and returns a stream over it.
    ///
    /// **Affected Methods:** `mapMulti`
    public static final Break MAP_MULTI_IS_EAGER =
            new Break("mapMulti is eager");

    /// **Purpose:** `distinct` reads the stream before a terminal operation, where every intermediate operation is
    /// lazy.
    ///
    /// **Effect:** `distinct` runs the delegate's `distinct` to a list when called, and returns a stream over it.
    ///
    /// **Affected Methods:** `distinct`
    public static final Break DISTINCT_IS_EAGER =
            new Break("distinct is eager");

    /// **Purpose:** `sorted` reads the stream before a terminal operation, where every intermediate operation is lazy.
    ///
    /// **Effect:** Both forms of `sorted` run the delegate's to a list when called, and return a stream over it.
    ///
    /// **Affected Methods:** `sorted`
    public static final Break SORTED_IS_EAGER =
            new Break("sorted is eager");

    /// **Purpose:** `peek` runs its action before a terminal operation, where every intermediate operation is lazy.
    ///
    /// **Effect:** `peek` runs the delegate's `peek` to a list when called, and returns a stream over it.
    ///
    /// **Affected Methods:** `peek`
    public static final Break PEEK_IS_EAGER =
            new Break("peek is eager");

    /// **Purpose:** `limit` reads the stream before a terminal operation, where every intermediate operation is lazy.
    ///
    /// **Effect:** `limit` runs the delegate's `limit` to a list when called, and returns a stream over it.
    ///
    /// **Affected Methods:** `limit`
    public static final Break LIMIT_IS_EAGER =
            new Break("limit is eager");

    /// **Purpose:** `skip` reads the stream before a terminal operation, where every intermediate operation is lazy.
    ///
    /// **Effect:** `skip` runs the delegate's `skip` to a list when called, and returns a stream over it.
    ///
    /// **Affected Methods:** `skip`
    public static final Break SKIP_IS_EAGER =
            new Break("skip is eager");

    /// **Purpose:** `takeWhile` runs its predicate before a terminal operation, where every intermediate operation is
    /// lazy.
    ///
    /// **Effect:** `takeWhile` runs the delegate's `takeWhile` to a list when called, and returns a stream over it.
    ///
    /// **Affected Methods:** `takeWhile`
    public static final Break TAKE_WHILE_IS_EAGER =
            new Break("takeWhile is eager");

    /// **Purpose:** `dropWhile` runs its predicate before a terminal operation, where every intermediate operation is
    /// lazy.
    ///
    /// **Effect:** `dropWhile` runs the delegate's `dropWhile` to a list when called, and returns a stream over it.
    ///
    /// **Affected Methods:** `dropWhile`
    public static final Break DROP_WHILE_IS_EAGER =
            new Break("dropWhile is eager");

    /// **Purpose:** `gather` runs its gatherer before a terminal operation, where every intermediate operation is lazy.
    ///
    /// **Effect:** `gather` runs the delegate's `gather` to a list when called, and returns a stream over it.
    ///
    /// **Affected Methods:** `gather`
    public static final Break GATHER_IS_EAGER =
            new Break("gather is eager");

    /// **Purpose:** `onClose` runs its handler when called, where it is an intermediate operation whose handler runs on
    /// `close()`.
    ///
    /// **Effect:** `onClose` runs the handler, and neither records nor registers it.
    ///
    /// **Affected Methods:** `onClose`
    public static final Break ON_CLOSE_RUNS_THE_HANDLER_AT_ONCE =
            new Break("onClose runs the handler at once");

    /// **Purpose:** `filter` keeps the wrong elements.
    ///
    /// **Effect:** `filter` keeps the elements that do not match, and drops those that do.
    ///
    /// **Affected Methods:** `filter`
    public static final Break FILTER_INVERTS_THE_PREDICATE =
            new Break("filter keeps the elements that do not match");

    /// **Purpose:** `map` loses an element.
    ///
    /// **Effect:** `map` maps all but the first element.
    ///
    /// **Affected Methods:** `map`
    public static final Break MAP_SKIPS_THE_FIRST_ELEMENT =
            new Break("map skips the first element");

    /// **Purpose:** `mapToInt` loses an element.
    ///
    /// **Effect:** `mapToInt` maps all but the first element.
    ///
    /// **Affected Methods:** `mapToInt`
    public static final Break MAP_TO_INT_SKIPS_THE_FIRST_ELEMENT =
            new Break("mapToInt skips the first element");

    /// **Purpose:** `mapToLong` loses an element.
    ///
    /// **Effect:** `mapToLong` maps all but the first element.
    ///
    /// **Affected Methods:** `mapToLong`
    public static final Break MAP_TO_LONG_SKIPS_THE_FIRST_ELEMENT =
            new Break("mapToLong skips the first element");

    /// **Purpose:** `mapToDouble` loses an element.
    ///
    /// **Effect:** `mapToDouble` maps all but the first element.
    ///
    /// **Affected Methods:** `mapToDouble`
    public static final Break MAP_TO_DOUBLE_SKIPS_THE_FIRST_ELEMENT =
            new Break("mapToDouble skips the first element");

    /// **Purpose:** `flatMap` loses elements of the mapped streams.
    ///
    /// **Effect:** `flatMap` keeps only the first element of each mapped stream (`limit(1)`, which still closes it).
    ///
    /// **Affected Methods:** `flatMap`
    public static final Break FLAT_MAP_KEEPS_ONE_OF_EACH =
            new Break("flatMap keeps one element of each mapped stream");

    /// **Purpose:** `flatMap` refuses a `null` mapped stream, which its Javadoc says is taken as empty.
    ///
    /// **Effect:** `flatMap` throws `NullPointerException` when the function returns `null`.
    ///
    /// **Affected Methods:** `flatMap`
    public static final Break FLAT_MAP_REFUSES_A_NULL_STREAM =
            new Break("flatMap refuses a null mapped stream");

    /// **Purpose:** `flatMap` reads each mapped stream whole, so a short-circuiting operation after it cannot end on an
    /// infinite one.
    ///
    /// **Effect:** `flatMap` reads each mapped stream to a list, closing it, and gives the list's elements.
    ///
    /// **Affected Methods:** `flatMap`
    public static final Break FLAT_MAP_READS_MAPPED_STREAMS_EAGERLY =
            new Break("flatMap reads each mapped stream to its end");

    /// **Purpose:** `flatMap` leaves each mapped stream open, where its Javadoc says each is closed after its contents
    /// are placed into the stream.
    ///
    /// **Effect:** `flatMap` reads each mapped stream through its spliterator, in a new stream that does not close it.
    /// Read so, a mapped stream that itself `flatMap`s an infinite one may be read whole, as the JDK's spliterators of
    /// such pipelines do, so the break also stops a short-circuiting operation ending on one; the contract's mapped
    /// streams are not such.
    ///
    /// **Affected Methods:** `flatMap`
    public static final Break FLAT_MAP_DOES_NOT_CLOSE_THE_MAPPED_STREAMS =
            new Break("flatMap does not close the mapped streams");

    /// **Purpose:** `flatMapToInt` loses an element.
    ///
    /// **Effect:** `flatMapToInt` maps all but the first element.
    ///
    /// **Affected Methods:** `flatMapToInt`
    public static final Break FLAT_MAP_TO_INT_SKIPS_THE_FIRST_ELEMENT =
            new Break("flatMapToInt skips the first element");

    /// **Purpose:** `flatMapToLong` loses an element.
    ///
    /// **Effect:** `flatMapToLong` maps all but the first element.
    ///
    /// **Affected Methods:** `flatMapToLong`
    public static final Break FLAT_MAP_TO_LONG_SKIPS_THE_FIRST_ELEMENT =
            new Break("flatMapToLong skips the first element");

    /// **Purpose:** `flatMapToDouble` loses an element.
    ///
    /// **Effect:** `flatMapToDouble` maps all but the first element.
    ///
    /// **Affected Methods:** `flatMapToDouble`
    public static final Break FLAT_MAP_TO_DOUBLE_SKIPS_THE_FIRST_ELEMENT =
            new Break("flatMapToDouble skips the first element");

    /// **Purpose:** `mapMulti` loses an element.
    ///
    /// **Effect:** `mapMulti` maps all but the first element.
    ///
    /// **Affected Methods:** `mapMulti`
    public static final Break MAP_MULTI_SKIPS_THE_FIRST_ELEMENT =
            new Break("mapMulti skips the first element");

    /// **Purpose:** `mapMultiToInt` loses an element.
    ///
    /// **Effect:** `mapMultiToInt` maps all but the first element.
    ///
    /// **Affected Methods:** `mapMultiToInt`
    public static final Break MAP_MULTI_TO_INT_SKIPS_THE_FIRST_ELEMENT =
            new Break("mapMultiToInt skips the first element");

    /// **Purpose:** `mapMultiToLong` loses an element.
    ///
    /// **Effect:** `mapMultiToLong` maps all but the first element.
    ///
    /// **Affected Methods:** `mapMultiToLong`
    public static final Break MAP_MULTI_TO_LONG_SKIPS_THE_FIRST_ELEMENT =
            new Break("mapMultiToLong skips the first element");

    /// **Purpose:** `mapMultiToDouble` loses an element.
    ///
    /// **Effect:** `mapMultiToDouble` maps all but the first element.
    ///
    /// **Affected Methods:** `mapMultiToDouble`
    public static final Break MAP_MULTI_TO_DOUBLE_SKIPS_THE_FIRST_ELEMENT =
            new Break("mapMultiToDouble skips the first element");

    /// **Purpose:** `distinct` keeps equal elements.
    ///
    /// **Effect:** `distinct` returns a stream of the same elements.
    ///
    /// **Affected Methods:** `distinct`
    public static final Break DISTINCT_KEEPS_DUPLICATES =
            new Break("distinct keeps duplicates");

    /// **Purpose:** `sorted(Comparator)` does not sort.
    ///
    /// **Effect:** `sorted(Comparator)` returns a stream of the elements in their order.
    ///
    /// **Affected Methods:** `sorted`
    public static final Break SORTED_IGNORES_THE_COMPARATOR =
            new Break("sorted ignores the comparator");

    /// **Purpose:** `sorted()` sorts in the wrong order.
    ///
    /// **Effect:** `sorted()` sorts by `Comparator.reverseOrder()`.
    ///
    /// **Affected Methods:** `sorted`
    public static final Break SORTED_REVERSES_THE_NATURAL_ORDER =
            new Break("sorted sorts in reverse natural order");

    /// **Purpose:** `sorted(Comparator)` reorders elements that compare equal, where an ordered stream's sort is
    /// stable.
    ///
    /// **Effect:** `sorted(Comparator)` sorts the elements in reverse encounter order, stably, so that ties come out
    /// reversed; it reads them only when traversed.
    ///
    /// **Affected Methods:** `sorted`
    public static final Break SORTED_IS_NOT_STABLE =
            new Break("sorted is not stable");

    /// **Purpose:** `peek` does not perform its action.
    ///
    /// **Effect:** `peek` returns a stream of the same elements, and never calls the action.
    ///
    /// **Affected Methods:** `peek`
    public static final Break PEEK_DOES_NOT_CALL_THE_ACTION =
            new Break("peek does not call the action");

    /// **Purpose:** `limit(n)` keeps too many elements.
    ///
    /// **Effect:** `limit(n)` keeps `n + 1` elements.
    ///
    /// **Affected Methods:** `limit`
    public static final Break LIMIT_TAKES_ONE_MORE =
            new Break("limit takes one element more");

    /// **Purpose:** `limit` accepts a negative size, where it throws `IllegalArgumentException`.
    ///
    /// **Effect:** `limit(n)` with `n` negative is `limit(0)`.
    ///
    /// **Affected Methods:** `limit`
    public static final Break LIMIT_ACCEPTS_A_NEGATIVE_SIZE =
            new Break("limit accepts a negative size");

    /// **Purpose:** `skip(n)` keeps too many elements.
    ///
    /// **Effect:** `skip(n)` with `n` positive is `skip(n - 1)`.
    ///
    /// **Affected Methods:** `skip`
    public static final Break SKIP_SKIPS_ONE_FEWER =
            new Break("skip skips one element fewer");

    /// **Purpose:** `skip` accepts a negative count, where it throws `IllegalArgumentException`.
    ///
    /// **Effect:** `skip(n)` with `n` negative is `skip(0)`.
    ///
    /// **Affected Methods:** `skip`
    public static final Break SKIP_ACCEPTS_A_NEGATIVE_COUNT =
            new Break("skip accepts a negative count");

    /// **Purpose:** `takeWhile` keeps matching elements after the first that does not match.
    ///
    /// **Effect:** `takeWhile(p)` is `filter(p)`.
    ///
    /// **Affected Methods:** `takeWhile`
    public static final Break TAKE_WHILE_FILTERS =
            new Break("takeWhile filters");

    /// **Purpose:** `takeWhile` of an unordered stream takes nothing even when every element matches.
    ///
    /// **Effect:** `takeWhile` of a stage without an encounter order (an unordered source's, or after `unordered()`,
    /// until a `sorted`) gives no element. The source's order is read when the stream is made, so the break works only
    /// when given to the constructor, not added later.
    ///
    /// **Affected Methods:** `takeWhile`
    public static final Break TAKE_WHILE_TAKES_NOTHING_WHEN_UNORDERED =
            new Break("takeWhile of an unordered stream takes nothing");

    /// **Purpose:** `dropWhile` drops matching elements after the first that does not match.
    ///
    /// **Effect:** `dropWhile(p)` is `filter(p.negate())`.
    ///
    /// **Affected Methods:** `dropWhile`
    public static final Break DROP_WHILE_FILTERS =
            new Break("dropWhile filters");

    /// **Purpose:** `dropWhile` of an unordered stream drops nothing even when every element matches.
    ///
    /// **Effect:** `dropWhile` of a stage without an encounter order (an unordered source's, or after `unordered()`,
    /// until a `sorted`) gives every element. The source's order is read when the stream is made, so the break works
    /// only when given to the constructor, not added later.
    ///
    /// **Affected Methods:** `dropWhile`
    public static final Break DROP_WHILE_DROPS_NOTHING_WHEN_UNORDERED =
            new Break("dropWhile of an unordered stream drops nothing");

    /// **Purpose:** `gather` loses an element.
    ///
    /// **Effect:** `gather` gathers all but the first element.
    ///
    /// **Affected Methods:** `gather`
    public static final Break GATHER_SKIPS_THE_FIRST_ELEMENT =
            new Break("gather skips the first element");

    /// **Purpose:** `forEach` does not perform its action on every element.
    ///
    /// **Effect:** `forEach` performs its action on all but the first element.
    ///
    /// **Affected Methods:** `forEach`
    public static final Break FOR_EACH_SKIPS_THE_FIRST_ELEMENT =
            new Break("forEach skips the first element");

    /// **Purpose:** `forEachOrdered` does not keep the encounter order.
    ///
    /// **Effect:** `forEachOrdered` reads the elements to a list and performs the action on them last first.
    ///
    /// **Affected Methods:** `forEachOrdered`
    public static final Break FOR_EACH_ORDERED_REVERSES =
            new Break("forEachOrdered reverses the order");

    /// **Purpose:** `toArray()` loses an element.
    ///
    /// **Effect:** `toArray()` gives all but the first element; `toArray(IntFunction)` is unchanged.
    ///
    /// **Affected Methods:** `toArray`
    public static final Break TO_ARRAY_SKIPS_THE_FIRST_ELEMENT =
            new Break("toArray skips the first element");

    /// **Purpose:** `toArray(IntFunction)` returns an array its generator did not make.
    ///
    /// **Effect:** `toArray(IntFunction)` copies the delegate's result into a new array of the same type.
    ///
    /// **Affected Methods:** `toArray`
    public static final Break TO_ARRAY_DOES_NOT_USE_THE_GENERATOR =
            new Break("toArray does not return the generator's array");

    /// **Purpose:** `reduce(BinaryOperator)` reduces out of encounter order.
    ///
    /// **Effect:** `reduce(BinaryOperator)` calls the accumulator with its arguments swapped.
    ///
    /// **Affected Methods:** `reduce`
    public static final Break REDUCE_SWAPS_THE_ACCUMULATOR_ARGUMENTS =
            new Break("reduce swaps the accumulator's arguments");

    /// **Purpose:** `reduce(BinaryOperator)` of an empty stream throws, where it is empty.
    ///
    /// **Effect:** `reduce(BinaryOperator)` throws `NoSuchElementException` when the stream is empty.
    ///
    /// **Affected Methods:** `reduce`
    public static final Break REDUCE_THROWS_WHEN_EMPTY =
            new Break("reduce throws when empty");

    /// **Purpose:** `reduce(identity, BinaryOperator)` of an empty stream throws, where it gives the identity.
    ///
    /// **Effect:** `reduce(identity, BinaryOperator)` throws `NoSuchElementException` when the stream is empty.
    ///
    /// **Affected Methods:** `reduce`
    public static final Break REDUCE_WITH_AN_IDENTITY_THROWS_WHEN_EMPTY =
            new Break("reduce with an identity throws when empty");

    /// **Purpose:** `reduce(identity, BiFunction, BinaryOperator)` loses an element.
    ///
    /// **Effect:** `reduce(identity, BiFunction, BinaryOperator)` reduces all but the first element.
    ///
    /// **Affected Methods:** `reduce`
    public static final Break REDUCE_WITH_A_COMBINER_SKIPS_THE_FIRST_ELEMENT =
            new Break("reduce with a combiner skips the first element");

    /// **Purpose:** `reduce(identity, BiFunction, BinaryOperator)` combines out of encounter order, in parallel.
    ///
    /// **Effect:** `reduce(identity, BiFunction, BinaryOperator)` calls the combiner with its arguments swapped.
    ///
    /// **Affected Methods:** `reduce`
    public static final Break REDUCE_SWAPS_THE_COMBINER_ARGUMENTS =
            new Break("reduce swaps the combiner's arguments");

    /// **Purpose:** `collect(Supplier, BiConsumer, BiConsumer)` loses an element.
    ///
    /// **Effect:** `collect(Supplier, BiConsumer, BiConsumer)` collects all but the first element.
    ///
    /// **Affected Methods:** `collect`
    public static final Break COLLECT_SKIPS_THE_FIRST_ELEMENT =
            new Break("collect skips the first element");

    /// **Purpose:** `collect(Supplier, BiConsumer, BiConsumer)` combines out of encounter order, in parallel.
    ///
    /// **Effect:** `collect(Supplier, BiConsumer, BiConsumer)` calls the combiner with its arguments swapped, so that
    /// the second part takes in the first, which is then discarded.
    ///
    /// **Affected Methods:** `collect`
    public static final Break COLLECT_SWAPS_THE_COMBINER_ARGUMENTS =
            new Break("collect swaps the combiner's arguments");

    /// **Purpose:** `collect(Collector)` loses an element.
    ///
    /// **Effect:** `collect(Collector)` collects all but the first element.
    ///
    /// **Affected Methods:** `collect`
    public static final Break COLLECT_WITH_A_COLLECTOR_SKIPS_THE_FIRST_ELEMENT =
            new Break("collect with a collector skips the first element");

    /// **Purpose:** `collect(Collector)` combines out of encounter order, in parallel.
    ///
    /// **Effect:** `collect(Collector)` collects with the collector's combiner given its arguments swapped.
    ///
    /// **Affected Methods:** `collect`
    public static final Break COLLECT_WITH_A_COLLECTOR_SWAPS_THE_COMBINER_ARGUMENTS =
            new Break("collect with a collector swaps the combiner's arguments");

    /// **Purpose:** `toList()` loses an element.
    ///
    /// **Effect:** `toList()` gives all but the first element.
    ///
    /// **Affected Methods:** `toList`
    public static final Break TO_LIST_SKIPS_THE_FIRST_ELEMENT =
            new Break("toList skips the first element");

    /// **Purpose:** `toList()` returns a list that can be changed, where it is unmodifiable.
    ///
    /// **Effect:** `toList()` returns a new `ArrayList` of the elements.
    ///
    /// **Affected Methods:** `toList`
    public static final Break TO_LIST_IS_MODIFIABLE =
            new Break("toList is modifiable");

    /// **Purpose:** `min` gives the wrong element.
    ///
    /// **Effect:** `min(c)` is `max(c)`.
    ///
    /// **Affected Methods:** `min`
    public static final Break MIN_RETURNS_THE_MAXIMUM =
            new Break("min returns the maximum");

    /// **Purpose:** `min` of an empty stream throws, where it is empty.
    ///
    /// **Effect:** `min` throws `NoSuchElementException` when the stream is empty.
    ///
    /// **Affected Methods:** `min`
    public static final Break MIN_THROWS_WHEN_EMPTY =
            new Break("min throws when empty");

    /// **Purpose:** `max` gives the wrong element.
    ///
    /// **Effect:** `max(c)` is `min(c)`.
    ///
    /// **Affected Methods:** `max`
    public static final Break MAX_RETURNS_THE_MINIMUM =
            new Break("max returns the minimum");

    /// **Purpose:** `max` of an empty stream throws, where it is empty.
    ///
    /// **Effect:** `max` throws `NoSuchElementException` when the stream is empty.
    ///
    /// **Affected Methods:** `max`
    public static final Break MAX_THROWS_WHEN_EMPTY =
            new Break("max throws when empty");

    /// **Purpose:** `count` is wrong.
    ///
    /// **Effect:** `count()` is one more than the number of elements.
    ///
    /// **Affected Methods:** `count`
    public static final Break COUNT_COUNTS_ONE_MORE =
            new Break("count counts one more");

    /// **Purpose:** `anyMatch` is wrong where some but not all elements match, and for an empty stream.
    ///
    /// **Effect:** `anyMatch(p)` is `allMatch(p)`.
    ///
    /// **Affected Methods:** `anyMatch`
    public static final Break ANY_MATCH_REQUIRES_ALL =
            new Break("anyMatch requires every element to match");

    /// **Purpose:** `allMatch` is wrong where some but not all elements match, and for an empty stream.
    ///
    /// **Effect:** `allMatch(p)` is `anyMatch(p)`.
    ///
    /// **Affected Methods:** `allMatch`
    public static final Break ALL_MATCH_REQUIRES_ANY =
            new Break("allMatch requires only some element to match");

    /// **Purpose:** `noneMatch` is wrong where some but not all elements match, and for an empty stream.
    ///
    /// **Effect:** `noneMatch(p)` is `!allMatch(p)`.
    ///
    /// **Affected Methods:** `noneMatch`
    public static final Break NONE_MATCH_IS_NOT_ALL_MATCH =
            new Break("noneMatch is whether not every element matches");

    /// **Purpose:** `findFirst` gives the wrong element.
    ///
    /// **Effect:** `findFirst()` gives the second element.
    ///
    /// **Affected Methods:** `findFirst`
    public static final Break FIND_FIRST_SKIPS_THE_FIRST_ELEMENT =
            new Break("findFirst skips the first element");

    /// **Purpose:** `findFirst` of an empty stream throws, where it is empty.
    ///
    /// **Effect:** `findFirst()` throws `NoSuchElementException` when the stream is empty.
    ///
    /// **Affected Methods:** `findFirst`
    public static final Break FIND_FIRST_THROWS_WHEN_EMPTY =
            new Break("findFirst throws when empty");

    /// **Purpose:** `findAny` finds nothing in a stream that has elements.
    ///
    /// **Effect:** `findAny()` gives `Optional.empty()` for a stream that has elements.
    ///
    /// **Affected Methods:** `findAny`
    public static final Break FIND_ANY_RETURNS_EMPTY =
            new Break("findAny returns empty");

    /// **Purpose:** `findAny` of an empty stream throws, where it is empty.
    ///
    /// **Effect:** `findAny()` throws `NoSuchElementException` when the stream is empty.
    ///
    /// **Affected Methods:** `findAny`
    public static final Break FIND_ANY_THROWS_WHEN_EMPTY =
            new Break("findAny throws when empty");

    /// **Purpose:** `limit` reads the whole stream, so it cannot end on an infinite one.
    ///
    /// **Effect:** `limit` reads the delegate to a list, lazily, when traversed, and takes from the list.
    ///
    /// **Affected Methods:** `limit`
    public static final Break LIMIT_DOES_NOT_SHORT_CIRCUIT =
            new Break("limit does not short-circuit");

    /// **Purpose:** `takeWhile` reads the whole stream, so it cannot end on an infinite one.
    ///
    /// **Effect:** `takeWhile` reads the delegate to a list, lazily, when traversed, and takes from the list.
    ///
    /// **Affected Methods:** `takeWhile`
    public static final Break TAKE_WHILE_DOES_NOT_SHORT_CIRCUIT =
            new Break("takeWhile does not short-circuit");

    /// **Purpose:** `findFirst` reads the whole stream, so it cannot end on an infinite one.
    ///
    /// **Effect:** `findFirst` reads the delegate to a list first.
    ///
    /// **Affected Methods:** `findFirst`
    public static final Break FIND_FIRST_DOES_NOT_SHORT_CIRCUIT =
            new Break("findFirst does not short-circuit");

    /// **Purpose:** `findAny` reads the whole stream, so it cannot end on an infinite one.
    ///
    /// **Effect:** `findAny` reads the delegate to a list first.
    ///
    /// **Affected Methods:** `findAny`
    public static final Break FIND_ANY_DOES_NOT_SHORT_CIRCUIT =
            new Break("findAny does not short-circuit");

    /// **Purpose:** `anyMatch` reads the whole stream, so it cannot end on an infinite one.
    ///
    /// **Effect:** `anyMatch` reads the delegate to a list first.
    ///
    /// **Affected Methods:** `anyMatch`
    public static final Break ANY_MATCH_DOES_NOT_SHORT_CIRCUIT =
            new Break("anyMatch does not short-circuit");

    /// **Purpose:** `allMatch` reads the whole stream, so it cannot end on an infinite one.
    ///
    /// **Effect:** `allMatch` reads the delegate to a list first.
    ///
    /// **Affected Methods:** `allMatch`
    public static final Break ALL_MATCH_DOES_NOT_SHORT_CIRCUIT =
            new Break("allMatch does not short-circuit");

    /// **Purpose:** `noneMatch` reads the whole stream, so it cannot end on an infinite one.
    ///
    /// **Effect:** `noneMatch` reads the delegate to a list first.
    ///
    /// **Affected Methods:** `noneMatch`
    public static final Break NONE_MATCH_DOES_NOT_SHORT_CIRCUIT =
            new Break("noneMatch does not short-circuit");

    /// **Purpose:** `iterator()` loses an element.
    ///
    /// **Effect:** `iterator()` iterates all but the first element.
    ///
    /// **Affected Methods:** `iterator`
    public static final Break ITERATOR_SKIPS_THE_FIRST_ELEMENT =
            new Break("the stream's iterator skips the first element");

    /// **Purpose:** `spliterator()` loses an element.
    ///
    /// **Effect:** `spliterator()` covers all but the first element.
    ///
    /// **Affected Methods:** `spliterator`
    public static final Break SPLITERATOR_SKIPS_THE_FIRST_ELEMENT =
            new Break("the stream's spliterator skips the first element");

    /// **Purpose:** `isParallel` is wrong for a parallel stream.
    ///
    /// **Effect:** `isParallel()` returns `false`.
    ///
    /// **Affected Methods:** `isParallel`
    public static final Break IS_PARALLEL_IS_ALWAYS_FALSE =
            new Break("isParallel is always false");

    /// **Purpose:** `sequential()` does not make a parallel stream sequential.
    ///
    /// **Effect:** `sequential()` returns a stream over the same delegate, parallel or not.
    ///
    /// **Affected Methods:** `sequential`
    public static final Break SEQUENTIAL_IS_IGNORED =
            new Break("sequential is ignored");

    /// **Purpose:** `sequential()` loses an element, where it returns an equivalent stream.
    ///
    /// **Effect:** `sequential()` returns a stream of all but the first element.
    ///
    /// **Affected Methods:** `sequential`
    public static final Break SEQUENTIAL_SKIPS_THE_FIRST_ELEMENT =
            new Break("sequential skips the first element");

    /// **Purpose:** `parallel()` does not make a sequential stream parallel.
    ///
    /// **Effect:** `parallel()` returns a stream over the same delegate, parallel or not.
    ///
    /// **Affected Methods:** `parallel`
    public static final Break PARALLEL_IS_IGNORED =
            new Break("parallel is ignored");

    /// **Purpose:** `parallel()` loses an element, where it returns an equivalent stream.
    ///
    /// **Effect:** `parallel()` returns a stream of all but the first element.
    ///
    /// **Affected Methods:** `parallel`
    public static final Break PARALLEL_SKIPS_THE_FIRST_ELEMENT =
            new Break("parallel skips the first element");

    /// **Purpose:** `unordered()` loses an element, where it returns an equivalent stream.
    ///
    /// **Effect:** `unordered()` returns a stream of all but the first element.
    ///
    /// **Affected Methods:** `unordered`
    public static final Break UNORDERED_SKIPS_THE_FIRST_ELEMENT =
            new Break("unordered skips the first element");

    /// **Purpose:** `unordered()` keeps the encounter order, where it returns "an equivalent stream that is
    /// unordered".
    ///
    /// **Effect:** `unordered()` returns a stream over the same delegate, ordered or not.
    ///
    /// **Affected Methods:** `unordered`
    public static final Break UNORDERED_KEEPS_THE_ORDER =
            new Break("unordered keeps the encounter order");

    /// **Purpose:** `onClose` loses an element, where it returns an equivalent stream.
    ///
    /// **Effect:** `onClose` returns a stream of all but the first element, with the handler.
    ///
    /// **Affected Methods:** `onClose`
    public static final Break ON_CLOSE_SKIPS_THE_FIRST_ELEMENT =
            new Break("onClose skips the first element");

    /// **Purpose:** Closing the `IntStream` `mapToInt` returns does not run the pipeline's close handlers, nor closing
    /// the stream run the `IntStream`'s.
    ///
    /// **Effect:** `mapToInt` returns an `IntStream` over the delegate's spliterator, a pipeline of its own that the
    /// delegate's close does not reach.
    ///
    /// **Affected Methods:** `mapToInt`
    public static final Break MAP_TO_INT_LOSES_THE_CLOSE_HANDLERS =
            new Break("mapToInt loses the close handlers");

    /// **Purpose:** `close()` runs the handlers out of the order they were added.
    ///
    /// **Effect:** The handlers are run by this stream's runner, set up when the stream is made (so the break works
    /// only when given to the constructor, not added later), last added first.
    ///
    /// **Affected Methods:** `onClose`, `close`
    public static final Break CLOSE_RUNS_THE_HANDLERS_IN_REVERSE =
            new Break("close runs the handlers in reverse");

    /// **Purpose:** `close()` does not run every handler when one throws.
    ///
    /// **Effect:** The handlers are run by this stream's runner, set up when the stream is made (so the break works
    /// only when given to the constructor, not added later), which stops at the first exception.
    ///
    /// **Affected Methods:** `onClose`, `close`
    public static final Break CLOSE_STOPS_AT_THE_FIRST_EXCEPTION =
            new Break("close stops at the first exception");

    /// **Purpose:** `close()` loses the exceptions after the first, where they are suppressed in it.
    ///
    /// **Effect:** The handlers are run by this stream's runner, set up when the stream is made (so the break works
    /// only when given to the constructor, not added later), which throws the first exception and drops the rest.
    ///
    /// **Affected Methods:** `onClose`, `close`
    public static final Break CLOSE_DOES_NOT_SUPPRESS_LATER_EXCEPTIONS =
            new Break("close drops the later exceptions");

    /// **Purpose:** `close()` fails when a later handler throws the first exception again, which cannot suppress
    /// itself.
    ///
    /// **Effect:** The handlers are run by this stream's runner, set up when the stream is made (so the break works
    /// only when given to the constructor, not added later), which adds every later exception to the first as
    /// suppressed, the first itself included, so that `close()` throws `IllegalArgumentException`.
    ///
    /// **Affected Methods:** `onClose`, `close`
    public static final Break CLOSE_THROWS_ILLEGAL_ARGUMENT_ON_A_REPEATED_EXCEPTION =
            new Break("close suppresses a repeated exception in itself");

    /// **Purpose:** A second `close()` runs the handlers again.
    ///
    /// **Effect:** A second `close()` of the pipeline runs every handler added to it again.
    ///
    /// **Affected Methods:** `close`
    public static final Break CLOSE_RUNS_THE_HANDLERS_AGAIN =
            new Break("close runs the handlers again");

    /// **Purpose:** A stream that has been used can be used again, where a claim says it throws
    /// `IllegalStateException`.
    ///
    /// **Effect:** A second operation on a stream runs on a new delegate, remade from the source, rather than throwing.
    /// A reuse after `parallel()`, `sequential()`, `unordered()` or `onClose`, which share their stream's delegate, is
    /// still the JDK's to detect.
    ///
    /// **Affected Methods:** every operation
    public static final Break REUSE_IS_NOT_DETECTED =
            new Break("reuse is not detected");

    @Serial
    private static final long serialVersionUID = 1L;

    /// The message of a reuse, as the JDK's.
    private static final String REUSED = "stream has already been operated upon or closed";

    /// The stream this one is.
    private final transient Stream<T> delegate;

    /// Makes a new delegate equivalent to this stage from the source, for [#REUSE_IS_NOT_DETECTED].
    private final transient Supplier<Stream<T>> remake;

    /// What every stage made from the source shares.
    private final transient StreamPipeline pipeline;

    /// Whether this stage has an encounter order, for [#TAKE_WHILE_TAKES_NOTHING_WHEN_UNORDERED] and
    /// [#DROP_WHILE_DROPS_NOTHING_WHEN_UNORDERED]: the source's, read only where one of them is set, then cleared by
    /// `unordered()` and set by `sorted`, the operations of the JDK's streams that change it.
    private final boolean ordered;

    /// Whether an operation has used this stream.
    private boolean used;

    /// Creates a stream over the stream the source gives, with the given breaks.
    ///
    /// @param source makes the stream this one is; it is called once, again for a probe stream (which is closed) where
    ///               [#TAKE_WHILE_TAKES_NOTHING_WHEN_UNORDERED] or [#DROP_WHILE_DROPS_NOTHING_WHEN_UNORDERED] is
    ///               set, and again on each reuse with [#REUSE_IS_NOT_DETECTED]
    /// @param breaks the breaks, copied
    /// @throws NullPointerException if `source` or `breaks` is null, or `source` gives null
    public BreakableStream(final Supplier<? extends Stream<T>> source, final Set<Break> breaks) {
        super(breaks, Map.of(), false);
        Objects.requireNonNull(source, "source");
        this.pipeline = new StreamPipeline(hasBreak(CLOSE_RUNS_THE_HANDLERS_IN_REVERSE),
                hasBreak(CLOSE_STOPS_AT_THE_FIRST_EXCEPTION), hasBreak(CLOSE_DOES_NOT_SUPPRESS_LATER_EXCEPTIONS),
                hasBreak(CLOSE_THROWS_ILLEGAL_ARGUMENT_ON_A_REPEATED_EXCEPTION));
        Supplier<Stream<T>> made = () -> Objects.requireNonNull(source.get(), "the source gave no stream");
        StreamPipeline shared = pipeline;
        this.remake = made;
        this.delegate = shared.runsHandlers() ? made.get().onClose(shared::run) : made.get();
        shared.first(delegate);
        boolean orderMatters = hasBreak(TAKE_WHILE_TAKES_NOTHING_WHEN_UNORDERED)
                || hasBreak(DROP_WHILE_DROPS_NOTHING_WHEN_UNORDERED);
        this.ordered = !orderMatters || isOrdered(made);
    }


    /// Creates a stage of the pipeline `parent` belongs to, with its breaks.
    private BreakableStream(final BreakableStream<?> parent, final Stream<T> delegateArg,
                            final Supplier<Stream<T>> remakeArg, final boolean orderedArg) {
        super(parent);
        this.pipeline = parent.pipeline;
        this.delegate = delegateArg;
        this.remake = remakeArg;
        this.ordered = orderedArg;
    }

    /// Whether the source's streams have an encounter order, read from a stream of its own, which it closes.
    private static boolean isOrdered(final Supplier<? extends Stream<?>> source) {
        try (Stream<?> probe = source.get()) {
            return probe.spliterator().hasCharacteristics(Spliterator.ORDERED);
        }
    }

    // ========== The machinery ==========

    /// Returns the delegate for an operation, and marks this stream used; on a reuse, throws, or with
    /// [#REUSE_IS_NOT_DETECTED], returns a new delegate remade from the source.
    private Stream<T> use() {
        Stream<T> d = current();
        used = true;
        return d;
    }

    /// Returns the delegate for an operation, without marking this stream used; on a reuse, throws, or with
    /// [#REUSE_IS_NOT_DETECTED], returns a new delegate remade from the source.
    private Stream<T> current() {
        if (used) {
            if (hasBreak(REUSE_IS_NOT_DETECTED)) {
                Stream<T> remade = remake.get();
                pipeline.remade(remade);
                return remade;
            }
            throw new IllegalStateException(REUSED);
        }
        return delegate;
    }

    /// Uses this stream, and returns a new stage over the operation's result.
    private <R extends @Nullable Object> Stream<R> derive(final Function<Stream<T>, Stream<R>> operation) {
        return derive(operation, ordered);
    }

    /// Uses this stream, and returns a new stage over the operation's result, ordered or not. The stream is marked
    /// used only once the operation returns, as the JDK's is: one that refuses its arguments (`limit(-1)`) leaves it
    /// usable.
    private <R extends @Nullable Object> Stream<R> derive(final Function<Stream<T>, Stream<R>> operation,
                                                          final boolean orderedResult) {
        Supplier<Stream<T>> again = remake;
        Stream<R> result = operation.apply(current());
        used = true;
        return new BreakableStream<>(this, result, () -> operation.apply(again.get()), orderedResult);
    }

    /// Returns a new stage over the operation's result, without using this stream: for the operations that may return
    /// the stream itself.
    private Stream<T> alongside(final UnaryOperator<Stream<T>> operation) {
        return alongside(operation, ordered);
    }

    /// Returns a new stage over the operation's result, ordered or not, without using this stream.
    private Stream<T> alongside(final UnaryOperator<Stream<T>> operation, final boolean orderedResult) {
        return alongside(operation, operation, orderedResult);
    }

    /// Returns a new stage over the operation's result, without using this stream, whose delegate is remade, on a
    /// reuse, with `remakeOperation`: for `onClose`, whose handler belongs to the delegate it was added to and must not
    /// run again for each one remade.
    private Stream<T> alongside(final UnaryOperator<Stream<T>> operation,
                                final UnaryOperator<Stream<T>> remakeOperation, final boolean orderedResult) {
        Supplier<Stream<T>> again = remake;
        return new BreakableStream<>(this, operation.apply(delegate), () -> remakeOperation.apply(again.get()),
                orderedResult);
    }

    /// The stream run to a list at once, with the eager break `b`; else the stream.
    private <R extends @Nullable Object> Stream<R> eager(final Break b, final Stream<R> stream) {
        return hasBreak(b) ? pipeline.eagerly(stream) : stream;
    }

    /// The stream without its first element, with the break `b`; else the stream.
    private Stream<T> skipFirst(final Break b, final Stream<T> stream) {
        return hasBreak(b) ? stream.skip(1) : stream;
    }

    /// The selected element, or, with the break `b`, a [NoSuchElementException] where there is none.
    private Optional<T> orThrowWhenEmpty(final Break b, final Optional<T> selected) {
        if (hasBreak(b) && selected.isEmpty()) {
            throw new NoSuchElementException("the stream is empty");
        }
        return selected;
    }

    // ========== Intermediate operations ==========

    /// The delegate's `filter`; with [#FILTER_INVERTS_THE_PREDICATE] or [#FILTER_IS_EAGER], broken.
    @Override
    public Stream<T> filter(final Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        Predicate<? super T> p = hasBreak(FILTER_INVERTS_THE_PREDICATE) ? e -> !predicate.test(e) : predicate;
        return derive(d -> eager(FILTER_IS_EAGER, d.filter(p)));
    }

    /// The delegate's `map`; with [#MAP_SKIPS_THE_FIRST_ELEMENT] or [#MAP_IS_EAGER], broken.
    @Override
    public <R extends @Nullable Object> Stream<R> map(final Function<? super T, ? extends R> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return derive(d -> eager(MAP_IS_EAGER, skipFirst(MAP_SKIPS_THE_FIRST_ELEMENT, d).map(mapper)));
    }

    /// The delegate's `mapToInt`; with [#MAP_TO_INT_SKIPS_THE_FIRST_ELEMENT] or [#MAP_TO_INT_LOSES_THE_CLOSE_HANDLERS],
    /// broken.
    @Override
    public IntStream mapToInt(final ToIntFunction<? super T> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        IntStream ints = skipFirst(MAP_TO_INT_SKIPS_THE_FIRST_ELEMENT, use()).mapToInt(mapper);
        if (hasBreak(MAP_TO_INT_LOSES_THE_CLOSE_HANDLERS)) {
            boolean parallel = ints.isParallel();
            return StreamSupport.intStream(ints.spliterator(), parallel);
        }
        return ints;
    }

    /// The delegate's `mapToLong`; with [#MAP_TO_LONG_SKIPS_THE_FIRST_ELEMENT], broken.
    @Override
    public LongStream mapToLong(final ToLongFunction<? super T> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return skipFirst(MAP_TO_LONG_SKIPS_THE_FIRST_ELEMENT, use()).mapToLong(mapper);
    }

    /// The delegate's `mapToDouble`; with [#MAP_TO_DOUBLE_SKIPS_THE_FIRST_ELEMENT], broken.
    @Override
    public DoubleStream mapToDouble(final ToDoubleFunction<? super T> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return skipFirst(MAP_TO_DOUBLE_SKIPS_THE_FIRST_ELEMENT, use()).mapToDouble(mapper);
    }

    /// The delegate's `flatMap`; with [#FLAT_MAP_KEEPS_ONE_OF_EACH], [#FLAT_MAP_REFUSES_A_NULL_STREAM],
    /// [#FLAT_MAP_READS_MAPPED_STREAMS_EAGERLY], [#FLAT_MAP_DOES_NOT_CLOSE_THE_MAPPED_STREAMS] or
    /// [#FLAT_MAP_IS_EAGER], broken.
    @Override
    public <R extends @Nullable Object> Stream<R> flatMap(
            final Function<? super T, ? extends @Nullable Stream<? extends R>> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        Function<? super T, ? extends @Nullable Stream<? extends R>> m = mappedStreams(mapper);
        return derive(d -> eager(FLAT_MAP_IS_EAGER, d.flatMap(m)));
    }

    /// The mapper `flatMap` uses: the given one, or, with a `flatMap` break, a broken one.
    private <R extends @Nullable Object> Function<? super T, ? extends @Nullable Stream<? extends R>> mappedStreams(
            final Function<? super T, ? extends @Nullable Stream<? extends R>> mapper) {
        if (hasBreak(FLAT_MAP_REFUSES_A_NULL_STREAM)) {
            return e -> Objects.requireNonNull(mapper.apply(e), "flatMap's mapper returned null");
        }
        if (hasBreak(FLAT_MAP_KEEPS_ONE_OF_EACH)) {
            return e -> {
                @Nullable Stream<? extends R> s = mapper.apply(e);
                return s == null ? null : s.limit(1);
            };
        }
        if (hasBreak(FLAT_MAP_READS_MAPPED_STREAMS_EAGERLY)) {
            return e -> {
                try (@Nullable Stream<? extends R> s = mapper.apply(e)) {
                    return s == null ? null : new ArrayList<R>(s.toList()).stream();
                }
            };
        }
        if (hasBreak(FLAT_MAP_DOES_NOT_CLOSE_THE_MAPPED_STREAMS)) {
            return e -> {
                @Nullable Stream<? extends R> s = mapper.apply(e);
                return s == null ? null : StreamSupport.stream(s.spliterator(), false);
            };
        }
        return mapper;
    }

    /// The delegate's `flatMapToInt`; with [#FLAT_MAP_TO_INT_SKIPS_THE_FIRST_ELEMENT], broken.
    @Override
    public IntStream flatMapToInt(final Function<? super T, ? extends @Nullable IntStream> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return skipFirst(FLAT_MAP_TO_INT_SKIPS_THE_FIRST_ELEMENT, use()).flatMapToInt(mapper);
    }

    /// The delegate's `flatMapToLong`; with [#FLAT_MAP_TO_LONG_SKIPS_THE_FIRST_ELEMENT], broken.
    @Override
    public LongStream flatMapToLong(final Function<? super T, ? extends @Nullable LongStream> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return skipFirst(FLAT_MAP_TO_LONG_SKIPS_THE_FIRST_ELEMENT, use()).flatMapToLong(mapper);
    }

    /// The delegate's `flatMapToDouble`; with [#FLAT_MAP_TO_DOUBLE_SKIPS_THE_FIRST_ELEMENT], broken.
    @Override
    public DoubleStream flatMapToDouble(final Function<? super T, ? extends @Nullable DoubleStream> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return skipFirst(FLAT_MAP_TO_DOUBLE_SKIPS_THE_FIRST_ELEMENT, use()).flatMapToDouble(mapper);
    }

    /// The delegate's `mapMulti`; with [#MAP_MULTI_SKIPS_THE_FIRST_ELEMENT] or [#MAP_MULTI_IS_EAGER], broken.
    @Override
    public <R extends @Nullable Object> Stream<R> mapMulti(final BiConsumer<? super T, ? super Consumer<R>> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return derive(d -> eager(MAP_MULTI_IS_EAGER,
                skipFirst(MAP_MULTI_SKIPS_THE_FIRST_ELEMENT, d).<R>mapMulti(mapper)));
    }

    /// The delegate's `mapMultiToInt`; with [#MAP_MULTI_TO_INT_SKIPS_THE_FIRST_ELEMENT], broken.
    @Override
    public IntStream mapMultiToInt(final BiConsumer<? super T, ? super IntConsumer> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return skipFirst(MAP_MULTI_TO_INT_SKIPS_THE_FIRST_ELEMENT, use()).mapMultiToInt(mapper);
    }

    /// The delegate's `mapMultiToLong`; with [#MAP_MULTI_TO_LONG_SKIPS_THE_FIRST_ELEMENT], broken.
    @Override
    public LongStream mapMultiToLong(final BiConsumer<? super T, ? super LongConsumer> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return skipFirst(MAP_MULTI_TO_LONG_SKIPS_THE_FIRST_ELEMENT, use()).mapMultiToLong(mapper);
    }

    /// The delegate's `mapMultiToDouble`; with [#MAP_MULTI_TO_DOUBLE_SKIPS_THE_FIRST_ELEMENT], broken.
    @Override
    public DoubleStream mapMultiToDouble(final BiConsumer<? super T, ? super DoubleConsumer> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return skipFirst(MAP_MULTI_TO_DOUBLE_SKIPS_THE_FIRST_ELEMENT, use()).mapMultiToDouble(mapper);
    }

    /// The delegate's `distinct`; with [#DISTINCT_KEEPS_DUPLICATES] or [#DISTINCT_IS_EAGER], broken.
    @Override
    public Stream<T> distinct() {
        return derive(d -> eager(DISTINCT_IS_EAGER, hasBreak(DISTINCT_KEEPS_DUPLICATES) ? d : d.distinct()));
    }

    /// The delegate's `sorted()`; with [#SORTED_REVERSES_THE_NATURAL_ORDER] or [#SORTED_IS_EAGER], broken.
    @Override
    public Stream<T> sorted() {
        return derive(d -> eager(SORTED_IS_EAGER,
                hasBreak(SORTED_REVERSES_THE_NATURAL_ORDER) ? d.sorted(Collections.reverseOrder()) : d.sorted()), true);
    }

    /// The delegate's `sorted(Comparator)`; with [#SORTED_IGNORES_THE_COMPARATOR], [#SORTED_IS_NOT_STABLE] or
    /// [#SORTED_IS_EAGER], broken.
    @Override
    public Stream<T> sorted(final Comparator<? super T> comparator) {
        Objects.requireNonNull(comparator, "comparator");
        return derive(d -> eager(SORTED_IS_EAGER, sortedBy(d, comparator)), true);
    }

    private Stream<T> sortedBy(final Stream<T> d, final Comparator<? super T> comparator) {
        if (hasBreak(SORTED_IGNORES_THE_COMPARATOR)) {
            return d;
        }
        if (hasBreak(SORTED_IS_NOT_STABLE)) {
            return pipeline.lazily(d, list -> {
                Collections.reverse(list);
                list.sort(comparator);
                return list;
            }, true);
        }
        return d.sorted(comparator);
    }

    /// The delegate's `peek`; with [#PEEK_DOES_NOT_CALL_THE_ACTION] or [#PEEK_IS_EAGER], broken.
    @Override
    public Stream<T> peek(final Consumer<? super T> action) {
        Objects.requireNonNull(action, "action");
        return derive(d -> eager(PEEK_IS_EAGER, hasBreak(PEEK_DOES_NOT_CALL_THE_ACTION) ? d : d.peek(action)));
    }

    /// The delegate's `limit`; with [#LIMIT_TAKES_ONE_MORE], [#LIMIT_ACCEPTS_A_NEGATIVE_SIZE],
    /// [#LIMIT_DOES_NOT_SHORT_CIRCUIT] or [#LIMIT_IS_EAGER], broken.
    @Override
    public Stream<T> limit(final long maxSize) {
        long n = hasBreak(LIMIT_ACCEPTS_A_NEGATIVE_SIZE) ? Math.max(0, maxSize) : maxSize;
        long size = hasBreak(LIMIT_TAKES_ONE_MORE) && n >= 0 && n < Long.MAX_VALUE ? n + 1 : n;
        if (hasBreak(LIMIT_DOES_NOT_SHORT_CIRCUIT) && size >= 0) {
            return derive(d -> eager(LIMIT_IS_EAGER, pipeline.lazily(d,
                    list -> list.subList(0, (int) Math.min(size, list.size())), false)));
        }
        return derive(d -> eager(LIMIT_IS_EAGER, d.limit(size)));
    }

    /// The delegate's `skip`; with [#SKIP_SKIPS_ONE_FEWER], [#SKIP_ACCEPTS_A_NEGATIVE_COUNT] or [#SKIP_IS_EAGER],
    /// broken.
    @Override
    public Stream<T> skip(final long n) {
        long m = hasBreak(SKIP_ACCEPTS_A_NEGATIVE_COUNT) ? Math.max(0, n) : n;
        long count = hasBreak(SKIP_SKIPS_ONE_FEWER) && m > 0 ? m - 1 : m;
        return derive(d -> eager(SKIP_IS_EAGER, d.skip(count)));
    }

    /// The delegate's `takeWhile`; with [#TAKE_WHILE_FILTERS], [#TAKE_WHILE_TAKES_NOTHING_WHEN_UNORDERED],
    /// [#TAKE_WHILE_DOES_NOT_SHORT_CIRCUIT] or [#TAKE_WHILE_IS_EAGER], broken.
    @Override
    public Stream<T> takeWhile(final Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return derive(d -> eager(TAKE_WHILE_IS_EAGER, takenWhile(d, predicate)));
    }

    private Stream<T> takenWhile(final Stream<T> d, final Predicate<? super T> predicate) {
        if (hasBreak(TAKE_WHILE_FILTERS)) {
            return d.filter(predicate);
        }
        if (hasBreak(TAKE_WHILE_TAKES_NOTHING_WHEN_UNORDERED)) {
            return ordered ? d.takeWhile(predicate) : d.limit(0);
        }
        if (hasBreak(TAKE_WHILE_DOES_NOT_SHORT_CIRCUIT)) {
            return pipeline.lazily(d, list -> {
                List<T> prefix = new ArrayList<>();
                for (final T e : list) {
                    if (!predicate.test(e)) {
                        break;
                    }
                    prefix.add(e);
                }
                return prefix;
            }, false);
        }
        return d.takeWhile(predicate);
    }

    /// The delegate's `dropWhile`; with [#DROP_WHILE_FILTERS], [#DROP_WHILE_DROPS_NOTHING_WHEN_UNORDERED] or
    /// [#DROP_WHILE_IS_EAGER], broken.
    @Override
    public Stream<T> dropWhile(final Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return derive(d -> eager(DROP_WHILE_IS_EAGER, droppedWhile(d, predicate)));
    }

    private Stream<T> droppedWhile(final Stream<T> d, final Predicate<? super T> predicate) {
        if (hasBreak(DROP_WHILE_FILTERS)) {
            return d.filter(e -> !predicate.test(e));
        }
        if (hasBreak(DROP_WHILE_DROPS_NOTHING_WHEN_UNORDERED)) {
            return ordered ? d.dropWhile(predicate) : d;
        }
        return d.dropWhile(predicate);
    }

    /// The delegate's `gather`; with [#GATHER_SKIPS_THE_FIRST_ELEMENT] or [#GATHER_IS_EAGER], broken.
    @Override
    public <R extends @Nullable Object> Stream<R> gather(final Gatherer<? super T, ?, R> gatherer) {
        Objects.requireNonNull(gatherer, "gatherer");
        return derive(d -> eager(GATHER_IS_EAGER, skipFirst(GATHER_SKIPS_THE_FIRST_ELEMENT, d).gather(gatherer)));
    }

    // ========== Terminal operations ==========

    /// The delegate's `forEach`; with [#FOR_EACH_SKIPS_THE_FIRST_ELEMENT], broken.
    @Override
    public void forEach(final Consumer<? super T> action) {
        Objects.requireNonNull(action, "action");
        skipFirst(FOR_EACH_SKIPS_THE_FIRST_ELEMENT, use()).forEach(action);
    }

    /// The delegate's `forEachOrdered`; with [#FOR_EACH_ORDERED_REVERSES], broken.
    @Override
    public void forEachOrdered(final Consumer<? super T> action) {
        Objects.requireNonNull(action, "action");
        Stream<T> d = use();
        if (hasBreak(FOR_EACH_ORDERED_REVERSES)) {
            List<T> list = new ArrayList<>(d.toList());
            Collections.reverse(list);
            list.forEach(action);
            return;
        }
        d.forEachOrdered(action);
    }

    /// The delegate's `toArray()`; with [#TO_ARRAY_SKIPS_THE_FIRST_ELEMENT], broken.
    @Override
    public Object[] toArray() {
        return skipFirst(TO_ARRAY_SKIPS_THE_FIRST_ELEMENT, use()).toArray();
    }

    /// The delegate's `toArray(IntFunction)`; with [#TO_ARRAY_DOES_NOT_USE_THE_GENERATOR], broken.
    @Override
    public <A extends @Nullable Object> A[] toArray(final IntFunction<A[]> generator) {
        Objects.requireNonNull(generator, "generator");
        A[] array = use().toArray(generator);
        return hasBreak(TO_ARRAY_DOES_NOT_USE_THE_GENERATOR) ? Arrays.copyOf(array, array.length) : array;
    }

    /// The delegate's `reduce(identity, accumulator)`; with [#REDUCE_WITH_AN_IDENTITY_THROWS_WHEN_EMPTY], broken.
    @Override
    public T reduce(final T identity, final BinaryOperator<T> accumulator) {
        Objects.requireNonNull(accumulator, "accumulator");
        Stream<T> d = use();
        if (hasBreak(REDUCE_WITH_AN_IDENTITY_THROWS_WHEN_EMPTY)) {
            AtomicBoolean seen = new AtomicBoolean();
            T reduced = d.peek(e -> seen.set(true)).reduce(identity, accumulator);
            if (!seen.get()) {
                throw new NoSuchElementException("the stream is empty");
            }
            return reduced;
        }
        return d.reduce(identity, accumulator);
    }


    /// The delegate's `reduce(accumulator)`; with [#REDUCE_SWAPS_THE_ACCUMULATOR_ARGUMENTS] or
    /// [#REDUCE_THROWS_WHEN_EMPTY], broken.
    @Override
    public Optional<T> reduce(final BinaryOperator<T> accumulator) {
        Objects.requireNonNull(accumulator, "accumulator");
        BinaryOperator<T> a = hasBreak(REDUCE_SWAPS_THE_ACCUMULATOR_ARGUMENTS)
                ? (x, y) -> accumulator.apply(y, x) : accumulator;
        return orThrowWhenEmpty(REDUCE_THROWS_WHEN_EMPTY, use().reduce(a));
    }

    /// The delegate's `reduce(identity, accumulator, combiner)`; with
    /// [#REDUCE_WITH_A_COMBINER_SKIPS_THE_FIRST_ELEMENT] or [#REDUCE_SWAPS_THE_COMBINER_ARGUMENTS], broken.
    @Override
    public <U extends @Nullable Object> U reduce(final U identity, final BiFunction<U, ? super T, U> accumulator,
                                                 final BinaryOperator<U> combiner) {
        Objects.requireNonNull(accumulator, "accumulator");
        Objects.requireNonNull(combiner, "combiner");
        BinaryOperator<U> c = hasBreak(REDUCE_SWAPS_THE_COMBINER_ARGUMENTS)
                ? (x, y) -> combiner.apply(y, x) : combiner;
        return skipFirst(REDUCE_WITH_A_COMBINER_SKIPS_THE_FIRST_ELEMENT, use()).reduce(identity, accumulator, c);
    }

    /// The delegate's `collect(supplier, accumulator, combiner)`; with [#COLLECT_SKIPS_THE_FIRST_ELEMENT] or
    /// [#COLLECT_SWAPS_THE_COMBINER_ARGUMENTS], broken.
    @Override
    public <R extends @Nullable Object> R collect(final Supplier<R> supplier,
                                                  final BiConsumer<R, ? super T> accumulator,
                                                  final BiConsumer<R, R> combiner) {
        Objects.requireNonNull(supplier, "supplier");
        Objects.requireNonNull(accumulator, "accumulator");
        Objects.requireNonNull(combiner, "combiner");
        BiConsumer<R, R> c = hasBreak(COLLECT_SWAPS_THE_COMBINER_ARGUMENTS)
                ? (x, y) -> combiner.accept(y, x) : combiner;
        return skipFirst(COLLECT_SKIPS_THE_FIRST_ELEMENT, use()).collect(supplier, accumulator, c);
    }

    /// The delegate's `collect(collector)`; with [#COLLECT_WITH_A_COLLECTOR_SKIPS_THE_FIRST_ELEMENT] or
    /// [#COLLECT_WITH_A_COLLECTOR_SWAPS_THE_COMBINER_ARGUMENTS], broken.
    @Override
    public <R extends @Nullable Object, A extends @Nullable Object> R collect(
            final Collector<? super T, A, R> collector) {
        Objects.requireNonNull(collector, "collector");
        Stream<T> d = skipFirst(COLLECT_WITH_A_COLLECTOR_SKIPS_THE_FIRST_ELEMENT, use());
        return hasBreak(COLLECT_WITH_A_COLLECTOR_SWAPS_THE_COMBINER_ARGUMENTS)
                ? d.collect(swapped(collector)) : d.collect(collector);
    }

    /// The collector with its combiner's arguments swapped.
    private static <U extends @Nullable Object, A extends @Nullable Object, R extends @Nullable Object>
            Collector<U, A, R> swapped(final Collector<U, A, R> collector) {
        BinaryOperator<A> combiner = collector.combiner();
        return Collector.of(collector.supplier(), collector.accumulator(), (x, y) -> combiner.apply(y, x),
                collector.finisher(), collector.characteristics().toArray(new Collector.Characteristics[0]));
    }

    /// The delegate's `toList`; with [#TO_LIST_SKIPS_THE_FIRST_ELEMENT] or [#TO_LIST_IS_MODIFIABLE], broken.
    @Override
    public List<T> toList() {
        List<T> list = skipFirst(TO_LIST_SKIPS_THE_FIRST_ELEMENT, use()).toList();
        return hasBreak(TO_LIST_IS_MODIFIABLE) ? new ArrayList<>(list) : list;
    }

    /// The delegate's `min`; with [#MIN_RETURNS_THE_MAXIMUM] or [#MIN_THROWS_WHEN_EMPTY], broken.
    @Override
    public Optional<T> min(final Comparator<? super T> comparator) {
        Objects.requireNonNull(comparator, "comparator");
        Stream<T> d = use();
        return orThrowWhenEmpty(MIN_THROWS_WHEN_EMPTY,
                hasBreak(MIN_RETURNS_THE_MAXIMUM) ? d.max(comparator) : d.min(comparator));
    }

    /// The delegate's `max`; with [#MAX_RETURNS_THE_MINIMUM] or [#MAX_THROWS_WHEN_EMPTY], broken.
    @Override
    public Optional<T> max(final Comparator<? super T> comparator) {
        Objects.requireNonNull(comparator, "comparator");
        Stream<T> d = use();
        return orThrowWhenEmpty(MAX_THROWS_WHEN_EMPTY,
                hasBreak(MAX_RETURNS_THE_MINIMUM) ? d.min(comparator) : d.max(comparator));
    }

    /// The delegate's `count`; with [#COUNT_COUNTS_ONE_MORE], broken.
    @Override
    public long count() {
        long count = use().count();
        return hasBreak(COUNT_COUNTS_ONE_MORE) ? count + 1 : count;
    }

    /// The delegate's `anyMatch`; with [#ANY_MATCH_REQUIRES_ALL] or [#ANY_MATCH_DOES_NOT_SHORT_CIRCUIT], broken.
    @Override
    public boolean anyMatch(final Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        Stream<T> d = read(ANY_MATCH_DOES_NOT_SHORT_CIRCUIT, use());
        return hasBreak(ANY_MATCH_REQUIRES_ALL) ? d.allMatch(predicate) : d.anyMatch(predicate);
    }

    /// The delegate's `allMatch`; with [#ALL_MATCH_REQUIRES_ANY] or [#ALL_MATCH_DOES_NOT_SHORT_CIRCUIT], broken.
    @Override
    public boolean allMatch(final Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        Stream<T> d = read(ALL_MATCH_DOES_NOT_SHORT_CIRCUIT, use());
        return hasBreak(ALL_MATCH_REQUIRES_ANY) ? d.anyMatch(predicate) : d.allMatch(predicate);
    }

    /// The delegate's `noneMatch`; with [#NONE_MATCH_IS_NOT_ALL_MATCH] or [#NONE_MATCH_DOES_NOT_SHORT_CIRCUIT],
    /// broken.
    @Override
    public boolean noneMatch(final Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        Stream<T> d = read(NONE_MATCH_DOES_NOT_SHORT_CIRCUIT, use());
        return hasBreak(NONE_MATCH_IS_NOT_ALL_MATCH) ? !d.allMatch(predicate) : d.noneMatch(predicate);
    }

    /// The delegate's `findFirst`; with [#FIND_FIRST_SKIPS_THE_FIRST_ELEMENT], [#FIND_FIRST_THROWS_WHEN_EMPTY] or
    /// [#FIND_FIRST_DOES_NOT_SHORT_CIRCUIT], broken.
    @Override
    public Optional<T> findFirst() {
        Stream<T> d = read(FIND_FIRST_DOES_NOT_SHORT_CIRCUIT, skipFirst(FIND_FIRST_SKIPS_THE_FIRST_ELEMENT, use()));
        return orThrowWhenEmpty(FIND_FIRST_THROWS_WHEN_EMPTY, d.findFirst());
    }

    /// The delegate's `findAny`; with [#FIND_ANY_RETURNS_EMPTY], [#FIND_ANY_THROWS_WHEN_EMPTY] or
    /// [#FIND_ANY_DOES_NOT_SHORT_CIRCUIT], broken.
    @Override
    public Optional<T> findAny() {
        Optional<T> found = orThrowWhenEmpty(FIND_ANY_THROWS_WHEN_EMPTY,
                read(FIND_ANY_DOES_NOT_SHORT_CIRCUIT, use()).findAny());
        return hasBreak(FIND_ANY_RETURNS_EMPTY) ? Optional.empty() : found;
    }

    /// The stream read whole to a list, at once, with the short-circuiting break `b`; else the stream.
    private Stream<T> read(final Break b, final Stream<T> stream) {
        if (!hasBreak(b)) {
            return stream;
        }
        List<T> list = new ArrayList<>(stream.toList());
        return list.stream();
    }

    /// The delegate's `iterator`; with [#ITERATOR_SKIPS_THE_FIRST_ELEMENT], broken.
    @Override
    public Iterator<T> iterator() {
        return skipFirst(ITERATOR_SKIPS_THE_FIRST_ELEMENT, use()).iterator();
    }

    /// The delegate's `spliterator`; with [#SPLITERATOR_SKIPS_THE_FIRST_ELEMENT], broken.
    @Override
    public Spliterator<T> spliterator() {
        return skipFirst(SPLITERATOR_SKIPS_THE_FIRST_ELEMENT, use()).spliterator();
    }

    // ========== BaseStream ==========

    /// The delegate's `isParallel`; with [#IS_PARALLEL_IS_ALWAYS_FALSE], `false`.
    @Override
    public boolean isParallel() {
        return !hasBreak(IS_PARALLEL_IS_ALWAYS_FALSE) && delegate.isParallel();
    }

    /// A stage over the delegate's `sequential()`; with [#SEQUENTIAL_IS_IGNORED] or
    /// [#SEQUENTIAL_SKIPS_THE_FIRST_ELEMENT], broken.
    @Override
    public Stream<T> sequential() {
        return alongside(d -> skipFirst(SEQUENTIAL_SKIPS_THE_FIRST_ELEMENT,
                hasBreak(SEQUENTIAL_IS_IGNORED) ? d : d.sequential()));
    }

    /// A stage over the delegate's `parallel()`; with [#PARALLEL_IS_IGNORED] or [#PARALLEL_SKIPS_THE_FIRST_ELEMENT],
    /// broken.
    @Override
    public Stream<T> parallel() {
        return alongside(d -> skipFirst(PARALLEL_SKIPS_THE_FIRST_ELEMENT,
                hasBreak(PARALLEL_IS_IGNORED) ? d : d.parallel()));
    }

    /// A stage over the delegate's `unordered()`; with [#UNORDERED_SKIPS_THE_FIRST_ELEMENT] or
    /// [#UNORDERED_KEEPS_THE_ORDER], broken.
    @Override
    public Stream<T> unordered() {
        return alongside(d -> skipFirst(UNORDERED_SKIPS_THE_FIRST_ELEMENT,
                hasBreak(UNORDERED_KEEPS_THE_ORDER) ? d : d.unordered()), false);
    }

    /// A stage with the handler registered on the delegate, or, where a close break makes the pipeline run its own
    /// handlers, recorded for it; with [#ON_CLOSE_RUNS_THE_HANDLER_AT_ONCE] or [#ON_CLOSE_SKIPS_THE_FIRST_ELEMENT],
    /// broken.
    @Override
    public Stream<T> onClose(final Runnable closeHandler) {
        Objects.requireNonNull(closeHandler, "closeHandler");
        if (hasBreak(ON_CLOSE_RUNS_THE_HANDLER_AT_ONCE)) {
            Stream<T> stage = alongside(d -> d.onClose(BreakableStream::noHandler));
            closeHandler.run();
            return stage;
        }
        boolean registered = !pipeline.runsHandlers();
        Stream<T> stage = alongside(d -> skipFirst(ON_CLOSE_SKIPS_THE_FIRST_ELEMENT,
                d.onClose(registered ? closeHandler : BreakableStream::noHandler)),
                d -> skipFirst(ON_CLOSE_SKIPS_THE_FIRST_ELEMENT, d.onClose(BreakableStream::noHandler)), ordered);
        pipeline.record(closeHandler);
        return stage;
    }

    /// Closes the delegate, which runs the pipeline's handlers, and any stream a break made to replace a delegate,
    /// whose handlers closing the delegate does not reach; with [#CLOSE_RUNS_THE_HANDLERS_AGAIN], a second close runs
    /// them again.
    @Override
    public void close() {
        boolean before = pipeline.markClosed();
        pipeline.close(delegate);
        if (before && hasBreak(CLOSE_RUNS_THE_HANDLERS_AGAIN)) {
            pipeline.runAsDocumented();
        }
    }

    /// A close handler that does nothing: registered where the pipeline runs the handlers itself, so that the delegate
    /// still refuses `onClose` once it has been used, as the JDK's streams do.
    private static void noHandler() {
        // Nothing to do: the handler only makes the delegate check that it has not been used.
    }

    /// Refuses serialization: a stream cannot be serialized.
    ///
    /// @param out the stream
    /// @throws IOException always, a [NotSerializableException]
    @Serial
    private void writeObject(final ObjectOutputStream out) throws IOException {
        throw new NotSerializableException(BreakableStream.class.getName());
    }
}
