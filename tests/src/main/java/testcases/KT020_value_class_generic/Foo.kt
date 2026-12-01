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
package testcases.KT020_value_class_generic

@JvmInline value class Box<T>(val value: T)

class Foo(private val name: Box<String>, private val count: Box<Int>) {

  // Plain-typed accessors so the Java Test can read the values without hitting mangled getters.
  val rawName: String
    get() = name.value

  val rawCount: Int
    get() = count.value
}
