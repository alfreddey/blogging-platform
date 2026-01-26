package org.example.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import org.example.interfaces.services.PostService;
import org.example.models.Post;
import org.example.services.PostServiceImplRegistry;

import java.util.List;

public class EditablePostController {
    @FXML private TextField txtTitle, txtTags;
    @FXML private TextArea txtContent;
    private ManagePostController parent;
    private final PostService postService = PostServiceImplRegistry.getInstance();
    private Post currentPost;

    public void setPostData(Post post, ManagePostController parent) {
        txtContent.setText(post.getContent());
        txtTitle.setText(post.getTitle());
        txtTags.setText(String.join(",", post.getTags()));

        this.parent = parent;
        this.currentPost = post;
    }

    @FXML
    private void onBack() {
        if (parent != null) parent.navigateToManagePost();
    }

    @FXML
    private void onUpdate() {
        String title = txtTitle.getText();
        String content = txtContent.getText();
        String tagsRaw = txtTags.getText();

        currentPost.setCreatedAt(String.valueOf(System.currentTimeMillis()));
        currentPost.setTitle(title);
        currentPost.setContent(content);
        currentPost.setAuthorEmail("young@gmail.com");
        currentPost.setLikes(0);

        if (tagsRaw != null && !tagsRaw.isBlank()) {
            var tags = List.of(tagsRaw.split("\\s*,\\s*"));
            currentPost.setTags(tags);
        }

        postService.updatePost(currentPost.getId(), currentPost.getTitle(), currentPost.getContent());

        if (parent != null) parent.navigateToManagePost();
    }

    @FXML
    private void onCancel() {
        if (parent != null) parent.navigateToManagePost();
    }
}
