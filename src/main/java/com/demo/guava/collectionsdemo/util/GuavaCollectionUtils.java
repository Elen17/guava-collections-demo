package com.demo.guava.collectionsdemo.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.experimental.UtilityClass;

import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Map;

@UtilityClass
public class GuavaCollectionUtils {

    private static final ObjectMapper jacksonMapper = new ObjectMapper()
            .registerModule(new com.fasterxml.jackson.datatype.guava.GuavaModule());

    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    // ========== Jackson Serialization ==========

    /**
     * Serialize Guava collection to JSON using Jackson
     */
    public static <T> String toJsonJackson(T object) {
        try {
            return jacksonMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize with Jackson", e);
        }
    }

    /**
     * Deserialize JSON to Guava collection using Jackson
     */
    public static <T> T fromJsonJackson(String json, Class<T> clazz) {
        try {
            return jacksonMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize with Jackson", e);
        }
    }

    // ========== Gson Serialization ==========

    /**
     * Serialize Guava collection to JSON using Gson
     */
    public static <T> String toJsonGson(T object) {
        return gson.toJson(object);
    }

    /**
     * Deserialize JSON to Guava collection using Gson
     */
    public static <T> T fromJsonGson(String json, Type type) {
        return gson.fromJson(json, type);
    }

    // ========== Collection Transformations ==========

    /**
     * Convert Map to ImmutableMap
     */
    public static <K, V> ImmutableMap<K, V> toImmutableMap(Map<K, V> map) {
        return ImmutableMap.copyOf(map);
    }

    /**
     * Convert Collection to ImmutableList
     */
    public static <T> ImmutableList<T> toImmutableList(Collection<T> collection) {
        return ImmutableList.copyOf(collection);
    }

    /**
     * Convert Collection to ImmutableSet
     */
    public static <T> ImmutableSet<T> toImmutableSet(Collection<T> collection) {
        return ImmutableSet.copyOf(collection);
    }

    /**
     * Create Multimap from Map of Collections
     */
    public static <K, V> Multimap<K, V> toMultimap(Map<K, ? extends Collection<V>> map) {
        Multimap<K, V> multimap = HashMultimap.create();
        map.forEach(multimap::putAll);
        return multimap;
    }

    /**
     * Create BiMap from two collections (must be same size)
     */
    public static <K, V> BiMap<K, V> createBiMap(Collection<K> keys, Collection<V> values) {
        if (keys.size() != values.size()) {
            throw new IllegalArgumentException("Keys and values must have same size");
        }

        BiMap<K, V> biMap = HashBiMap.create();
        var keyIterator = keys.iterator();
        var valueIterator = values.iterator();

        while (keyIterator.hasNext()) {
            biMap.put(keyIterator.next(), valueIterator.next());
        }

        return biMap;
    }
}

