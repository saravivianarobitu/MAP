package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V> {

    private final Map<K, V> dictionary = new HashMap<>();

    @Override
    public synchronized boolean isDefined(K key) {
        return dictionary.containsKey(key);
    }

    @Override
    public synchronized V lookup(K key) throws ADTException {
        if (!dictionary.containsKey(key)) {
            throw new ADTException("key not found");
        }

        return dictionary.get(key);
    }

    @Override
    public synchronized void put(K key, V value) {
        dictionary.put(key, value);
    }

    @Override
    public synchronized void update(K key, V value) throws ADTException {
        if (!dictionary.containsKey(key)) {
            throw new ADTException("key not found");
        }

        dictionary.put(key, value);
    }

    // A3
    @Override
    public synchronized void remove(K key) throws ADTException {
        if (!dictionary.containsKey(key)) {
            throw new ADTException("key not found");
        }

        dictionary.remove(key);
    }

    @Override
    public synchronized Map<K, V> toMap() {
        return Map.copyOf(dictionary);
    }

    // A5 - creates an independent copy of the dictionary
    @Override
    public synchronized IDictionary<K, V> copy() {
        MyDictionary<K, V> copiedDictionary = new MyDictionary<>();

        copiedDictionary.dictionary.putAll(dictionary);

        return copiedDictionary;
    }

    @Override
    public synchronized String toString() {
        return dictionary.toString();
    }
}