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

import static com.google.common.truth.Truth.assertThat;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import motif.CachingStrategy;
import motif.MotifRuntimeConfig;
import testcases.T090_smart_cache_ownership.Types.*;

public class Test {
    public static void run() throws Exception {
        CachingStrategy originalStrategy = MotifRuntimeConfig.cachingStrategy;
        boolean originalLocks = MotifRuntimeConfig.usePerDependencyLock;
        try {
            for (CachingStrategy strategy : new CachingStrategy[] {
                    CachingStrategy.BASELINE_WITH_LOCK_SELECTABLE, CachingStrategy.SMART_CACHE}) {
                MotifRuntimeConfig.cachingStrategy = strategy;
                for (boolean locks : new boolean[] {false, true}) {
                    MotifRuntimeConfig.usePerDependencyLock = locks;
                    verifyInheritedStream();
                    verifyRepeatedParameters();
                    verifyDiamondAliases();
                    verifyUncachedRoot();
                    verifyAliasOverUncachedImplementation();
                    verifyOwnedChild();
                    verifyRetryKeepsPublicStream();
                    verifyExternalProviderAlias();
                    verifyBoxedAlias();
                    verifyBoxedReferenceAlias();
                }
            }
            verifyOwnedChildFieldElided();
        } finally {
            MotifRuntimeConfig.cachingStrategy = originalStrategy;
            MotifRuntimeConfig.usePerDependencyLock = originalLocks;
        }
    }

    private static Scope newScope() {
        return new ScopeImpl(new Dependencies());
    }

    private static void verifyInheritedStream() {
        // The inherited accessor must share the constructor consumer's mutable stream.
        Scope scope = newScope();
        SelectionConsumer consumer = scope.selectionConsumer();
        Plugin plugin = new Plugin(scope.stream());

        consumer.stream.select("selected_option");

        assertThat(plugin.selected()).isEqualTo("selected_option");
        assertThat(scope.stream()).isSameInstanceAs(consumer.stream);
        assertThat(scope.selectionConsumer()).isSameInstanceAs(consumer);
    }

    private static void verifyRepeatedParameters() {
        Scope scope = newScope();
        RepeatedPair pair = scope.repeatedPair();

        assertThat(pair.first).isSameInstanceAs(pair.second);
        assertThat(scope.repeatedPair()).isSameInstanceAs(pair);
    }

    private static void verifyDiamondAliases() {
        Scope scope = newScope();
        Diamond diamond = scope.diamond();

        assertThat(diamond.left).isSameInstanceAs(diamond.right);
        assertThat(scope.diamond()).isSameInstanceAs(diamond);
    }

    private static void verifyUncachedRoot() {
        Scope scope = newScope();
        UncachedRoot first = scope.uncachedRoot();
        UncachedRoot second = scope.uncachedRoot();

        assertThat(first).isNotSameInstanceAs(second);
        assertThat(first.stream).isSameInstanceAs(second.stream);
    }

    private static void verifyAliasOverUncachedImplementation() {
        Scope scope = newScope();
        CachedAlias first = scope.firstAliasConsumer().alias;
        CachedAlias second = scope.secondAliasConsumer().alias;

        assertThat(first).isSameInstanceAs(second);
        assertThat(scope.uncachedImplementation()).isNotSameInstanceAs(first);
        assertThat(scope.uncachedImplementation())
                .isNotSameInstanceAs(scope.uncachedImplementation());
    }

    private static void verifyOwnedChild() {
        Scope scope = newScope();
        OwnedOwner owner = scope.ownedOwner();

        assertThat(owner.child).isNotNull();
        assertThat(scope.ownedOwner()).isSameInstanceAs(owner);
        assertThat(scope.ownedOwner().child).isSameInstanceAs(owner.child);
    }

    private static void verifyRetryKeepsPublicStream() {
        Dependencies dependencies = new Dependencies();
        Scope scope = new ScopeImpl(dependencies);
        try {
            scope.failingRoot();
            throw new AssertionError("The first root attempt must fail");
        } catch (IllegalStateException expected) {
            assertThat(expected).hasMessageThat().isEqualTo("first attempt");
        }
        RetryStream firstStream = dependencies.attempts.firstStream;
        assertThat(firstStream).isNotNull();
        assertThat(scope.retryStream()).isSameInstanceAs(firstStream);

        FailingRoot root = scope.failingRoot();

        assertThat(root.stream).isSameInstanceAs(firstStream);
        assertThat(scope.failingRoot()).isSameInstanceAs(root);
        assertThat(dependencies.attempts.calls).isEqualTo(2);
    }

    private static void verifyExternalProviderAlias() {
        Dependencies dependencies = new Dependencies();
        Scope scope = new ScopeImpl(dependencies);
        ExternalAlias first = scope.externalAlias();

        assertThat(scope.externalAlias()).isSameInstanceAs(first);
        assertThat(dependencies.externalCalls).isEqualTo(1);
    }

    private static void verifyBoxedAlias() {
        Scope scope = newScope();
        assertThat(scope.primitiveValue()).isEqualTo(1000);
        Number first = scope.boxedValue();

        assertThat(first.intValue()).isEqualTo(1000);
        assertThat(scope.boxedValue()).isSameInstanceAs(first);
    }

    private static void verifyBoxedReferenceAlias() {
        Scope scope = newScope();
        assertThat(scope.integerValue().intValue()).isEqualTo(1001);
        Object first = scope.objectValue();

        assertThat(first).isEqualTo(1001);
        assertThat(scope.objectValue()).isSameInstanceAs(first);
    }

    private static void verifyOwnedChildFieldElided() throws ClassNotFoundException {
        Class<?> baselineClass =
                Class.forName(Scope.class.getName() + "Impl_BaselineSelectableLock");
        List<String> baselineFields = new ArrayList<>();
        for (Field field : baselineClass.getDeclaredFields()) {
            baselineFields.add(field.getName());
        }
        assertThat(baselineFields).contains("typesOwnedChild");
        assertThat(baselineFields).contains("lock_typesOwnedChild");

        Class<?> smartClass = Class.forName(Scope.class.getName() + "Impl_SmartCache");
        List<String> fields = new ArrayList<>();
        for (Field field : smartClass.getDeclaredFields()) {
            fields.add(field.getName());
        }
        assertThat(fields).contains("typesOwnedOwner");
        assertThat(fields).doesNotContain("typesOwnedChild");
        assertThat(fields).doesNotContain("lock_typesOwnedChild");
    }

    private static final class Plugin {
        private final Stream stream;

        Plugin(Stream stream) {
            this.stream = stream;
        }

        String selected() {
            return stream.selected();
        }
    }

    private static final class Dependencies implements Scope.Dependencies {
        final AttemptLog attempts = new AttemptLog();
        int externalCalls;

        @Override
        public AttemptLog attemptLog() {
            return attempts;
        }

        @Override
        public ExternalImplementation externalImplementation() {
            externalCalls++;
            return new ExternalImplementation();
        }
    }
}
