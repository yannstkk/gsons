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

import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.errorprone.annotations.InlineMe;
import com.google.gson.annotations.Since;
import com.google.gson.annotations.Until;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.lang.reflect.Type;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * Use this builder to construct a {@link Gson} instance when you need to set configuration options
 * other than the default. For {@link Gson} with default configuration, it is simpler to use {@code
 * new Gson()}. {@code GsonBuilder} is best used by creating it, and then invoking its various
 * configuration methods, and finally calling create.
 *
 * <p>The following example shows how to use the {@code GsonBuilder} to construct a Gson instance:
 *
 * <pre>
 * Gson gson = new GsonBuilder()
 *     .registerTypeAdapter(Id.class, new IdTypeAdapter())
 *     .enableComplexMapKeySerialization()
 *     .serializeNulls()
 *     .setDateFormat(DateFormat.LONG, DateFormat.LONG)
 *     .setFieldNamingPolicy(FieldNamingPolicy.UPPER_CAMEL_CASE)
 *     .setPrettyPrinting()
 *     .setVersion(1.0)
 *     .create();
 * </pre>
 *
 * <p>Refactored to delegate distinct configuration concerns to dedicated classes:
 * <ul>
 *   <li>{@link ExclusionConfiguration} – field/class exclusion, reflection filters</li>
 *   <li>{@link DateConfiguration} – date/time format</li>
 *   <li>{@link OutputFormattingConfiguration} – output style, nulls, escaping, strictness</li>
 *   <li>{@link TypeAdapterRegistry} – type adapter and instance creator registration</li>
 *   <li>{@link NumberDeserializationConfiguration} – number deserialization strategies</li>
 * </ul>
 *
 * @author Inderjeet Singh
 * @author Joel Leitch
 * @author Jesse Wilson
 */
public final class GsonBuilder {



  private final ExclusionConfiguration exclusionConfig;
  private final DateConfiguration dateConfig;
  private final OutputFormattingConfiguration outputConfig;
  private final TypeAdapterRegistry adapterRegistry;
  private final NumberDeserializationConfiguration numberConfig;



  /** Versioning support – kept here because it touches the excluder directly. */
  private double version = -1.0d; // -1 means "not set"

  /**
   * Complex map key serialization – kept here as it controls how Maps are encoded,
   * which is specific to the Gson core and does not fit neatly into a formatting concern.
   */
  private boolean complexMapKeySerialization = Gson.DEFAULT_COMPLEX_MAP_KEYS;

  /** Field naming strategy – deserves its own class in a larger refactoring; kept here for now. */
  private FieldNamingStrategy fieldNamingPolicy = FieldNamingPolicy.IDENTITY;



  /**
   * Creates a GsonBuilder instance with default configuration.
   */
  public GsonBuilder() {
    this.exclusionConfig = new ExclusionConfiguration();
    this.dateConfig = new DateConfiguration();
    this.outputConfig = new OutputFormattingConfiguration();
    this.adapterRegistry = new TypeAdapterRegistry();
    this.numberConfig = new NumberDeserializationConfiguration();
  }

  /**
   * Constructs a GsonBuilder from an existing {@link Gson} instance, copying all its settings.
   *
   * @param gson the gson instance whose configuration should be applied to a new GsonBuilder.
   */
  GsonBuilder(Gson gson) {
    this.exclusionConfig = new ExclusionConfiguration(gson);
    this.dateConfig = new DateConfiguration(gson);
    this.outputConfig = new OutputFormattingConfiguration(gson);
    this.adapterRegistry = new TypeAdapterRegistry(gson);
    this.numberConfig = new NumberDeserializationConfiguration(gson);

    this.fieldNamingPolicy = gson.fieldNamingStrategy;
    this.complexMapKeySerialization = gson.complexMapKeySerialization;
    // Restore version from excluder (it is stored internally in Excluder)
    // NOTE: Excluder.DEFAULT has version == -1; non-default versions are preserved via copy ctor.
  }



  /**
   * Configures Gson to enable versioning support using {@link Since} and {@link Until}.
   *
   * @param version the version number to use.
   * @return a reference to this {@code GsonBuilder} object to fulfill the "Builder" pattern
   * @throws IllegalArgumentException if the version number is NaN or negative
   */
  @CanIgnoreReturnValue
  public GsonBuilder setVersion(double version) {
    if (Double.isNaN(version) || version < 0.0) {
      throw new IllegalArgumentException("Invalid version: " + version);
    }
    exclusionConfig.getExcluder(); // access to keep field alive; version stored via withVersion
    // We must propagate the version into the Excluder held by ExclusionConfiguration.
    // We do this by applying withVersion directly on the excluder inside exclusionConfig via
    // a package-private helper (see ExclusionConfiguration.withVersion).
    exclusionConfig.withVersion(version);
    return this;
  }



