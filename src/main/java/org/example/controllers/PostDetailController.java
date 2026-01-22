package org.example.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.example.dao.MongoDBCommentDAO;
import org.example.dao.MongoDBUserDAO;
import org.example.interfaces.services.CommentService;
import org.example.interfaces.services.UserService;
import org.example.models.Post;
import org.example.services.CommentServiceImpl;
import org.example.services.PostServiceImplRegistry;
import org.example.services.UserServiceImpl;

public class PostDetailController {
    @FXML private Label lblTitle, lblMetadata;
    @FXML
    private Text txtContent;
    @FXML private FlowPane tagsContainer;
    @FXML private VBox commentsContainer;
    private DashboardController parent;
    @FXML private TextArea txtCommentInput;
    private Post currentPost;
    private String currentUserEmail;
    private final CommentService commentService = new CommentServiceImpl(new MongoDBCommentDAO());
    private final UserService userService = new UserServiceImpl(new MongoDBUserDAO());


    @FXML
    private void onAddComment() {
        String comment = txtCommentInput.getText();

        if (!comment.isEmpty()) {
            var user = userService.getUserByEmail(currentUserEmail);
            commentService.addCommentToPost(currentPost.getId(), user.getId(), comment);
            commentsContainer.getChildren().add(new Label(currentUserEmail + ": " + comment));
            txtCommentInput.clear();
        }
    }

    public void setPostData(Post post, DashboardController parent) {
        this.currentPost = post;
        this.currentUserEmail = post.getAuthorEmail();
        this.parent = parent;
        lblTitle.setText(post.getTitle());
        lblMetadata.setText("By: " + post.getAuthorEmail() + " | " + post.getLikes() + " Likes");
        txtContent.setText(post.getContent());

        if (post.getTags() != null) {
            post.getTags().forEach(tag -> tagsContainer.getChildren().add(new Label("#" + tag)));
        }

        if (post.getComments() != null) {
            post.getComments().forEach(comment -> {
//                Label commentLabel = new Label(comment.getAuthorId() + ": " + comment.getCommentText());
                Label commentLabel = new Label(currentUserEmail + ": " + comment.getCommentText());
                commentsContainer.getChildren().add(commentLabel);
            });
        }
    }

    @FXML private void onBack() { parent.navigateToHome(); }
}

