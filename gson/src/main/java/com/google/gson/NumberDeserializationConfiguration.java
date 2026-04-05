/*
 * Copyright (C) 2008 Google Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.gson;

import java.util.Objects;

/**
 * Encapsulates the configuration of number deserialization strategies for {@link Object} and
 * {@link Number} target types.
 *
 * <p>Extracted from {@link GsonBuilder} to reduce its responsibilities (God Class refactoring).
 * Handles:
 * <ul>
 *   <li>{@link ToNumberStrategy} for {@code Object} deserialization
 *       (default: {@link ToNumberPolicy#DOUBLE})</li>
 *   <li>{@link ToNumberStrategy} for {@code Number} deserialization
 *       (default: {@link ToNumberPolicy#LAZILY_PARSED_NUMBER})</li>
 * </ul>
 *
 * @see GsonBuilder#setObjectToNumberStrategy(ToNumberStrategy)
 * @see GsonBuilder#setNumberToNumberStrategy(ToNumberStrategy)
 */
final class NumberDeserializationConfiguration {

    private ToNumberStrategy objectToNumberStrategy = Gson.DEFAULT_OBJECT_TO_NUMBER_STRATEGY;
    private ToNumberStrategy numberToNumberStrategy = Gson.DEFAULT_NUMBER_TO_NUMBER_STRATEGY;

    NumberDeserializationConfiguration() {}

    /** Copy constructor used by {@link GsonBuilder#GsonBuilder(Gson)}. */
    NumberDeserializationConfiguration(Gson gson) {
        this.objectToNumberStrategy = gson.objectToNumberStrategy;
        this.numberToNumberStrategy = gson.numberToNumberStrategy;
    }



    /**
     * Sets the strategy used when deserializing a JSON number into an {@link Object} field.
     *
     * <p>The default is {@link ToNumberPolicy#DOUBLE}.
     *
     * @param strategy must not be {@code null}
     * @see GsonBuilder#setObjectToNumberStrategy(ToNumberStrategy)
     */
    NumberDeserializationConfiguration setObjectToNumberStrategy(ToNumberStrategy strategy) {
        this.objectToNumberStrategy = Objects.requireNonNull(strategy);
        return this;
    }


    /**
     * Sets the strategy used when deserializing a JSON number into a {@link Number} field.
     *
     * <p>The default is {@link ToNumberPolicy#LAZILY_PARSED_NUMBER}.
     *
     * @param strategy must not be {@code null}
     * @see GsonBuilder#setNumberToNumberStrategy(ToNumberStrategy)
     */
    NumberDeserializationConfiguration setNumberToNumberStrategy(ToNumberStrategy strategy) {
        this.numberToNumberStrategy = Objects.requireNonNull(strategy);
        return this;
    }


    ToNumberStrategy getObjectToNumberStrategy() {
        return objectToNumberStrategy;
    }

    ToNumberStrategy getNumberToNumberStrategy() {
        return numberToNumberStrategy;
    }
}