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
package testcases.KT019_value_class_spread

import motif.Scope
import motif.Spread

@JvmInline value class UserId(val value: String)

class Session {

  // Spread method returning a value class: its JVM name carries a -hash suffix, but the generated
  // Kotlin provider must call it by its source name.
  fun userId(): UserId = UserId("u")
}

@Scope
interface Scope {

  fun userId(): UserId

  @motif.Objects
  abstract class Objects {

    @Spread fun session(): Session = Session()
  }
}
