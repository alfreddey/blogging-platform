package org.example.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import org.example.cache.MapBasedPostCache;
import org.example.dao.MongoDBPostDAO;
import org.example.dao.MongoDBUserDAO;
import org.example.models.Post;
import org.example.interfaces.services.PostService;
//import org.example.services.PostServiceImpl;
import org.example.services.PostServiceImplRegistry;

import java.util.List;

public class CreatePostController {

    @FXML
    private TextField txtTitle;

    @FXML
    private TextArea txtContent;

    @FXML
    private TextField txtTags;

    @FXML
    private Button btnSubmit;

    @FXML
    private Button btnCancel;

    private DashboardController parent;
//    private final PostService postService = new PostServiceImpl(new MongoDBPostDAO(new MongoDBUserDAO()), new MapBasedPostCache());
    private final PostService postService = PostServiceImplRegistry.getInstance();

    public void setParentController(DashboardController parent) {
        this.parent = parent;
    }

    @FXML
    public void initialize() {
        btnSubmit.setOnAction(e -> onSubmit());
        btnCancel.setOnAction(e -> onCancel());
    }

    private void onSubmit() {
        String title = txtTitle.getText();
        String content = txtContent.getText();
        String tagsRaw = txtTags.getText();
        Post post = new Post();

        post.setCreatedAt(String.valueOf(System.currentTimeMillis()));
        post.setTitle(title);
        post.setContent(content);
        post.setAuthorEmail("young@gmail.com");
        post.setLikes(0);

        if (tagsRaw != null && !tagsRaw.isBlank()) {
            var tags = List.of(tagsRaw.split("\\s*,\\s*"));
            post.setTags(tags);
        }

        postService.createPost(post);

        if (parent != null) parent.navigateToHome();
    }

    private void onCancel() {
        if (parent != null) parent.navigateToHome();
    }
}
