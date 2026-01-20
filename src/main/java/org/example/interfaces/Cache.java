package org.example.interfaces;

import java.util.List;

public interface Cache<T> {
    void put(T item);
    T getById(String id);
    List<T> getAll();
    void remove(String id);
    void clear();
}

