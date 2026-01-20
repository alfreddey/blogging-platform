package org.example.interfaces.services;

public interface CommentService {
    void addCommentToPost(String postId, String commenterEmail, String commentText);
    void updateComment(String postId, String commentId, String newText);
    void deleteComment(String postId, String commentId);
}
