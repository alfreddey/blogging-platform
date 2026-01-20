package org.example.services;

import org.example.interfaces.services.CommentService;

public class CommentServiceImpl implements CommentService {
    @Override
    public void addCommentToPost(String postId, String commenterEmail, String commentText) {
        // Implementation goes here
    }

    @Override
    public void updateComment(String postId, String commentId, String newText) {
        // Implementation goes here
    }

    @Override
    public void deleteComment(String postId, String commentId) {
        // Implementation goes here
    }
}