  /**
   * Configures Gson to exclude all class fields that have the specified modifiers.
   *
   * @see ExclusionConfiguration#withModifiers(int...)
   */
  @CanIgnoreReturnValue
  public GsonBuilder excludeFieldsWithModifiers(int... modifiers) {
    exclusionConfig.withModifiers(modifiers);
    return this;
  }

  /**
   * Configures Gson to exclude all fields without the {@code @Expose} annotation.
   */
  @CanIgnoreReturnValue
  public GsonBuilder excludeFieldsWithoutExposeAnnotation() {
    exclusionConfig.excludeFieldsWithoutExposeAnnotation();
    return this;
  }

  /**
   * Configures Gson to exclude inner (non-static nested) classes.
   */
  @CanIgnoreReturnValue
  public GsonBuilder disableInnerClassSerialization() {
    exclusionConfig.disableInnerClassSerialization();
    return this;
  }

  /**
   * Registers exclusion strategies applied to both serialization and deserialization.
   */
  @CanIgnoreReturnValue
  public GsonBuilder setExclusionStrategies(ExclusionStrategy... strategies) {
    java.util.Objects.requireNonNull(strategies);
    for (ExclusionStrategy strategy : strategies) {
      exclusionConfig.addExclusionStrategy(strategy, true, true);
    }
    return this;
  }

  /**
   * Registers a serialization-only exclusion strategy.
   */
  @CanIgnoreReturnValue
  public GsonBuilder addSerializationExclusionStrategy(ExclusionStrategy strategy) {
    exclusionConfig.addExclusionStrategy(strategy, true, false);
    return this;
  }

  /**
   * Registers a deserialization-only exclusion strategy.
   */
  @CanIgnoreReturnValue
  public GsonBuilder addDeserializationExclusionStrategy(ExclusionStrategy strategy) {
    exclusionConfig.addExclusionStrategy(strategy, false, true);
    return this;
  }

  /**
   * Adds a reflection access filter.
   */
  @CanIgnoreReturnValue
  public GsonBuilder addReflectionAccessFilter(ReflectionAccessFilter filter) {
    exclusionConfig.addReflectionAccessFilter(filter);
    return this;
  }



  /**
   * Configures Gson to serialize {@code Date} objects using the given pattern.
   *
   * @param pattern the pattern; can be {@code null} to reset
   * @throws IllegalArgumentException if the pattern is invalid
   */
  @CanIgnoreReturnValue
  public GsonBuilder setDateFormat(String pattern) {
    dateConfig.setDatePattern(pattern);
    return this;
  }

  /**
   * @deprecated Prefer {@link #setDateFormat(int, int)}.
   */
  @Deprecated
  @CanIgnoreReturnValue
  public GsonBuilder setDateFormat(int dateStyle) {
    dateConfig.setDateStyle(dateStyle);
    return this;
  }

  /**
   * Configures Gson to serialize {@code Date} objects using the given date/time styles.
   */
  @CanIgnoreReturnValue
  public GsonBuilder setDateFormat(int dateStyle, int timeStyle) {
    dateConfig.setDateAndTimeStyle(dateStyle, timeStyle);
    return this;
  }


  /** Enables pretty printing. */
  @CanIgnoreReturnValue
  public GsonBuilder setPrettyPrinting() {
    outputConfig.setPrettyPrinting();
    return this;
  }

  /** Sets a custom formatting style. */
  @CanIgnoreReturnValue
  public GsonBuilder setFormattingStyle(FormattingStyle formattingStyle) {
    outputConfig.setFormattingStyle(formattingStyle);
    return this;
  }

  /** Configures Gson to serialize {@code null} fields. */
  @CanIgnoreReturnValue
  public GsonBuilder serializeNulls() {
    outputConfig.serializeNulls();
    return this;
  }

  /** Disables HTML escaping of special characters. */
  @CanIgnoreReturnValue
  public GsonBuilder disableHtmlEscaping() {
    outputConfig.disableHtmlEscaping();
    return this;
  }

  /** Makes the JSON output non-executable in JavaScript. */
  @CanIgnoreReturnValue
  public GsonBuilder generateNonExecutableJson() {
    outputConfig.generateNonExecutableJson();
    return this;
  }

  /** Allows serialization of NaN and Infinity. */
  @CanIgnoreReturnValue
  public GsonBuilder serializeSpecialFloatingPointValues() {
    outputConfig.serializeSpecialFloatingPointValues();
    return this;
  }

  /** Sets the long serialization policy. */
  @CanIgnoreReturnValue
  public GsonBuilder setLongSerializationPolicy(LongSerializationPolicy serializationPolicy) {
    outputConfig.setLongSerializationPolicy(serializationPolicy);
    return this;
  }

  /**
   * @deprecated Use {@link #setStrictness(Strictness)} with {@link Strictness#LENIENT}.
   */
  @Deprecated
  @InlineMe(
          replacement = "this.setStrictness(Strictness.LENIENT)",
          imports = "com.google.gson.Strictness")
  @CanIgnoreReturnValue
  public GsonBuilder setLenient() {
    return setStrictness(Strictness.LENIENT);
  }

