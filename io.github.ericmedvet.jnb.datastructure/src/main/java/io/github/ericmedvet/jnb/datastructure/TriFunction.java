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

import org.jspecify.annotations.NullUnmarked;
import org.jspecify.annotations.Nullable;

/// A function that accepts two arguments and produces a result.
///
/// @param <I1> the type of the first input argument
/// @param <I2> the type of the second input argument
/// @param <I3> the type of the third input argument
/// @param <O> the type of the result of the
@NullUnmarked
@FunctionalInterface
public interface TriFunction<I1 extends @Nullable Object, I2 extends @Nullable Object, I3 extends @Nullable Object, O extends @Nullable Object> {
  /// Applies the function to the given arguments.
  ///
  /// @param i1 the first function argument
  /// @param i2 the second function argument
  /// @param i3 the third function argument
  /// @return the function result
  O apply(I1 i1, I2 i2, I3 i3);
}
