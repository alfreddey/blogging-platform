package org.example.models;

public class Comment {
    private String id;
    private String commenterEmail;
    private String commentText;
    private String authorId;

    public Comment(String commentText, String authorId) {
        this.commentText = commentText;
        this.authorId = authorId;
    }

    public Comment() {}

    public String getCommenterEmail() {
        return commenterEmail;
    }

    public String getCommentText() {
        return commentText;
    }

    public String getAuthorId() {
        return authorId;
    }
}
