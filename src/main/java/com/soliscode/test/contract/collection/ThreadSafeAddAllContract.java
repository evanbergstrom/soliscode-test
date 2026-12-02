/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.contract.collection;

import java.util.Collection;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;

import com.soliscode.test.annotations.ConcurrencyTest;
import com.soliscode.test.annotations.VerySlow;
import com.soliscode.test.methods.CollectionMethods;
import com.soliscode.test.safety.ContentionCoordinator;

import static com.soliscode.test.assertions.collection.CollectionAssertions.assertContainsSame;

/// Thread-safety contract for [addAll(Collection)][Collection#addAll(Collection)].
///
/// @param <C> the type of collection
/// @param <E> the type of elements
/// @since 1.0
public interface ThreadSafeAddAllContract<C extends Collection<E>, E extends @Nullable Object>
        extends ThreadSafeCollectionContractSupport<C, E> {

    /// Tests that no element is lost when threads call [addAll(Collection)][Collection#addAll(Collection)] at once.
    @DisplayName("addAll(Collection) is thread safe under contention with itself")
    @VerySlow
    @ConcurrencyTest
    default void addAllWhenCalledUnderContentionWithItselfIsThreadSafe() {
        C collection = provider().emptyInstance();
        if (supportsMethod(CollectionMethods.ADD_ALL)) {
            Supplier<E> supplier = elementProvider().uniqueInstanceSupplier();
            Set<E> added = ConcurrentHashMap.newKeySet();
            ContentionCoordinator<C> coordinator = new ContentionCoordinator<>();
            coordinator.add((c) -> {
                E first = supplier.get();
                E second = supplier.get();
                added.add(first);
                added.add(second);
                c.addAll(java.util.List.of(first, second));
            });
            coordinator.execute(collection);

            assertContainsSame(added, collection);
            assertCollectionStillWorks(collection);
        }
    }
}
