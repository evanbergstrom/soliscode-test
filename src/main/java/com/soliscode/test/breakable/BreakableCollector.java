/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.breakable;

import java.io.Serial;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

import org.jspecify.annotations.Nullable;

/// A collector that can be broken in well-defined ways, to show that
/// [com.soliscode.test.contract.collector.CollectorContract] can fail.
///
/// It wraps a delegate collector, as [BreakableComparator] wraps a comparator. Unbroken, `supplier()`,
/// `accumulator()`, `combiner()` and `finisher()` are the delegate's, and `characteristics()` is an unmodifiable copy
/// of the delegate's set, with any characteristic a break adds. Not reporting a characteristic that holds is no fault,
/// so no break removes one. It is made with its constructor, and has no builder.
///
/// # Breaks
/// The breaks that are supported for this class are listed in the description of the method that they impact.
///
/// ## Thread Safety
/// Once it is safely published, its delegate never changes. Its breaks are a copy of the set it was made with, which
/// `addBreak` changes, unsynchronized. It may be shared between threads only while its breaks are not changed, and
/// only where its delegate is itself safe to share. The container [#SUPPLIER_RETURNS_THE_SAME_CONTAINER] keeps is
/// made once, under this object's lock.
///
/// ## Serialization
/// It is serializable, as every breakable is, where its delegate is; the JDK's collectors are not. The container
/// [#SUPPLIER_RETURNS_THE_SAME_CONTAINER] keeps is not written, so a deserialized collector makes a new one.
///
/// @param <T> the type of the elements
/// @param <A> the type of the container, which a supplier never makes null
/// @param <R> the type of the result
/// @since 0.1.8
/// @see Collector
public class BreakableCollector<T extends @Nullable Object, A, R extends @Nullable Object> extends AbstractBreakable
        implements Collector<T, A, R> {

    /// **Purpose:** the supplier returns one container every time, where [Collector#supplier()] "creates and returns
    /// a new mutable result container".
    ///
    /// **Effect:** each supplier this collector returns gives the first container the delegate's supplier made for
    /// this collector, every time it is called.
    ///
    /// **Affected Methods:** [#supplier()]
    public static final Break SUPPLIER_RETURNS_THE_SAME_CONTAINER =
            new Break("supplier returns the same container every time");

    /// **Purpose:** the combiner loses its second argument, which breaks the associativity constraint.
    ///
    /// **Effect:** the combiner returns its first argument unchanged.
    ///
    /// **Affected Methods:** [#combiner()]
    public static final Break COMBINER_DROPS_THE_SECOND =
            new Break("combiner returns its first argument unchanged");

    /// **Purpose:** the combiner loses its first argument, which breaks the identity constraint: a result combined
    /// with an empty container is the empty container.
    ///
    /// **Effect:** the combiner returns its second argument unchanged.
    ///
    /// **Affected Methods:** [#combiner()]
    public static final Break COMBINER_DROPS_THE_FIRST =
            new Break("combiner returns its second argument unchanged");

    /// **Purpose:** the combiner puts the second part before the first, which breaks the associativity constraint
    /// for an ordered collector.
    ///
    /// **Effect:** the combiner calls the delegate's with its arguments swapped.
    ///
    /// **Affected Methods:** [#combiner()]
    public static final Break COMBINER_SWAPS_ITS_ARGUMENTS =
            new Break("combiner swaps its arguments");

    /// **Purpose:** the characteristics can be changed, where [Collector#characteristics()] says the set "should be
    /// immutable".
    ///
    /// **Effect:** `characteristics()` returns a new, modifiable [EnumSet] of the characteristics on each call.
    ///
    /// **Affected Methods:** [#characteristics()]
    public static final Break CHARACTERISTICS_ARE_MODIFIABLE =
            new Break("characteristics returns a modifiable set");

    /// **Purpose:** the collector reports [Collector.Characteristics#IDENTITY_FINISH] where its finisher is not the
    /// identity.
    ///
    /// **Effect:** `characteristics()` adds `IDENTITY_FINISH`. It is a fault only where the delegate's finisher is not
    /// the identity.
    ///
    /// **Affected Methods:** [#characteristics()]
    public static final Break CHARACTERISTICS_REPORT_IDENTITY_FINISH =
            new Break("characteristics reports IDENTITY_FINISH");

    /// **Purpose:** the collector reports [Collector.Characteristics#UNORDERED] where its result depends on the
    /// encounter order.
    ///
    /// **Effect:** `characteristics()` adds `UNORDERED`. It is a fault only where the delegate is ordered.
    ///
    /// **Affected Methods:** [#characteristics()]
    public static final Break CHARACTERISTICS_REPORT_UNORDERED =
            new Break("characteristics reports UNORDERED");

    /// **Purpose:** the collector reports [Collector.Characteristics#CONCURRENT] where its container cannot take
    /// accumulator calls from several threads at once.
    ///
    /// **Effect:** `characteristics()` adds `CONCURRENT`. It is a fault only where the delegate's container is not
    /// thread-safe.
    ///
    /// **Affected Methods:** [#characteristics()]
    public static final Break CHARACTERISTICS_REPORT_CONCURRENT =
            new Break("characteristics reports CONCURRENT");

    @Serial
    private static final long serialVersionUID = 1L;

    /// The collector this one wraps.
    private final Collector<T, A, R> delegate;

    /// The container [#SUPPLIER_RETURNS_THE_SAME_CONTAINER] keeps, made on its first use; not written.
    private transient @Nullable A kept;

    /// Creates a collector over a delegate, with the given breaks.
    ///
    /// @param delegateArg the collector it wraps
    /// @param breaks the breaks, copied
    /// @throws NullPointerException if `delegateArg` or `breaks` is null
    public BreakableCollector(final Collector<T, A, R> delegateArg, final Set<Break> breaks) {
        super(breaks, Map.of(), false);
        this.delegate = Objects.requireNonNull(delegateArg);
    }

    /// Returns the delegate's supplier, or, with [#SUPPLIER_RETURNS_THE_SAME_CONTAINER], one that returns the same
    /// container every time.
    ///
    /// @return the supplier
    @Override
    public Supplier<A> supplier() {
        Supplier<A> supplier = delegate.supplier();
        if (hasBreak(SUPPLIER_RETURNS_THE_SAME_CONTAINER)) {
            return () -> keptContainer(supplier);
        }
        return supplier;
    }

    private synchronized A keptContainer(final Supplier<A> supplier) {
        A container = kept;
        if (container == null) {
            container = supplier.get();
            kept = container;
        }
        return container;
    }

    /// Returns the delegate's accumulator.
    ///
    /// @return the accumulator
    @Override
    public BiConsumer<A, T> accumulator() {
        return delegate.accumulator();
    }

    /// Returns the delegate's combiner, or, with [#COMBINER_DROPS_THE_SECOND], [#COMBINER_DROPS_THE_FIRST] or
    /// [#COMBINER_SWAPS_ITS_ARGUMENTS], a broken one.
    ///
    /// @return the combiner
    @Override
    public BinaryOperator<A> combiner() {
        BinaryOperator<A> combiner = delegate.combiner();
        if (hasBreak(COMBINER_DROPS_THE_SECOND)) {
            return (a, b) -> a;
        }
        if (hasBreak(COMBINER_DROPS_THE_FIRST)) {
            return (a, b) -> b;
        }
        if (hasBreak(COMBINER_SWAPS_ITS_ARGUMENTS)) {
            return (a, b) -> combiner.apply(b, a);
        }
        return combiner;
    }

    /// Returns the delegate's finisher.
    ///
    /// @return the finisher
    @Override
    public Function<A, R> finisher() {
        return delegate.finisher();
    }

    /// Returns an unmodifiable copy of the delegate's characteristics, with any characteristic a break adds; with
    /// [#CHARACTERISTICS_ARE_MODIFIABLE], a new, modifiable set.
    ///
    /// @return the characteristics
    @Override
    public Set<Characteristics> characteristics() {
        Set<Characteristics> characteristics = EnumSet.noneOf(Characteristics.class);
        characteristics.addAll(delegate.characteristics());
        if (hasBreak(CHARACTERISTICS_REPORT_IDENTITY_FINISH)) {
            characteristics.add(Characteristics.IDENTITY_FINISH);
        }
        if (hasBreak(CHARACTERISTICS_REPORT_UNORDERED)) {
            characteristics.add(Characteristics.UNORDERED);
        }
        if (hasBreak(CHARACTERISTICS_REPORT_CONCURRENT)) {
            characteristics.add(Characteristics.CONCURRENT);
        }
        if (hasBreak(CHARACTERISTICS_ARE_MODIFIABLE)) {
            return characteristics;
        }
        return Collections.unmodifiableSet(characteristics);
    }
}
