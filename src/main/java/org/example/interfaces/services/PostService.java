package org.example.interfaces.services;

import org.example.models.Post;

import java.util.List;

public interface PostService {
    List<Post> getAllPosts(int limit);
    List<Post> getAllPosts();
    Post getPostById(String postId);
    void updatePost(String postId, String newTitle, String newContent);
    void deletePost(String postId);
    void createPost(Post post);
    List<Post> searchPosts(String text);
}

