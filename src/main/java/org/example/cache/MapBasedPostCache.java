package org.example.cache;

import org.example.interfaces.PostCache;
import org.example.models.Post;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MapBasedPostCache implements PostCache<Post> {
    private final Map<String, Post> postMap = new ConcurrentHashMap<>();

    @Override
    public void put(Post post) {
        postMap.put(post.getId(), post);
    }

    @Override
    public Post getById(String id) {
        return postMap.get(id);
    }

    public List<Post> getByAuthorEmail(String authorEmail) {
        List<Post> result = new ArrayList<>();

        if (authorEmail == null) {
            return result;
        }

        for (Post post : postMap.values()) {
            if (Objects.equals(post.getAuthorEmail(), authorEmail)) {
                result.add(post);
            }
        }

        return result;
    }

    @Override
    public List<Post> getAll() {
        return new ArrayList<>(postMap.values());
    }

    @Override
    public void remove(String id) {
        Post removed = postMap.remove(id);
    }

    @Override
    public void clear() {
        postMap.clear();
    }
}
