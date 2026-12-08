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
package testcases.T090_smart_cache_ownership;

import motif.CachingStrategy;
import motif.Creatable;
import motif.DoNotCache;
import testcases.T090_smart_cache_ownership.Types.*;

@motif.Scope(cachingStrategy = CachingStrategy.RUNTIME_SELECTABLE)
public interface Scope extends Creatable<Scope.Dependencies>, Parent {
    SelectionConsumer selectionConsumer();
    RepeatedPair repeatedPair();
    Diamond diamond();
    UncachedRoot uncachedRoot();
    FirstAliasConsumer firstAliasConsumer();
    SecondAliasConsumer secondAliasConsumer();
    UncachedImplementation uncachedImplementation();
    OwnedOwner ownedOwner();
    RetryStream retryStream();
    FailingRoot failingRoot();
    ExternalAlias externalAlias();
    int primitiveValue();
    Number boxedValue();
    Integer integerValue();
    Object objectValue();

    @motif.Objects
    abstract class Objects {
        abstract StreamImpl streamImpl();
        abstract Stream stream(StreamImpl impl);
        abstract SelectionConsumer selectionConsumer();

        abstract RepeatedDependency repeatedDependency();

        RepeatedPair repeatedPair(RepeatedDependency first, RepeatedDependency second) {
            return new RepeatedPair(first, second);
        }

        abstract SharedImplementation sharedImplementation();
        abstract LeftAlias leftAlias(SharedImplementation impl);
        abstract RightAlias rightAlias(SharedImplementation impl);
        abstract Diamond diamond();

        abstract UncachedRootImplementation uncachedRootImplementation();
        abstract MiddleAlias middleAlias(UncachedRootImplementation impl);
        abstract RootAlias rootAlias(MiddleAlias middle);

        @DoNotCache
        UncachedRoot uncachedRoot(RootAlias stream) {
            return new UncachedRoot(stream);
        }

        @DoNotCache
        UncachedImplementation uncachedImplementation() {
            return new UncachedImplementation();
        }

        abstract CachedAlias cachedAlias(UncachedImplementation impl);
        abstract FirstAliasConsumer firstAliasConsumer();
        abstract SecondAliasConsumer secondAliasConsumer();

        abstract OwnedChild ownedChild();
        abstract OwnedOwner ownedOwner();
        abstract RetryStreamImpl retryStreamImpl();
        abstract RetryStream retryStream(RetryStreamImpl impl);

        FailingRoot failingRoot(RetryStream stream, AttemptLog attempts) {
            if (attempts.calls++ == 0) {
                attempts.firstStream = stream;
                throw new IllegalStateException("first attempt");
            }
            return new FailingRoot(stream);
        }

        abstract ExternalAlias externalAlias(ExternalImplementation impl);

        int primitiveValue() {
            return 1000;
        }

        abstract Number boxedValue(int value);

        Integer integerValue() {
            return 1001;
        }

        abstract Object objectValue(Integer value);
    }

    interface Dependencies {
        AttemptLog attemptLog();
        ExternalImplementation externalImplementation();
    }
}
