package org.example.interfaces.dao;

import org.example.models.Comment;

public interface CommentDAO {
    void insert(String postId, Comment comment);
}
