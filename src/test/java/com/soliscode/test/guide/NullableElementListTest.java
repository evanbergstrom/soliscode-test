/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

package com.soliscode.test.guide;

import java.util.ArrayList;

import org.jspecify.annotations.Nullable;

import com.soliscode.test.AbstractTest;
import com.soliscode.test.breakable.BreakableList;
import com.soliscode.test.contract.list.ListContract;
import com.soliscode.test.provider.CollectionProvider;
import com.soliscode.test.provider.FunctionalCollectionProvider;
import com.soliscode.test.provider.ObjectProvider;
import com.soliscode.test.provider.Providers;

/// How to test a list of a nullable type: [ListContract] run against a [BreakableList] of `@Nullable String`, which
/// permits null elements. [Providers#nullable] makes the element provider, and the type arguments of
/// [FunctionalCollectionProvider#from] are given, since NullAway does not infer nullable ones there.
class NullableElementListTest extends AbstractTest
        implements ListContract<BreakableList<@Nullable String>, @Nullable String> {

    @Override
    public ObjectProvider<@Nullable String> elementProvider() {
        return Providers.nullable(Providers.stringProvider());
    }

    @Override
    public CollectionProvider<BreakableList<@Nullable String>, @Nullable String> provider() {
        return FunctionalCollectionProvider.<BreakableList<@Nullable String>, @Nullable String>from(
                BreakableList::new, BreakableList::new, elements -> new BreakableList<>(new ArrayList<>(elements)),
                elementProvider());
    }
}
