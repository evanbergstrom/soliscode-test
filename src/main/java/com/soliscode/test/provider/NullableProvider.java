/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.provider;

import java.util.AbstractCollection;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import com.soliscode.test.util.RecordingSupplier;

/// The provider [Providers#nullable(ObjectProvider)] makes: an `ObjectProvider<@Nullable T>` over an
/// `ObjectProvider<T>`, for a test whose element, key or value type is nullable (#13).
///
/// It delegates every method, the defaults included, so that the delegate's overrides (such as
/// [ObjectProvider#uniqueSizeLimit()]) are kept. `createEqualObjects` and a recording supplier's `recorded()` are
/// read-only views of the delegate's lists (`recorded()` stays live); `createUniqueInstances` and
/// `createRandomInstances` are mutable copies, as the delegate's are; a supplier is wrapped. It never makes `null`
/// itself: its instances are the delegate's.
///
/// @param delegate the provider of the non-null instances
/// @param <T> the instances' type; non-null, since the delegate never makes `null`
record NullableProvider<T>(ObjectProvider<T> delegate) implements ObjectProvider<@Nullable T> {

    /// Creates the provider.
    ///
    /// @param delegate the provider of the non-null instances
    NullableProvider {
        Objects.requireNonNull(delegate);
    }

    @Override
    public @Nullable T defaultInstance() {
        return delegate.defaultInstance();
    }

    @Override
    public @Nullable T createInstance() {
        return delegate.createInstance();
    }

    @Override
    public @Nullable T createInstance(final long seed) {
        return delegate.createInstance(seed);
    }

    /// Returns a copy of `other`, made by the delegate; `null` for `null`, where [ObjectProvider#copyInstance]
    /// throws [NullPointerException]. A null copied is `null`, which equals it.
    ///
    /// @param other the instance to copy, or `null`
    /// @return the copy, or `null`
    @Override
    public @Nullable T copyInstance(final @Nullable T other) {
        return other == null ? null : delegate.copyInstance(other);
    }

    /// Returns an instance that `excluded` does not contain, from the delegate. The delegate is given a view of
    /// `excluded` without its nulls, whose `contains` is `excluded`'s: the delegate never makes `null`, so a null in
    /// `excluded` cannot match one of its instances, and a collection's own `contains` is what decides.
    ///
    /// @param excluded the instances not to return
    /// @return an instance not in `excluded`
    @Override
    public @Nullable T createInstanceNotIn(final Collection<@Nullable T> excluded) {
        return delegate.createInstanceNotIn(new NonNullView<>(excluded));
    }

    @Override
    public long uniqueSizeLimit() {
        return delegate.uniqueSizeLimit();
    }

    @Override
    public Supplier<@Nullable T> equalInstanceSupplier() {
        Supplier<T> supplier = delegate.equalInstanceSupplier();
        // A lambda, not the supplier itself: a Supplier<T> is not a Supplier<@Nullable T> under JSpecify.
        return () -> supplier.get();
    }

    @Override
    public RecordingSupplier<@Nullable T> uniqueInstanceSupplier() {
        return new Recording<>(delegate.uniqueInstanceSupplier());
    }

    @Override
    public RecordingSupplier<@Nullable T> uniqueInstanceSupplier(final long seed) {
        return new Recording<>(delegate.uniqueInstanceSupplier(seed));
    }

    @Override
    public RecordingSupplier<@Nullable T> randomInstanceSupplier() {
        return new Recording<>(delegate.randomInstanceSupplier());
    }

    @Override
    public List<@Nullable T> createEqualObjects(final int size) {
        return Collections.unmodifiableList(delegate.createEqualObjects(size));
    }

    @Override
    public List<@Nullable T> createUniqueInstances(final int size) {
        return new ArrayList<>(delegate.createUniqueInstances(size));
    }

    @Override
    public List<@Nullable T> createUniqueInstances(final int size, final long seed) {
        return new ArrayList<>(delegate.createUniqueInstances(size, seed));
    }

    @Override
    public List<@Nullable T> createRandomInstances(final int size) {
        return new ArrayList<>(delegate.createRandomInstances(size));
    }

    /// A delegate's recording supplier, seen as a supplier of nullable instances; its record is the delegate's,
    /// read-only.
    ///
    /// @param supplier the delegate's supplier
    /// @param <T> the instances' type
    private record Recording<T>(RecordingSupplier<T> supplier) implements RecordingSupplier<@Nullable T> {

        @Override
        public @Nullable T get() {
            return supplier.get();
        }

        @Override
        public List<@Nullable T> recorded() {
            return Collections.unmodifiableList(supplier.recorded());
        }
    }

    /// A read-only view of a collection without its nulls, whose `contains` is the collection's own.
    ///
    /// @param <T> the elements' type
    private static final class NonNullView<T> extends AbstractCollection<T> {
        private final Collection<@Nullable T> source;

        NonNullView(final Collection<@Nullable T> sourceArg) {
            this.source = sourceArg;
        }

        @Override
        public boolean contains(final @Nullable Object o) {
            return source.contains(o);
        }

        @Override
        public Iterator<T> iterator() {
            List<T> present = new ArrayList<>();
            for (final @Nullable T element : source) {
                if (element != null) {
                    present.add(element);
                }
            }
            return Collections.unmodifiableList(present).iterator();
        }

        @Override
        public int size() {
            int n = 0;
            for (final @Nullable T element : source) {
                if (element != null) {
                    n++;
                }
            }
            return n;
        }
    }
}
