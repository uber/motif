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
@file:OptIn(ExperimentalProcessingApi::class)

package com.uber.xprocessing.ext

import androidx.room.compiler.processing.ExperimentalProcessingApi
import androidx.room.compiler.processing.XType
import androidx.room.compiler.processing.XTypeElement

/**
 * A Kotlin value class erases to its underlying type in the JVM signature, so [XType.typeName]
 * reports `java.lang.String` for `value class UserId(val value: String)`. On the KSP backend the
 * declared type is still reachable through [XType.typeElement]; on JAVAC the element is already the
 * underlying type, so these return null there.
 */
fun XType.valueClassElement(): XTypeElement? =
    try {
      typeElement?.takeIf { it.isValueClass() }
    } catch (t: Throwable) {
      null
    }

fun XType.isErasedValueClass(): Boolean = valueClassElement() != null
