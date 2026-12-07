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

import com.google.common.truth.Truth.assertThat
import motif.MotifRuntimeConfig

object Test {
  @JvmStatic
  fun run() {
    val originalPerDependencyLock = MotifRuntimeConfig.usePerDependencyLock
    try {
      for (usePerDependencyLock in listOf(false, true)) {
        MotifRuntimeConfig.usePerDependencyLock = usePerDependencyLock
        // Constant strategies avoid the runtime wrapper's unsupported value-class mangling.
        for (scope in listOf<Accessors>(BaselineScopeImpl(), SmartScopeImpl())) {
          verifyValueClassAlias(scope)
          verifyPrimitiveAlias(scope)
        }
      }
    } finally {
      MotifRuntimeConfig.usePerDependencyLock = originalPerDependencyLock
    }
  }

  private fun verifyValueClassAlias(scope: Accessors) {
    val token = scope.token()

    val marker = scope.marker()

    assertThat(marker.raw()).isEqualTo(token.value)
    assertThat(scope.marker()).isSameInstanceAs(marker)
  }

  private fun verifyPrimitiveAlias(scope: Accessors) {
    val number = scope.number()

    val boxed = scope.boxedNumber()

    assertThat(boxed.toInt()).isEqualTo(number)
    assertThat(scope.boxedNumber()).isSameInstanceAs(boxed)
  }
}
