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

import com.google.gson.internal.bind.TreeTypeAdapter;
import com.google.gson.internal.bind.TypeAdapters;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Encapsulates registration of custom {@link TypeAdapter}s, {@link TypeAdapterFactory}s,
 * {@link JsonSerializer}s, {@link JsonDeserializer}s, and {@link InstanceCreator}s.
 *
 * <p>Extracted from {@link GsonBuilder} to reduce its responsibilities (God Class refactoring).
 * Handles:
 * <ul>
 *   <li>Per-type adapter registration ({@link #registerTypeAdapter})</li>
 *   <li>Type hierarchy adapter registration ({@link #registerTypeHierarchyAdapter})</li>
 *   <li>Raw {@link TypeAdapterFactory} registration</li>
 *   <li>{@link InstanceCreator} registration</li>
 * </ul>
 */
final class TypeAdapterRegistry {

    /** Adapters registered for exact types, in registration order. */
    private final List<TypeAdapterFactory> factories = new ArrayList<>();

    /**
     * Adapters registered for type hierarchies. These come AFTER {@link #factories} for backwards
     * compatibility with the original {@code GsonBuilder}.
     */
    private final List<TypeAdapterFactory> hierarchyFactories = new ArrayList<>();

    /** Instance creators keyed by exact type. */
    private final Map<Type, InstanceCreator<?>> instanceCreators = new HashMap<>();

    TypeAdapterRegistry() {}

    /** Copy constructor used by {@link GsonBuilder#GsonBuilder(Gson)}. */
    TypeAdapterRegistry(Gson gson) {
        this.factories.addAll(gson.builderFactories);
        this.hierarchyFactories.addAll(gson.builderHierarchyFactories);
        this.instanceCreators.putAll(gson.instanceCreators);
    }


    /**
     * Registers a type adapter, serializer, deserializer, or instance creator for {@code type}.
     *
     * <p>Mirrors {@link GsonBuilder#registerTypeAdapter(Type, Object)}.
     *
     * @throws IllegalArgumentException if {@code typeAdapter} implements none of the supported
     *     interfaces, or if {@code type} is {@code Object.class} (non-overridable).
     */
    TypeAdapterRegistry registerTypeAdapter(Type type, Object typeAdapter) {
        Objects.requireNonNull(type);
        Objects.requireNonNull(typeAdapter);

        if (!(typeAdapter instanceof JsonSerializer<?>
                || typeAdapter instanceof JsonDeserializer<?>
                || typeAdapter instanceof InstanceCreator<?>
                || typeAdapter instanceof TypeAdapter<?>)) {
            throw new IllegalArgumentException(
                    "Class "
                            + typeAdapter.getClass().getName()
                            + " does not implement any supported type adapter class or interface");
        }

        if (type == Object.class) {
            throw new IllegalArgumentException("Cannot override built-in adapter for " + type);
        }

        if (typeAdapter instanceof InstanceCreator<?>) {
            instanceCreators.put(type, (InstanceCreator<?>) typeAdapter);
        }
        if (typeAdapter instanceof JsonSerializer<?> || typeAdapter instanceof JsonDeserializer<?>) {
            TypeToken<?> typeToken = TypeToken.get(type);
            factories.add(TreeTypeAdapter.newFactoryWithMatchRawType(typeToken, typeAdapter));
        }
        if (typeAdapter instanceof TypeAdapter<?>) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            TypeAdapterFactory factory =
                    TypeAdapters.newFactory(TypeToken.get(type), (TypeAdapter) typeAdapter);
            factories.add(factory);
        }
        return this;
    }


    /**
     * Registers a {@link TypeAdapterFactory}.
     *
     * @see GsonBuilder#registerTypeAdapterFactory(TypeAdapterFactory)
     */
    TypeAdapterRegistry registerTypeAdapterFactory(TypeAdapterFactory factory) {
        Objects.requireNonNull(factory);
        factories.add(factory);
        return this;
    }


    /**
     * Registers an adapter for {@code baseType} and all its subtypes.
     *
     * @see GsonBuilder#registerTypeHierarchyAdapter(Class, Object)
     */
    TypeAdapterRegistry registerTypeHierarchyAdapter(Class<?> baseType, Object typeAdapter) {
        Objects.requireNonNull(baseType);
        Objects.requireNonNull(typeAdapter);

        if (!(typeAdapter instanceof JsonSerializer<?>
                || typeAdapter instanceof JsonDeserializer<?>
                || typeAdapter instanceof TypeAdapter<?>)) {
            throw new IllegalArgumentException(
                    "Class "
                            + typeAdapter.getClass().getName()
                            + " does not implement any supported type adapter class or interface");
        }

        if (typeAdapter instanceof JsonDeserializer || typeAdapter instanceof JsonSerializer) {
            hierarchyFactories.add(TreeTypeAdapter.newTypeHierarchyFactory(baseType, typeAdapter));
        }
        if (typeAdapter instanceof TypeAdapter<?>) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            TypeAdapterFactory factory =
                    TypeAdapters.newTypeHierarchyFactory(baseType, (TypeAdapter) typeAdapter);
            factories.add(factory);
        }
        return this;
    }


    /**
     * Returns an unmodifiable snapshot of the registered per-type factories, in registration order.
     */
    List<TypeAdapterFactory> getFactories() {
        return new ArrayList<>(factories);
    }

    /**
     * Returns an unmodifiable snapshot of the registered hierarchy factories, in registration order.
     */
    List<TypeAdapterFactory> getHierarchyFactories() {
        return new ArrayList<>(hierarchyFactories);
    }

    /**
     * Returns an unmodifiable snapshot of the registered instance creators.
     */
    Map<Type, InstanceCreator<?>> getInstanceCreators() {
        return new HashMap<>(instanceCreators);
    }
}