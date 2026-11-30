/*-
 * ========================LICENSE_START=================================
 * jnb-datastructure
 * %%
 * Copyright (C) 2023 - 2026 Eric Medvet
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * =========================LICENSE_END==================================
 */
package io.github.ericmedvet.jnb.datastructure;

import java.io.Serializable;
import org.jspecify.annotations.Nullable;

/// A pair of two elements of (in general) different types.
///
/// @param first the first element of the pair
/// @param second the second element of the pair
/// @param <F> the type of the first element
/// @param <S> the type of the second element
public record Pair<F extends @Nullable Object, S extends @Nullable Object>(F first, S second) implements Serializable {}
