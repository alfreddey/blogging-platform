package org.example.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.example.models.Post;

public class PostDetailController {
    @FXML private Label lblTitle, lblMetadata;
    @FXML
    private Text txtContent;
    @FXML private FlowPane tagsContainer;
    @FXML private VBox commentsContainer;
    private DashboardController parent;
    @FXML private TextArea txtCommentInput;

    @FXML
    private void onAddComment() {
        String comment = txtCommentInput.getText();
        if (!comment.isEmpty()) {
            commentsContainer.getChildren().add(new Label("Me: " + comment));
            txtCommentInput.clear();
        }
    }

    public void setPostData(Post post, DashboardController parent) {
        this.parent = parent;
        lblTitle.setText(post.getTitle());
        lblMetadata.setText("By: " + post.getAuthorEmail() + " | " + post.getLikes() + " Likes");
        txtContent.setText(post.getContent());

        if (post.getTags() != null) {
            post.getTags().forEach(tag -> tagsContainer.getChildren().add(new Label("#" + tag)));
        }

        if (post.getComments() != null) {
            post.getComments().forEach(comment -> {
                Label commentLabel = new Label(comment.getAuthorId() + ": " + comment.getCommentText());
                commentsContainer.getChildren().add(commentLabel);
            });
        }
    }

    @FXML private void onBack() { parent.navigateToHome(); }
}

