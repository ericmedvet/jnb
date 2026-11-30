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
import java.util.List;
import org.junit.jupiter.api.Test;

class NamedBuilderTest {

  public enum Color { RED, GREEN, BLUE, BLACK }

  public record Dog(String name, List<String> nickNames, Color color, int age, double weight) {

  }

  public record Person(String firstName, String lastName, int age, Dog dog, List<Person> friends) {

  }

  private static class Things {

    private Things() {
    }

    public static Person personNoDefaults(
        @Param("firstName") String firstName,
        @Param("lastName") String lastName,
        @Param("age") int age,
        @Param("dog") Dog dog,
        @Param("friends") List<Person> friends
    ) {
      return new Person(firstName, lastName, age, dog, friends);
    }

    public static Person person(
        @Param("firstName") String firstName,
        @Param(value = "lastName", dS = "rossi") String lastName,
        @Param(value = "age", dI = 47) int age,
        @Param(value = "dog", dNPM = "dog()") Dog dog,
        @Param("friends") List<Person> friends
    ) {
      return new Person(firstName, lastName, age, dog, friends);
    }

    public static Dog dog(
        @Param(value = "name", iS = "dog[{color}]") String name,
        @Param("nickNames") List<String> nickNames,
        @Param(value = "color", dS = "red") Color color,
        @Param(value = "age", dI = 2) int age,
        @Param(value = "weight", dD = 10.5) double weight
    ) {
      return new Dog(name, nickNames, color, age, weight);
    }
  }

  private final static NamedBuilder<?> NB = NamedBuilder.fromUtilityClass(Things.class);

  @Test
  void buildNoDefaults() {
    assertThatExceptionOfType(BuilderException.class)
        .as("missing required params")
        .isThrownBy(() -> NB.build("personNoDefaults(firstName=Eric)"));
  }

  @Test
  void build() {
    assertThat((Dog) NB.build("dog()"))
        .as("dog with defaults")
        .isEqualTo(new Dog("dog[RED]", List.of(), Color.RED, 2, 10.5));
    assertThat((Dog) NB.build("dog(name=sissi;color=black;age=2;weight=13)"))
        .as("dog all params")
        .isEqualTo(new Dog("sissi", List.of(), Color.BLACK, 2, 13));
    assertThat((Dog) NB.build("dog(name=''dog{age}'';age=4)"))
        .as("dog with interpolated name")
        .extracting(Dog::name)
        .isEqualTo("dog4");
  }

  @Test
  void buildOfComposed() {
    assertThat((Person) NB.build("person(firstName=mario)"))
        .as("person with defaults")
        .returns(
            new Dog("dog[RED]", List.of(), Color.RED, 2, 10.5),
            from(Person::dog)
        )
        .returns(List.of(), from(Person::friends))
        .returns("mario", from(Person::firstName));
    assertThat((Person) NB.build("person(firstName=''owner of {dog.name}'')"))
        .as("person with interpolated name")
        .extracting(Person::firstName)
        .isEqualTo("owner of dog[RED]");
  }

  @Test
  void buildOfManyInterpolated() {
    assertThat((Dog) NB.build("dog(name=sissi;nickNames=[''bella {name}'';''brava {name}''])"))
        .as("all interpolable strings")
        .extracting(Dog::nickNames)
        .isEqualTo(List.of("bella sissi", "brava sissi"));
    assertThat((Dog) NB.build("dog(name=sissi;nickNames=[bella;''brava {name}''])"))
        .as("mixed interpolable strings")
        .extracting(Dog::nickNames)
        .isEqualTo(List.of("bella", "brava sissi"));
    assertThat((Dog) NB.build("dog(name=sissi;nickNames=[bella;brava])"))
        .as("no interpolable strings")
        .extracting(Dog::nickNames)
        .isEqualTo(List.of("bella", "brava"));
  }

  @Test
  void buildWithConstant() {
    assertThat((Dog) NB.build("""
        $name = sissi
        dog(name=$name)
        """))
        .as("string")
        .extracting(Dog::name)
        .isEqualTo("sissi");
    assertThat((Dog) NB.build("""
        $name = ''dog-{color}''
        dog(name=$name;color=black)
        """))
        .as("simple interpolated string")
        .extracting(Dog::name)
        .isEqualTo("dog-BLACK");
    assertThat((Dog) NB.build("""
        $bellaNickName = ''bella {name}''
        dog(name=sissi;nickNames=[nera;$bellaNickName])
        """))
        .as("interpolated string as list value")
        .extracting(Dog::nickNames)
        .isEqualTo(List.of("nera", "bella sissi"));
    assertThat((Dog) NB.build("""
        $suffix = ''bella-{color}''
        dog(name="sissi "+$suffix;color=black)
        """))
        .as("interpolated string as suffix")
        .extracting(Dog::name)
        .isEqualTo("sissi bella-BLACK");
    assertThat((Dog) NB.build("""
        $prefix = ''bella-{color}''
        dog(name=$prefix+" sissi";color=black)
        """))
        .as("interpolated string as suffix")
        .extracting(Dog::name)
        .isEqualTo("bella-BLACK sissi");
  }

  @Test
  void fillWithDefaults() {
    assertThat(NB.fillWithDefaults(StringParser.parse("dog(name=sissi)")))
        .as("contains missing enum")
        .extracting(npm -> npm.value("color"))
        .isEqualTo(Color.RED);
    assertThat(NB.fillWithDefaults(StringParser.parse("dog(name=sissi;size=m)")))
        .as("retains useless var")
        .extracting(npm -> npm.value("size"))
        .isEqualTo("m");
  }
}
