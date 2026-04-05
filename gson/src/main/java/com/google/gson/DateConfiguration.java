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

import com.google.gson.internal.bind.DefaultDateTypeAdapter;
import com.google.gson.internal.sql.SqlTypesSupport;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Encapsulates all date/time serialization configuration for Gson.
 *
 * <p>Extracted from {@link GsonBuilder} to reduce its responsibilities (God Class refactoring).
 * Handles:
 * <ul>
 *   <li>Custom date pattern ({@link SimpleDateFormat})</li>
 *   <li>Date/time style constants ({@link DateFormat})</li>
 *   <li>Building the corresponding {@link TypeAdapterFactory} instances</li>
 * </ul>
 */
final class DateConfiguration {

    static final String DEFAULT_DATE_PATTERN = null;
    static final int DEFAULT_DATE_STYLE = DateFormat.DEFAULT;
    static final int DEFAULT_TIME_STYLE = DateFormat.DEFAULT;

    private String datePattern = DEFAULT_DATE_PATTERN;
    private int dateStyle = DEFAULT_DATE_STYLE;
    private int timeStyle = DEFAULT_TIME_STYLE;

    DateConfiguration() {}

    /** Copy constructor used by {@link GsonBuilder#GsonBuilder(Gson)}. */
    DateConfiguration(Gson gson) {
        this.datePattern = gson.datePattern;
        this.dateStyle = gson.dateStyle;
        this.timeStyle = gson.timeStyle;
    }



    /**
     * Sets a custom {@link SimpleDateFormat} pattern for date serialization/deserialization.
     *
     * @param pattern the pattern, or {@code null} to reset to the default
     * @throws IllegalArgumentException if the pattern is not valid
     * @see GsonBuilder#setDateFormat(String)
     */
    DateConfiguration setDatePattern(String pattern) {
        if (pattern != null) {
            try {
                new SimpleDateFormat(pattern);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "The date pattern '" + pattern + "' is not valid", e);
            }
        }
        this.datePattern = pattern;
        return this;
    }


    /**
     * Sets the date style used when no custom pattern is provided.
     *
     * @see GsonBuilder#setDateFormat(int, int)
     */
    DateConfiguration setDateStyle(int dateStyle) {
        this.dateStyle = checkStyle(dateStyle);
        this.datePattern = null;
        return this;
    }

    /**
     * Sets both date and time styles used when no custom pattern is provided.
     *
     * @see GsonBuilder#setDateFormat(int, int)
     */
    DateConfiguration setDateAndTimeStyle(int dateStyle, int timeStyle) {
        this.dateStyle = checkStyle(dateStyle);
        this.timeStyle = checkStyle(timeStyle);
        this.datePattern = null;
        return this;
    }



    /**
     * Builds and returns the list of {@link TypeAdapterFactory} instances for date types.
     * Returns an empty list if no custom date format has been configured.
     *
     * <p>This method replaces the private static {@code addTypeAdaptersForDate} in
     * {@code GsonBuilder}.
     */
    List<TypeAdapterFactory> buildFactories() {
        List<TypeAdapterFactory> factories = new ArrayList<>();

        if (datePattern != null && !datePattern.trim().isEmpty()) {
            factories.add(
                    DefaultDateTypeAdapter.DateType.DATE.createAdapterFactory(datePattern));

            if (SqlTypesSupport.SUPPORTS_SQL_TYPES) {
                factories.add(
                        SqlTypesSupport.TIMESTAMP_DATE_TYPE.createAdapterFactory(datePattern));
                factories.add(
                        SqlTypesSupport.DATE_DATE_TYPE.createAdapterFactory(datePattern));
            }

        } else if (dateStyle != DateFormat.DEFAULT || timeStyle != DateFormat.DEFAULT) {
            factories.add(
                    DefaultDateTypeAdapter.DateType.DATE.createAdapterFactory(dateStyle, timeStyle));

            if (SqlTypesSupport.SUPPORTS_SQL_TYPES) {
                factories.add(
                        SqlTypesSupport.TIMESTAMP_DATE_TYPE.createAdapterFactory(dateStyle, timeStyle));
                factories.add(
                        SqlTypesSupport.DATE_DATE_TYPE.createAdapterFactory(dateStyle, timeStyle));
            }
        }

        return factories;
    }



    String getDatePattern() {
        return datePattern;
    }

    int getDateStyle() {
        return dateStyle;
    }

    int getTimeStyle() {
        return timeStyle;
    }



    private static int checkStyle(int style) {
        if (style < 0 || style > 3) {
            throw new IllegalArgumentException("Invalid style: " + style);
        }
        return style;
    }
}