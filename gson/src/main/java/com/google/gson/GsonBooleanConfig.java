package com.google.gson;


final class GsonBooleanConfig {
    final boolean serializeNulls;
    final boolean complexMapKeySerialization;
    final boolean generateNonExecutableJson;
    final boolean htmlSafe;
    final boolean serializeSpecialFloatingPointValues;
    final boolean useJdkUnsafe;

    GsonBooleanConfig(
            boolean serializeNulls,
            boolean complexMapKeySerialization,
            boolean generateNonExecutableJson,
            boolean htmlSafe,
            boolean serializeSpecialFloatingPointValues,
            boolean useJdkUnsafe) {
        this.serializeNulls = serializeNulls;
        this.complexMapKeySerialization = complexMapKeySerialization;
        this.generateNonExecutableJson = generateNonExecutableJson;
        this.htmlSafe = htmlSafe;
        this.serializeSpecialFloatingPointValues = serializeSpecialFloatingPointValues;
        this.useJdkUnsafe = useJdkUnsafe;
    }
}