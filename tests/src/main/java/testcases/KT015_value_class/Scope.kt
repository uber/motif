/*
 * Copyright (c) 2026 Uber Technologies, Inc.
 *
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
 */
package testcases.KT015_value_class

import motif.Scope

@Scope
interface Scope {

  fun foo(): Foo

  @motif.Objects
  abstract class Objects {

    // Constructor factory method: Motif must call `Foo(userId())`.
    abstract fun foo(): Foo

    // Basic factory method returning a value class: the JVM name is mangled.
    fun userId(): UserId = UserId("u")
  }
}
