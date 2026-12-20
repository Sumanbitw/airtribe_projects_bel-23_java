package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.MedicalEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/**
 * Generic in-memory store using both {@link ArrayList} and {@link HashMap}.
 *
 * @param <T> entity type stored by id
 */
public class DataStore<T extends MedicalEntity> implements Iterable<T> {

    private final ArrayList<T> items;
    private final HashMap<String, T> byId;

    public DataStore() {
        this.items = new ArrayList<>();
        this.byId = new HashMap<>();
    }

    public synchronized void add(T item) {
        items.add(item);
        byId.put(item.getId(), item);
    }

    public synchronized T getById(String id) {
        return byId.get(id);
    }

    public synchronized boolean contains(String id) {
        return byId.containsKey(id);
    }

    public synchronized void update(T item) {
        T existing = byId.get(item.getId());
        if (existing != null) {
            int index = items.indexOf(existing);
            if (index >= 0) {
                items.set(index, item);
            }
            byId.put(item.getId(), item);
        }
    }

    public synchronized boolean remove(String id) {
        T existing = byId.remove(id);
        if (existing == null) {
            return false;
        }
        items.remove(existing);
        return true;
    }

    public synchronized ArrayList<T> getAll() {
        return new ArrayList<>(items);
    }

    public synchronized int size() {
        return items.size();
    }

    public synchronized void clear() {
        items.clear();
        byId.clear();
    }

    public synchronized HashMap<String, T> asMap() {
        return new HashMap<>(byId);
    }

    @Override
    public synchronized Iterator<T> iterator() {
        return new ArrayList<>(items).iterator();
    }

    public List<T> asList() {
        return getAll();
    }
}
