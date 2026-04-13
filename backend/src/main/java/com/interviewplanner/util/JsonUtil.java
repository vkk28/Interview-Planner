package com.interviewplanner.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;

/**
 * Thin wrapper around Jackson ObjectMapper.
 * A single shared instance is used throughout the application (thread-safe).
 */
public class JsonUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT); // pretty-print responses

    private JsonUtil() {}

    /**
     * Deserialize JSON string → Java object.
     *
     * @param json  raw JSON string
     * @param clazz target class
     * @return populated instance
     */
    public static <T> T fromJson(String json, Class<T> clazz) throws IOException {
        return MAPPER.readValue(json, clazz);
    }

    /**
     * Serialize a Java object → JSON string.
     *
     * @param obj object to serialize
     * @return JSON string
     */
    public static String toJson(Object obj) throws IOException {
        return MAPPER.writeValueAsString(obj);
    }
}
