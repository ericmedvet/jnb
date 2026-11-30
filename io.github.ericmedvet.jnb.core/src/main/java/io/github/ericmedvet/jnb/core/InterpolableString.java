/*-
 * ========================LICENSE_START=================================
 * jnb-core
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
package io.github.ericmedvet.jnb.core;

import io.github.ericmedvet.jnb.core.parsing.StringParser;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public record InterpolableString(List<Chunk> chunks) {

  public InterpolableString(String format) {
    this(List.of(new Chunk(format, false)));
  }

  private static String quote(String s, String boundary) {
    return boundary + s + boundary;
  }

  public InterpolableString and(InterpolableString other) {
    return new InterpolableString(
        Stream.concat(
            chunks.stream(),
            other.chunks.stream()
        ).toList()
    );
  }

  public String interpolate(ParamMap paramMap) {
    return chunks.stream()
        .map(c -> c.isFixed ? c.content : Interpolator.interpolate(c.content, paramMap))
        .collect(Collectors.joining());
  }

  public InterpolableString prefixed(String string) {
    return new InterpolableString(
        Stream.concat(
            Stream.of(new Chunk(string, true)),
            chunks.stream()
        ).toList()
    );
  }

  public InterpolableString suffixed(String string) {
    return new InterpolableString(
        Stream.concat(
            chunks.stream(),
            Stream.of(new Chunk(string, true))
        ).toList()
    );
  }

  @Override
  public String toString() {
    return chunks.stream()
        .map(c -> quote(c.content, c.isFixed ? "\"" : StringParser.INTERPOLABLE_STRING_BOUNDARY))
        .collect(Collectors.joining("+"));
  }

  public record Chunk(String content, boolean isFixed) {

  }

}
