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
package testcases.KT017_value_class_access_method

import motif.Scope

@JvmInline value class UserId(val value: String)

interface Accessors {

  // Access method returning a value class, inherited from a supertype: the override Motif
  // generates must keep the value-class return type, not the underlying String.
  fun currentUserId(): UserId
}

@Scope
interface Scope : Accessors {

  @motif.Objects
  abstract class Objects {

    fun userId(): UserId = UserId("u")
  }
}
