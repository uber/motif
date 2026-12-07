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

import motif.CachingStrategy
import motif.Creatable
import motif.DoNotCache

interface StreamParent {
  fun stream(): Stream
}

@motif.Scope(cachingStrategy = CachingStrategy.RUNTIME_SELECTABLE)
interface Scope : Creatable<Scope.Dependencies>, StreamParent {
  fun consumer(): Consumer

  fun repeatedConsumer(): RepeatedConsumer

  fun chainedStream(): ChainedStream

  fun chainConsumer(): ChainConsumer

  fun freshConsumer(): FreshConsumer

  fun cachedAlias(): CachedAlias

  fun uncachedImplementation(): UncachedImplementation

  fun soleOwner(): SoleOwner

  fun publicOwner(): PublicOwner

  fun publicDependency(): PublicDependency

  fun smartOnlyConsumer(): SmartOnlyConsumer

  @motif.Objects
  abstract class Objects {
    abstract fun consumer(): Consumer

    abstract fun streamImpl(): StreamImpl

    abstract fun stream(impl: StreamImpl): Stream

    abstract fun repeatedConsumer(): RepeatedConsumer

    abstract fun repeatedDependency(): RepeatedDependency

    abstract fun chainedStream(middle: IntermediateStream): ChainedStream

    abstract fun intermediateStream(impl: ChainedStreamImpl): IntermediateStream

    abstract fun chainedStreamImpl(): ChainedStreamImpl

    abstract fun chainConsumer(): ChainConsumer

    @DoNotCache
    fun freshConsumer(shared: SharedAlias): FreshConsumer = FreshConsumer(shared)

    abstract fun sharedAlias(middle: SharedMiddle): SharedAlias

    abstract fun sharedMiddle(impl: SharedImplementation): SharedMiddle

    abstract fun sharedImplementation(): SharedImplementation

    abstract fun cachedAlias(impl: UncachedImplementation): CachedAlias

    @DoNotCache
    fun uncachedImplementation(): UncachedImplementation = UncachedImplementation()

    abstract fun soleOwner(): SoleOwner

    abstract fun soleDependency(): SoleDependency

    abstract fun publicOwner(): PublicOwner

    abstract fun publicDependency(): PublicDependency

    @DoNotCache(onlyForSmartCacheMode = true)
    abstract fun smartOnlyConsumer(): SmartOnlyConsumer

    abstract fun smartOnlyDependency(): SmartOnlyDependency
  }

  interface Dependencies
}

interface Stream {
  fun select(value: String)

  fun selection(): String?
}

class StreamImpl : Stream {
  private var selected: String? = null

  override fun select(value: String) {
    selected = value
  }

  override fun selection(): String? = selected
}

class Consumer(val stream: Stream)

class Plugin(parent: StreamParent) {
  val stream: Stream = parent.stream()
}

class RepeatedDependency

class RepeatedConsumer(val first: RepeatedDependency, val second: RepeatedDependency)

interface ChainedStream

interface IntermediateStream : ChainedStream

class ChainedStreamImpl : IntermediateStream

class ChainConsumer(val stream: ChainedStream)

interface SharedAlias

interface SharedMiddle : SharedAlias

class SharedImplementation : SharedMiddle

class FreshConsumer(val shared: SharedAlias)

interface CachedAlias

class UncachedImplementation : CachedAlias

class SoleDependency

class SoleOwner(val dependency: SoleDependency)

class PublicDependency

class PublicOwner(val dependency: PublicDependency)

class SmartOnlyDependency

class SmartOnlyConsumer(val dependency: SmartOnlyDependency)
