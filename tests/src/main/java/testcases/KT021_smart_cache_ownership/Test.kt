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
package testcases.KT021_smart_cache_ownership

import com.google.common.truth.Truth.assertThat
import motif.CachingStrategy
import motif.MotifRuntimeConfig

object Test {
  @JvmStatic
  fun run() {
    val originalStrategy = MotifRuntimeConfig.cachingStrategy
    val originalPerDependencyLock = MotifRuntimeConfig.usePerDependencyLock
    try {
      for (strategy in
          listOf(CachingStrategy.BASELINE_WITH_LOCK_SELECTABLE, CachingStrategy.SMART_CACHE)) {
        for (usePerDependencyLock in listOf(false, true)) {
          MotifRuntimeConfig.cachingStrategy = strategy
          MotifRuntimeConfig.usePerDependencyLock = usePerDependencyLock
          val scope = ScopeImpl()

          verifyInheritedStream(scope)
          verifyRepeatedParameters(scope)
          verifyAliasChain(scope)
          verifyUncachedConsumer(scope)
          verifyCachedAlias(scope)
          verifySoleOwner(scope, strategy)
          verifyPublicDependency(scope)
          verifySmartOnlyOptOut(scope, strategy)
        }
      }
    } finally {
      MotifRuntimeConfig.cachingStrategy = originalStrategy
      MotifRuntimeConfig.usePerDependencyLock = originalPerDependencyLock
    }
  }

  private fun verifyInheritedStream(scope: Scope) {
    val consumer = scope.consumer()
    val plugin = Plugin(scope)

    consumer.stream.select(SELECTION)

    assertThat(scope.stream()).isSameInstanceAs(consumer.stream)
    assertThat(scope.stream()).isSameInstanceAs(scope.stream())
    assertThat(plugin.stream).isSameInstanceAs(consumer.stream)
    assertThat(plugin.stream.selection()).isEqualTo(SELECTION)
  }

  private fun verifyRepeatedParameters(scope: Scope) {
    val consumer = scope.repeatedConsumer()

    assertThat(consumer.first).isSameInstanceAs(consumer.second)
    assertThat(scope.repeatedConsumer()).isSameInstanceAs(consumer)
  }

  private fun verifyAliasChain(scope: Scope) {
    val consumer = scope.chainConsumer()

    val publicStream = scope.chainedStream()

    assertThat(publicStream).isSameInstanceAs(consumer.stream)
    assertThat(scope.chainedStream()).isSameInstanceAs(publicStream)
  }

  private fun verifyUncachedConsumer(scope: Scope) {
    val first = scope.freshConsumer()

    val second = scope.freshConsumer()

    assertThat(second).isNotSameInstanceAs(first)
    assertThat(second.shared).isSameInstanceAs(first.shared)
  }

  private fun verifyCachedAlias(scope: Scope) {
    val cached = scope.cachedAlias()

    val firstUncached = scope.uncachedImplementation()
    val secondUncached = scope.uncachedImplementation()

    assertThat(firstUncached).isNotSameInstanceAs(secondUncached)
    assertThat(cached).isNotSameInstanceAs(firstUncached)
    assertThat(scope.cachedAlias()).isSameInstanceAs(cached)
  }

  private fun verifySoleOwner(scope: Scope, strategy: CachingStrategy) {
    val owner = scope.soleOwner()

    assertThat(scope.soleOwner()).isSameInstanceAs(owner)
    assertThat(scope.soleOwner().dependency).isSameInstanceAs(owner.dependency)
    if (strategy == CachingStrategy.SMART_CACHE) {
      val baselineClass = Class.forName(ScopeImpl::class.java.name + "_BaselineSelectableLock")
      val baselineFields = baselineClass.declaredFields.map { it.name }
      assertThat(baselineFields).contains("soleDependency")
      assertThat(baselineFields).contains("lock_soleDependency")

      val smartClass = Class.forName(ScopeImpl::class.java.name + "_SmartCache")
      val fields = smartClass.declaredFields.map { it.name }
      assertThat(fields).contains("soleOwner")
      assertThat(fields).doesNotContain("soleDependency")
      assertThat(fields).doesNotContain("lock_soleDependency")
    }
  }

  private fun verifyPublicDependency(scope: Scope) {
    val owner = scope.publicOwner()

    val dependency = scope.publicDependency()

    assertThat(dependency).isSameInstanceAs(owner.dependency)
    assertThat(scope.publicDependency()).isSameInstanceAs(dependency)
    assertThat(scope.publicOwner()).isSameInstanceAs(owner)
  }

  private fun verifySmartOnlyOptOut(scope: Scope, strategy: CachingStrategy) {
    val first = scope.smartOnlyConsumer()

    val second = scope.smartOnlyConsumer()

    assertThat(second.dependency).isSameInstanceAs(first.dependency)
    val suffix =
        if (strategy == CachingStrategy.SMART_CACHE) "_SmartCache" else "_BaselineSelectableLock"
    val fields = Class.forName(ScopeImpl::class.java.name + suffix).declaredFields.map { it.name }
    assertThat(fields).contains("smartOnlyDependency")
    if (strategy == CachingStrategy.SMART_CACHE) {
      assertThat(second).isNotSameInstanceAs(first)
      assertThat(fields).doesNotContain("smartOnlyConsumer")
      assertThat(fields).doesNotContain("lock_smartOnlyConsumer")
    } else {
      assertThat(second).isSameInstanceAs(first)
      assertThat(fields).contains("smartOnlyConsumer")
      assertThat(fields).contains("lock_smartOnlyConsumer")
    }
    assertThat(fields).doesNotContain("freshConsumer")
    assertThat(fields).doesNotContain("lock_freshConsumer")
  }

  private const val SELECTION = "selected_reason"
}
