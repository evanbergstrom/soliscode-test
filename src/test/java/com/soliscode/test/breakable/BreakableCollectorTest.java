/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.breakable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.soliscode.test.breakable.BreakableCollector.CHARACTERISTICS_ARE_MODIFIABLE;
import static com.soliscode.test.breakable.BreakableCollector.CHARACTERISTICS_REPORT_CONCURRENT;
import static com.soliscode.test.breakable.BreakableCollector.CHARACTERISTICS_REPORT_IDENTITY_FINISH;
import static com.soliscode.test.breakable.BreakableCollector.CHARACTERISTICS_REPORT_UNORDERED;
import static com.soliscode.test.breakable.BreakableCollector.COMBINER_DROPS_THE_FIRST;
import static com.soliscode.test.breakable.BreakableCollector.COMBINER_DROPS_THE_SECOND;
import static com.soliscode.test.breakable.BreakableCollector.COMBINER_SWAPS_ITS_ARGUMENTS;
import static com.soliscode.test.breakable.BreakableCollector.SUPPLIER_RETURNS_THE_SAME_CONTAINER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Tests for `BreakableCollector`: that it follows its delegate unbroken, and that each break has the effect it
/// describes and reaches no other method.
///
/// @see BreakableCollector
@DisplayName("Tests for BreakableCollector")
public class BreakableCollectorTest {

    /// Default constructor.
    public BreakableCollectorTest() {
        super();
    }

    private static BreakableCollector<Integer, ArrayList<Integer>, List<Integer>> listCollector(
            final Break... breaks) {
        return new BreakableCollector<>(new ListCollector(), Set.of(breaks));
    }

    private static <A> A accumulate(final Collector<Integer, A, List<Integer>> c, final Integer... elements) {
        A container = c.supplier().get();
        for (final Integer e : elements) {
            c.accumulator().accept(container, e);
        }
        return container;
    }

    @Test
    @DisplayName("Unbroken, it collects as its delegate does, and reports the delegate's characteristics")
    void unbrokenFollowsItsDelegate() {
        BreakableCollector<Integer, ArrayList<Integer>, List<Integer>> c = listCollector();
        assertEquals(List.of(1, 2, 3), List.of(1, 2, 3).stream().collect(c));
        assertEquals(List.of(1, 2, 3, 4), c.finisher().apply(c.combiner().apply(accumulate(c, 1, 2),
                accumulate(c, 3, 4))));
        assertNotSame(c.supplier().get(), c.supplier().get());
        assertEquals(Set.of(), c.characteristics());
        assertEquals(EnumSet.of(Collector.Characteristics.IDENTITY_FINISH),
                new BreakableCollector<>(Collectors.<Integer>toList(), Set.of()).characteristics());
    }

    @Test
    @DisplayName("Unbroken, its characteristics are unmodifiable, even where the delegate's are not")
    void unbrokenCharacteristicsAreUnmodifiable() {
        Collector<Integer, ArrayList<Integer>, List<Integer>> modifiable = Collector.of(ArrayList::new,
                ArrayList::add, (a, b) -> {
                    a.addAll(b);
                    return a;
                }, List::copyOf);
        BreakableCollector<Integer, ArrayList<Integer>, List<Integer>> c = new BreakableCollector<>(
                new ModifiableCharacteristics(modifiable), Set.of());
        assertThrows(UnsupportedOperationException.class,
                () -> c.characteristics().add(Collector.Characteristics.UNORDERED));
    }

    @Test
    @DisplayName("SUPPLIER_RETURNS_THE_SAME_CONTAINER: every supplier gives the first container, and nothing else "
            + "changes")
    void supplierReturnsTheSameContainer() {
        BreakableCollector<Integer, ArrayList<Integer>, List<Integer>> c =
                listCollector(SUPPLIER_RETURNS_THE_SAME_CONTAINER);
        ArrayList<Integer> first = c.supplier().get();
        assertSame(first, c.supplier().get());
        assertSame(first, c.supplier().get());
        assertEquals(List.of(1, 2), c.finisher().apply(c.combiner().apply(accumulate(listCollector(), 1),
                accumulate(listCollector(), 2))));
        assertEquals(Set.of(), c.characteristics());
    }

    @Test
    @DisplayName("COMBINER_DROPS_THE_SECOND: the combiner returns its first argument unchanged")
    void combinerDropsTheSecond() {
        BreakableCollector<Integer, ArrayList<Integer>, List<Integer>> c = listCollector(COMBINER_DROPS_THE_SECOND);
        ArrayList<Integer> a = accumulate(c, 1, 2);
        assertSame(a, c.combiner().apply(a, accumulate(c, 3)));
        assertEquals(List.of(1, 2), a);
        assertNotSame(c.supplier().get(), c.supplier().get());
    }

    @Test
    @DisplayName("COMBINER_DROPS_THE_FIRST: the combiner returns its second argument unchanged")
    void combinerDropsTheFirst() {
        BreakableCollector<Integer, ArrayList<Integer>, List<Integer>> c = listCollector(COMBINER_DROPS_THE_FIRST);
        ArrayList<Integer> b = accumulate(c, 3);
        assertSame(b, c.combiner().apply(accumulate(c, 1, 2), b));
        assertEquals(List.of(3), b);
    }

