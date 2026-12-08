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
package testcases.KT022_smart_cache_boxed_alias

import motif.CachingStrategy
import motif.Creatable

interface Marker {
  fun raw(): String
}

@JvmInline
value class Token(val value: String) : Marker {
  override fun raw(): String = value
}

interface Accessors {
  fun token(): Token

  fun marker(): Marker

  fun number(): Int

  fun boxedNumber(): Number
}

abstract class SharedObjects {
  fun token(): Token = Token("token")

  abstract fun marker(token: Token): Marker

  fun number(): Int = Int.MAX_VALUE

  abstract fun boxedNumber(number: Int): Number
}

@motif.Scope(cachingStrategy = CachingStrategy.BASELINE_WITH_LOCK_SELECTABLE)
interface BaselineScope : Accessors, Creatable<BaselineScope.Dependencies> {
  @motif.Objects abstract class Objects : SharedObjects()

  interface Dependencies
}

@motif.Scope(cachingStrategy = CachingStrategy.SMART_CACHE)
interface SmartScope : Accessors, Creatable<SmartScope.Dependencies> {
  @motif.Objects abstract class Objects : SharedObjects()

  interface Dependencies
}
