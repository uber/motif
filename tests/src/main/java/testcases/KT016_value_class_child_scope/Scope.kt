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
package testcases.KT016_value_class_child_scope

import motif.Scope

@JvmInline value class StoreId(val value: String)

@JvmInline value class OrderId(val value: String)

class Bar(private val storeId: StoreId, private val orderId: OrderId) {
  val raw: String
    get() = "${storeId.value}/${orderId.value}"
}

@Scope
interface Parent {

  // Both parameters erase to String in the JVM signature.
  fun child(storeId: StoreId, orderId: OrderId): Child
}

@Scope
interface Child {

  fun bar(): Bar

  @motif.Objects
  abstract class Objects {
    abstract fun bar(): Bar
  }
}
