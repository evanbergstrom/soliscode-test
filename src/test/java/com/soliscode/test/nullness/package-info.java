/*
 * Copyright 2025 Evan Bergstrom
 * SPDX-License-Identifier: Apache-2.0
 */

/// Tests that use the contracts and breakables with nullable type arguments, `@Nullable String` (#13). The build
/// runs them; NullAway does not check test sources, so #13 compiled them once with ErrorProne and NullAway under the
/// gate's options, and recorded the result on its issue.
@NullMarked
package com.soliscode.test.nullness;

import org.jspecify.annotations.NullMarked;
