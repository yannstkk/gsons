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

import com.google.gson.internal.Excluder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Encapsulates all configuration related to field and class exclusion strategies.
 *
 * <p>Extracted from {@link GsonBuilder} to reduce its responsibilities (God Class refactoring).
 * Handles:
 * <ul>
 *   <li>Modifier-based exclusion</li>
 *   <li>{@link com.google.gson.annotations.Expose} annotation exclusion</li>
 *   <li>Custom {@link ExclusionStrategy} registration</li>
 *   <li>Inner class serialization control</li>
 *   <li>{@link ReflectionAccessFilter} management</li>
 * </ul>
 */
final class ExclusionConfiguration {

    private Excluder excluder = Excluder.DEFAULT;
    private final ArrayDeque<ReflectionAccessFilter> reflectionFilters = new ArrayDeque<>();

    ExclusionConfiguration() {}

    /** Copy constructor used by {@link GsonBuilder#GsonBuilder(Gson)}. */
    ExclusionConfiguration(Gson gson) {
        this.excluder = gson.excluder;
        this.reflectionFilters.addAll(gson.reflectionFilters);
    }

    // -------------------------------------------------------------------------
    // Version support (delegated from GsonBuilder.setVersion)
    // -------------------------------------------------------------------------

    /**
     * Applies a version constraint to the internal excluder.
     *
     * @see GsonBuilder#setVersion(double)
     */
    void withVersion(double version) {
        // Excluder.withVersion() returns a new Excluder instance (immutable pattern)
        excluder = excluder.withVersion(version);
    }

    // -------------------------------------------------------------------------
    // Modifier exclusion
    // -------------------------------------------------------------------------

    /**
     * Configures Gson to exclude all class fields that have the specified modifiers.
     *
     * @see GsonBuilder#excludeFieldsWithModifiers(int...)
     */
    void withModifiers(int... modifiers) {
        Objects.requireNonNull(modifiers);
        // Excluder.withModifiers() returns a new Excluder instance (immutable pattern)
        excluder = excluder.withModifiers(modifiers);
    }

    // -------------------------------------------------------------------------
    // Expose annotation
    // -------------------------------------------------------------------------

    /**
     * Configures Gson to exclude all fields without the {@link com.google.gson.annotations.Expose}
     * annotation.
     *
     * @see GsonBuilder#excludeFieldsWithoutExposeAnnotation()
     */
    void excludeFieldsWithoutExposeAnnotation() {
        // Excluder.excludeFieldsWithoutExposeAnnotation() returns a new Excluder instance
        excluder = excluder.excludeFieldsWithoutExposeAnnotation();
    }

    // -------------------------------------------------------------------------
    // Inner classes
    // -------------------------------------------------------------------------

    /**
     * Disables serialization and deserialization of inner classes.
     *
     * @see GsonBuilder#disableInnerClassSerialization()
     */
    void disableInnerClassSerialization() {
        // Excluder.disableInnerClassSerialization() returns a new Excluder instance
        excluder = excluder.disableInnerClassSerialization();
    }

    // -------------------------------------------------------------------------
    // Custom exclusion strategies
    // -------------------------------------------------------------------------

    /**
     * Adds an exclusion strategy for serialization, deserialization, or both.
     *
     * @param strategy the strategy to add
     * @param serialization whether to apply to serialization
     * @param deserialization whether to apply to deserialization
     * @see GsonBuilder#setExclusionStrategies(ExclusionStrategy...)
     */
    void addExclusionStrategy(
            ExclusionStrategy strategy, boolean serialization, boolean deserialization) {
        Objects.requireNonNull(strategy);
        // Excluder.withExclusionStrategy() returns a new Excluder instance
        excluder = excluder.withExclusionStrategy(strategy, serialization, deserialization);
    }

    // -------------------------------------------------------------------------
    // Reflection access filters
    // -------------------------------------------------------------------------

    /**
     * Adds a reflection access filter.
     * Filters are prepended so the last registered filter is evaluated first.
     *
     * @see GsonBuilder#addReflectionAccessFilter(ReflectionAccessFilter)
     */
    void addReflectionAccessFilter(ReflectionAccessFilter filter) {
        Objects.requireNonNull(filter);
        reflectionFilters.addFirst(filter);
    }

    // -------------------------------------------------------------------------
    // Accessors used by GsonBuilder.create()
    // -------------------------------------------------------------------------

    /** Returns the fully configured {@link Excluder}. */
    Excluder getExcluder() {
        return excluder;
    }

    /** Returns a copy of the registered reflection filters. */
    List<ReflectionAccessFilter> getReflectionFilters() {
        return new ArrayList<>(reflectionFilters);
    }
}