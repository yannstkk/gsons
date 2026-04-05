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
 * Encapsulates all JSON output formatting and serialization behaviour configuration.
 *
 * <p>Extracted from {@link GsonBuilder} to reduce its responsibilities (God Class refactoring).
 * Handles:
 * <ul>
 *   <li>Pretty printing / formatting style</li>
 *   <li>HTML escaping</li>
 *   <li>Null serialization</li>
 *   <li>Special floating-point values (NaN, Infinity)</li>
 *   <li>Non-executable JSON prefix</li>
 *   <li>Long serialization policy</li>
 *   <li>Strictness of the JSON writer/reader</li>
 *   <li>JDK Unsafe usage</li>
 * </ul>
 */
final class OutputFormattingConfiguration {

    private boolean serializeNulls = Gson.DEFAULT_SERIALIZE_NULLS;
    private boolean escapeHtmlChars = Gson.DEFAULT_ESCAPE_HTML;
    private FormattingStyle formattingStyle = Gson.DEFAULT_FORMATTING_STYLE;
    private boolean generateNonExecutableJson = Gson.DEFAULT_JSON_NON_EXECUTABLE;
    private boolean serializeSpecialFloatingPointValues = Gson.DEFAULT_SPECIALIZE_FLOAT_VALUES;
    private LongSerializationPolicy longSerializationPolicy = LongSerializationPolicy.DEFAULT;
    private Strictness strictness = Gson.DEFAULT_STRICTNESS;
    private boolean useJdkUnsafe = Gson.DEFAULT_USE_JDK_UNSAFE;

    OutputFormattingConfiguration() {}

    /** Copy constructor used by {@link GsonBuilder#GsonBuilder(Gson)}. */
    OutputFormattingConfiguration(Gson gson) {
        this.serializeNulls = gson.serializeNulls;
        this.escapeHtmlChars = gson.htmlSafe;
        this.formattingStyle = gson.formattingStyle;
        this.generateNonExecutableJson = gson.generateNonExecutableJson;
        this.serializeSpecialFloatingPointValues = gson.serializeSpecialFloatingPointValues;
        this.longSerializationPolicy = gson.longSerializationPolicy;
        this.strictness = gson.strictness;
        this.useJdkUnsafe = gson.useJdkUnsafe;
    }



    /**
     * Configures Gson to serialize {@code null} fields.
     *
     * @see GsonBuilder#serializeNulls()
     */
    OutputFormattingConfiguration serializeNulls() {
        this.serializeNulls = true;
        return this;
    }



    /**
     * Disables HTML escaping of characters such as {@code <}, {@code >}, {@code &}.
     *
     * @see GsonBuilder#disableHtmlEscaping()
     */
    OutputFormattingConfiguration disableHtmlEscaping() {
        this.escapeHtmlChars = false;
        return this;
    }



    /**
     * Enables pretty printing with the default {@link FormattingStyle#PRETTY} style.
     *
     * @see GsonBuilder#setPrettyPrinting()
     */
    OutputFormattingConfiguration setPrettyPrinting() {
        return setFormattingStyle(FormattingStyle.PRETTY);
    }

    /**
     * Sets a custom {@link FormattingStyle}.
     *
     * @see GsonBuilder#setFormattingStyle(FormattingStyle)
     */
    OutputFormattingConfiguration setFormattingStyle(FormattingStyle formattingStyle) {
        this.formattingStyle = Objects.requireNonNull(formattingStyle);
        return this;
    }


    /**
     * Configures Gson to prefix JSON output with a non-executable token.
     *
     * @see GsonBuilder#generateNonExecutableJson()
     */
    OutputFormattingConfiguration generateNonExecutableJson() {
        this.generateNonExecutableJson = true;
        return this;
    }


    /**
     * Allows serialization of NaN and Infinity values.
     *
     * @see GsonBuilder#serializeSpecialFloatingPointValues()
     */
    OutputFormattingConfiguration serializeSpecialFloatingPointValues() {
        this.serializeSpecialFloatingPointValues = true;
        return this;
    }


    /**
     * Sets the serialization policy for {@code long} / {@code Long} values.
     *
     * @see GsonBuilder#setLongSerializationPolicy(LongSerializationPolicy)
     */
    OutputFormattingConfiguration setLongSerializationPolicy(
            LongSerializationPolicy serializationPolicy) {
        this.longSerializationPolicy = Objects.requireNonNull(serializationPolicy);
        return this;
    }



    /**
     * Sets the strictness of the JSON reader/writer produced by this configuration.
     *
     * @see GsonBuilder#setStrictness(Strictness)
     */
    OutputFormattingConfiguration setStrictness(Strictness strictness) {
        this.strictness = Objects.requireNonNull(strictness);
        return this;
    }



    /**
     * Disables usage of {@code sun.misc.Unsafe} for object construction.
     *
     * @see GsonBuilder#disableJdkUnsafe()
     */
    OutputFormattingConfiguration disableJdkUnsafe() {
        this.useJdkUnsafe = false;
        return this;
    }


    boolean isSerializeNulls() {
        return serializeNulls;
    }

    boolean isEscapeHtmlChars() {
        return escapeHtmlChars;
    }

    FormattingStyle getFormattingStyle() {
        return formattingStyle;
    }

    boolean isGenerateNonExecutableJson() {
        return generateNonExecutableJson;
    }

    boolean isSerializeSpecialFloatingPointValues() {
        return serializeSpecialFloatingPointValues;
    }

    LongSerializationPolicy getLongSerializationPolicy() {
        return longSerializationPolicy;
    }

    Strictness getStrictness() {
        return strictness;
    }

    boolean isUseJdkUnsafe() {
        return useJdkUnsafe;
    }
}