package org.example.services;

import org.example.interfaces.Cache;
import org.example.interfaces.dao.CommentDAO;
import org.example.interfaces.services.CommentService;
import org.example.interfaces.services.PostService;
import org.example.models.Comment;
import org.example.models.Post;

public class CommentServiceImpl implements CommentService {
    private final PostService postService = PostServiceImplRegistry.getInstance();
    private final CommentDAO commentDAO;

    public CommentServiceImpl(CommentDAO commentDAO) {
        this.commentDAO = commentDAO;
    }

    @Override
    public void addCommentToPost(String postId, String commenterId, String commentText) {
        Comment comment = new Comment(commentText, commenterId);

        postService.getPostById(postId)
                .getComments()
                .add(comment);

        commentDAO.insert(postId, comment);
    }
}
