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
package io.github.ericmedvet.jnb.core.parsing;

import static org.assertj.core.api.Assertions.*;

import io.github.ericmedvet.jnb.core.InterpolableString;
import io.github.ericmedvet.jnb.core.NamedParamMap;
import org.junit.jupiter.api.Test;

class StringParserTest {

  @Test
  void parseSimple() {
    assertThat(StringParser.parse("""
        dog(name=sissi)
        """))
        .as("produces a NamedParamMap")
        .isInstanceOf(NamedParamMap.class);
    assertThat(StringParser.parse("""
        dog(name=sissi;legs=4;nickname=''bella {name}'')
        """))
        .as("has params of correct type and content")
        .returns("sissi", npm -> npm.value("name"))
        .returns(new InterpolableString("bella {name}"), npm -> npm.value("nickname"))
        .returns(4, npm -> npm.value("legs"));
  }

  @Test
  void parseWithConstants() {
    assertThat(StringParser.parse("""
        $name = sissi
        dog(name=$name)
        """))
        .as("string")
        .extracting(npm -> npm.value("name"))
        .isEqualTo("sissi");
    assertThat(StringParser.parse("""
        $nickname = ''bella {name}''
        dog(name=sissi;nickname=$nickname)
        """))
        .as("interpolable string")
        .extracting(npm -> npm.value("nickname"))
        .isEqualTo(new InterpolableString("bella {name}"));
  }

}