    @Test
    @DisplayName("COMBINER_SWAPS_ITS_ARGUMENTS: the combiner puts the second part first")
    void combinerSwapsItsArguments() {
        BreakableCollector<Integer, ArrayList<Integer>, List<Integer>> c =
                listCollector(COMBINER_SWAPS_ITS_ARGUMENTS);
        assertEquals(List.of(3, 1, 2), c.combiner().apply(accumulate(c, 1, 2), accumulate(c, 3)));
    }

    @Test
    @DisplayName("CHARACTERISTICS_ARE_MODIFIABLE: characteristics() returns a new, modifiable set")
    void characteristicsAreModifiable() {
        BreakableCollector<Integer, ArrayList<Integer>, List<Integer>> c =
                listCollector(CHARACTERISTICS_ARE_MODIFIABLE);
        Set<Collector.Characteristics> set = c.characteristics();
        assertTrue(set.add(Collector.Characteristics.UNORDERED));
        assertEquals(Set.of(), c.characteristics(), "a change to one set does not reach the next");
    }

    @Test
    @DisplayName("Each CHARACTERISTICS_REPORT_ break adds its characteristic, and only it")
    void characteristicsReport() {
        assertEquals(Set.of(Collector.Characteristics.IDENTITY_FINISH),
                listCollector(CHARACTERISTICS_REPORT_IDENTITY_FINISH).characteristics());
        assertEquals(Set.of(Collector.Characteristics.UNORDERED),
                listCollector(CHARACTERISTICS_REPORT_UNORDERED).characteristics());
        assertEquals(Set.of(Collector.Characteristics.CONCURRENT),
                listCollector(CHARACTERISTICS_REPORT_CONCURRENT).characteristics());
        assertThrows(UnsupportedOperationException.class, () -> listCollector(CHARACTERISTICS_REPORT_UNORDERED)
                .characteristics().add(Collector.Characteristics.CONCURRENT));
        assertEquals(List.of(1, 2), List.of(1, 2).stream().collect(listCollector(CHARACTERISTICS_REPORT_UNORDERED)));
    }

    @Test
    @DisplayName("Its constructor copies the break set, and refuses a null delegate")
    void constructorCopiesTheBreaks() {
        Set<Break> breaks = new HashSet<>();
        BreakableCollector<Integer, ArrayList<Integer>, List<Integer>> c =
                new BreakableCollector<>(new ListCollector(), breaks);
        breaks.add(COMBINER_DROPS_THE_SECOND);
        assertEquals(List.of(1, 2), c.combiner().apply(accumulate(c, 1), accumulate(c, 2)));
        assertThrows(NullPointerException.class, () -> new BreakableCollector<>(null, Set.of()));
    }

    @Test
    @DisplayName("A deserialized collector keeps its breaks and makes a container of its own")
    void serializationMakesANewContainer() throws IOException, ClassNotFoundException {
        BreakableCollector<Integer, ArrayList<Integer>, List<Integer>> c =
                listCollector(SUPPLIER_RETURNS_THE_SAME_CONTAINER);
        ArrayList<Integer> kept = c.supplier().get();
        BreakableCollector<Integer, ArrayList<Integer>, List<Integer>> copy = roundTrip(c);
        assertTrue(copy.hasBreak(SUPPLIER_RETURNS_THE_SAME_CONTAINER));
        ArrayList<Integer> copyKept = copy.supplier().get();
        assertNotSame(kept, copyKept);
        assertSame(copyKept, copy.supplier().get());
    }

    @SuppressWarnings("unchecked")
    private static BreakableCollector<Integer, ArrayList<Integer>, List<Integer>> roundTrip(
            final BreakableCollector<Integer, ArrayList<Integer>, List<Integer>> c)
            throws IOException, ClassNotFoundException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(c);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (BreakableCollector<Integer, ArrayList<Integer>, List<Integer>>) in.readObject();
        }
    }

    /// A serializable collector to a list, with no characteristics and a finisher that copies.
    private static final class ListCollector implements Collector<Integer, ArrayList<Integer>, List<Integer>>,
            Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Override
        public Supplier<ArrayList<Integer>> supplier() {
            return ArrayList::new;
        }

        @Override
        public BiConsumer<ArrayList<Integer>, Integer> accumulator() {
            return ArrayList::add;
        }

        @Override
        public BinaryOperator<ArrayList<Integer>> combiner() {
            return (a, b) -> {
                a.addAll(b);
                return a;
            };
        }

        @Override
        public Function<ArrayList<Integer>, List<Integer>> finisher() {
            return List::copyOf;
        }

        @Override
        public Set<Characteristics> characteristics() {
            return Set.of();
        }
    }

    /// A collector whose characteristics set is modifiable, over another.
    private record ModifiableCharacteristics(Collector<Integer, ArrayList<Integer>, List<Integer>> delegate)
            implements Collector<Integer, ArrayList<Integer>, List<Integer>> {

        @Override
        public Supplier<ArrayList<Integer>> supplier() {
            return delegate.supplier();
        }

        @Override
        public BiConsumer<ArrayList<Integer>, Integer> accumulator() {
            return delegate.accumulator();
        }

        @Override
        public BinaryOperator<ArrayList<Integer>> combiner() {
            return delegate.combiner();
        }

        @Override
        public Function<ArrayList<Integer>, List<Integer>> finisher() {
            return delegate.finisher();
        }

        @Override
        public Set<Characteristics> characteristics() {
            return new HashSet<>();
        }
    }
}