  /** Sets the strictness of the JSON reader/writer. */
  @CanIgnoreReturnValue
  public GsonBuilder setStrictness(Strictness strictness) {
    outputConfig.setStrictness(strictness);
    return this;
  }

  /** Disables usage of JDK {@code sun.misc.Unsafe}. */
  @CanIgnoreReturnValue
  public GsonBuilder disableJdkUnsafe() {
    outputConfig.disableJdkUnsafe();
    return this;
  }



  /**
   * Applies a predefined {@link FieldNamingPolicy}.
   */
  @CanIgnoreReturnValue
  public GsonBuilder setFieldNamingPolicy(FieldNamingPolicy namingConvention) {
    return setFieldNamingStrategy(namingConvention);
  }

  /**
   * Applies a custom {@link FieldNamingStrategy}.
   */
  @CanIgnoreReturnValue
  public GsonBuilder setFieldNamingStrategy(FieldNamingStrategy fieldNamingStrategy) {
    this.fieldNamingPolicy = java.util.Objects.requireNonNull(fieldNamingStrategy);
    return this;
  }


  /**
   * Configures Gson to serialize {@code Map} objects with complex keys as JSON arrays.
   */
  @CanIgnoreReturnValue
  public GsonBuilder enableComplexMapKeySerialization() {
    complexMapKeySerialization = true;
    return this;
  }



  /**
   * Configures the strategy for deserializing numbers into {@link Object} fields.
   */
  @CanIgnoreReturnValue
  public GsonBuilder setObjectToNumberStrategy(ToNumberStrategy objectToNumberStrategy) {
    numberConfig.setObjectToNumberStrategy(objectToNumberStrategy);
    return this;
  }

  /**
   * Configures the strategy for deserializing numbers into {@link Number} fields.
   */
  @CanIgnoreReturnValue
  public GsonBuilder setNumberToNumberStrategy(ToNumberStrategy numberToNumberStrategy) {
    numberConfig.setNumberToNumberStrategy(numberToNumberStrategy);
    return this;
  }


  /**
   * Registers a type adapter for a specific type.
   *
   * @throws IllegalArgumentException if {@code type} is {@code Object.class} or if
   *     {@code typeAdapter} implements none of the required interfaces
   */
  @CanIgnoreReturnValue
  public GsonBuilder registerTypeAdapter(Type type, Object typeAdapter) {
    adapterRegistry.registerTypeAdapter(type, typeAdapter);
    return this;
  }

  /**
   * Registers a {@link TypeAdapterFactory}.
   */
  @CanIgnoreReturnValue
  public GsonBuilder registerTypeAdapterFactory(TypeAdapterFactory factory) {
    adapterRegistry.registerTypeAdapterFactory(factory);
    return this;
  }

  /**
   * Registers a type adapter for a type hierarchy.
   */
  @CanIgnoreReturnValue
  public GsonBuilder registerTypeHierarchyAdapter(Class<?> baseType, Object typeAdapter) {
    adapterRegistry.registerTypeHierarchyAdapter(baseType, typeAdapter);
    return this;
  }


  /**
   * Creates a {@link Gson} instance based on the current configuration.
   *
   * <p>This method is free of side-effects to this {@code GsonBuilder} instance and hence can be
   * called multiple times.
   *
   * @return a configured {@link Gson} instance
   */
  public Gson create() {
    List<TypeAdapterFactory> userFactories = adapterRegistry.getFactories();
    List<TypeAdapterFactory> userHierarchyFactories = adapterRegistry.getHierarchyFactories();

    List<TypeAdapterFactory> factories = new ArrayList<>(userFactories);
    Collections.reverse(factories);

    List<TypeAdapterFactory> hierarchyFactories = new ArrayList<>(userHierarchyFactories);
    Collections.reverse(hierarchyFactories);
    factories.addAll(hierarchyFactories);

    factories.addAll(dateConfig.buildFactories());

    return new Gson(
            exclusionConfig.getExcluder(),
            fieldNamingPolicy,
            new HashMap<>(adapterRegistry.getInstanceCreators()),
            outputConfig.isSerializeNulls(),
            complexMapKeySerialization,
            outputConfig.isGenerateNonExecutableJson(),
            outputConfig.isEscapeHtmlChars(),
            outputConfig.getFormattingStyle(),
            outputConfig.getStrictness(),
            outputConfig.isSerializeSpecialFloatingPointValues(),
            outputConfig.isUseJdkUnsafe(),
            outputConfig.getLongSerializationPolicy(),
            dateConfig.getDatePattern(),
            dateConfig.getDateStyle(),
            dateConfig.getTimeStyle(),
            new ArrayList<>(adapterRegistry.getFactories()),
            new ArrayList<>(adapterRegistry.getHierarchyFactories()),
            factories,
            numberConfig.getObjectToNumberStrategy(),
            numberConfig.getNumberToNumberStrategy(),
            exclusionConfig.getReflectionFilters());
  }
}