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

public final class Types {
    private Types() {}

    public interface Stream {
        void select(String value);
        String selected();
    }

    public static final class StreamImpl implements Stream {
        private String selection;

        @Override
        public void select(String value) {
            selection = value;
        }

        @Override
        public String selected() {
            return selection;
        }
    }

    public static final class SelectionConsumer {
        public final Stream stream;

        public SelectionConsumer(Stream stream) {
            this.stream = stream;
        }
    }

    public static final class RepeatedDependency {}

    public static final class RepeatedPair {
        public final RepeatedDependency first;
        public final RepeatedDependency second;

        public RepeatedPair(RepeatedDependency first, RepeatedDependency second) {
            this.first = first;
            this.second = second;
        }
    }

    public interface LeftAlias {}
    public interface RightAlias {}
    public static final class SharedImplementation implements LeftAlias, RightAlias {}

    public static final class Diamond {
        public final LeftAlias left;
        public final RightAlias right;

        public Diamond(LeftAlias left, RightAlias right) {
            this.left = left;
            this.right = right;
        }
    }

    public interface RootAlias {}
    public interface MiddleAlias extends RootAlias {}
    public static final class UncachedRootImplementation implements MiddleAlias {}

    public static final class UncachedRoot {
        public final RootAlias stream;

        public UncachedRoot(RootAlias stream) {
            this.stream = stream;
        }
    }

    public interface CachedAlias {}
    public static final class UncachedImplementation implements CachedAlias {}

    public static final class FirstAliasConsumer {
        public final CachedAlias alias;

        public FirstAliasConsumer(CachedAlias alias) {
            this.alias = alias;
        }
    }

    public static final class SecondAliasConsumer {
        public final CachedAlias alias;

        public SecondAliasConsumer(CachedAlias alias) {
            this.alias = alias;
        }
    }

    public static final class OwnedChild {}

    public static final class OwnedOwner {
        public final OwnedChild child;

        public OwnedOwner(OwnedChild child) {
            this.child = child;
        }
    }

    public interface RetryStream {}
    public static final class RetryStreamImpl implements RetryStream {}

    public static final class AttemptLog {
        public int calls;
        public RetryStream firstStream;
    }

    public static final class FailingRoot {
        public final RetryStream stream;

        public FailingRoot(RetryStream stream) {
            this.stream = stream;
        }
    }

    public interface ExternalAlias {}
    public static final class ExternalImplementation implements ExternalAlias {}
}
