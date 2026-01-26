package org.example.interfaces;

import java.util.List;

public interface PostCache<T> {
    void put(T item);
    T getById(String id);
    List<T> getByAuthorEmail(String authorEmail);
    List<T> getAll();
    void remove(String id);
    void clear();
}

