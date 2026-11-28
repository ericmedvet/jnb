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

import static org.assertj.core.api.Assertions.*;

import io.github.ericmedvet.jnb.core.parsing.StringParser;
import org.junit.jupiter.api.Test;

class InterpolatorTest {

  @Test
  void interpolate() {
    assertThat(
        Interpolator.interpolate(
            "dog nick is {dog.nick}",
            StringParser.parse("person(name=eric;dog=dog(nick=sissi))")
        )
    )
        .as("two levels, no interpolation")
        .isEqualTo("dog nick is sissi");
    assertThat(
        Interpolator.interpolate(
            "owner name is {name}",
            StringParser.parse("person(name=''owner of {dog.name}'';dog=dog(nick=''bella {name}'';name=sissi))")
        )
    )
        .as("two levels, interpolation on first")
        .isEqualTo("owner name is owner of sissi");
    assertThat(
        Interpolator.interpolate(
            "dog nick is {dog.nick}",
            StringParser.parse("person(name=eric;dog=dog(nick=''bella {name}'';name=sissi))")
        )
    )
        .as("two levels, interpolation on second")
        .isEqualTo("dog nick is bella sissi");
  }

}
