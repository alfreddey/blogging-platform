package org.example.models;

public class Comment {
    private String id;
    private String commenterEmail;
    private String commentText;
    private String authorId;

    public Comment(String commentText, String commenterEmail) {
        this.commentText = commentText;
        this.commenterEmail = commenterEmail;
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
