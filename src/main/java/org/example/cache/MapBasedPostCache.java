package org.example.cache;

import org.example.interfaces.Cache;
import org.example.models.Post;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MapBasedPostCache implements Cache<Post> {

    private final Map<String, Post> postMap = new ConcurrentHashMap<>();
    private final List<Post> postList = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void put(Post post) {
        postMap.put(post.getCreatedAt(), post);
        postList.add(post);
    }

    @Override
    public Post getById(String id) {
        return postMap.get(id);
    }

    @Override
    public List<Post> getAll() {
        return new ArrayList<>(postList);
    }

    @Override
    public void remove(String id) {
        Post removed = postMap.remove(id);
        if (removed != null) {
            postList.remove(removed);
        }
    }

    @Override
    public void clear() {
        postMap.clear();
        postList.clear();
    }
}
