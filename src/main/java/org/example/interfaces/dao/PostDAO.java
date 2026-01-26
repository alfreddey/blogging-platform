package org.example.interfaces.dao;

import org.example.models.Post;

import java.util.List;

public interface PostDAO {
    void insert(Post post);
    List<Post> getAll(int limit);
    List<Post> getByAuthorEmail(String authorEmail);
    Post getById(String postId);
    void update(String postId, String newTitle, String newContent);
    void delete(String postId);
    List<Post> search(String searchTerm);
}
