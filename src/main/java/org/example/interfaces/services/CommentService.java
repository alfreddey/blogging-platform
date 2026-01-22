package org.example.interfaces.services;

public interface CommentService {
    void addCommentToPost(String postId, String commenterEmail, String commentText);
}
