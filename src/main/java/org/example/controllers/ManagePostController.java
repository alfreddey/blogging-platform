package org.example.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import org.example.interfaces.services.PostService;
import org.example.models.Post;
import org.example.services.PostServiceImplRegistry;
import org.example.ui.DeletablePostWrapper;
import org.example.ui.PostCard;

import java.io.IOException;
import java.util.List;

public class ManagePostController {
    @FXML private FlowPane postsFlow;
    @FXML private Label lblHeader;
    private final PostService postService = PostServiceImplRegistry.getInstance();
    private DashboardController parentDashboard;

    public void initialize() {
        lblHeader.setText("Your Posts");
        List<Post> posts = postService.getPostsByAuthorEmail("alfred@example.com");
        renderCards(posts);
    }

    public void setParentController(DashboardController parent) {
        this.parentDashboard = parent;
    }

    private void renderCards(List<Post> list) {
        postsFlow.getChildren().clear();

        for (Post post : list) {
            PostCard card = new PostCard(post, this::showEditablePostDetail);

            DeletablePostWrapper wrappedCard = new DeletablePostWrapper(card, () -> {
                postService.deletePost(post.getId()); // Logic to delete
                renderCards(postService.getPostsByAuthorEmail("young@gmail.com")); // Refresh
                System.out.println("Delete post with ID: " + post.getId());
            });

            postsFlow.getChildren().add(wrappedCard);
        }
    }

    private void showEditablePostDetail(Post post) {
        postsFlow.getChildren().clear();

        lblHeader.setText("Editing: " + post.getTitle());

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/editable_post.fxml"));
            Node detailNode = loader.load();

            EditablePostController controller = loader.getController();
            controller.setPostData(post, this);

            postsFlow.getChildren().add(detailNode);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void navigateToManagePost() {
        initialize();
    }
}
