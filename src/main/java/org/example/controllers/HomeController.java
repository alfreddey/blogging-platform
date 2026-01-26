package org.example.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import org.example.interfaces.services.PostService;
import org.example.models.Post;
import org.example.services.PostServiceImplRegistry;
import org.example.ui.PostCard;

import java.util.List;

public class HomeController {
    @FXML private FlowPane cardsFlow;
    @FXML private TextField txtSearch;
    @FXML private Label lblHeader;

    private ObservableList<Post> masterData = FXCollections.observableArrayList();
    private FilteredList<Post> filteredData;

    private DashboardController parentDashboard;

    private final PostService postService = PostServiceImplRegistry.getInstance();

    public void setParentController(DashboardController parent) {
        this.parentDashboard = parent;
    }

    @FXML
    public void onSearchClick() {
        String rawInput = txtSearch.getText();

        if (rawInput == null || rawInput.isBlank()) {
            resetView();
            return;
        }

        String query = rawInput.strip().toLowerCase();

        if (query.length() < 2) {
            lblHeader.setText("Search term too short...");
            return;
        }

        lblHeader.setText("Results for: \"" + query + "\"");
        List<Post> results = postService.searchPosts(query);

        if (results.isEmpty()) {
            lblHeader.setText("No results found for \"" + query + "\"");
        }

        renderCards(results);
    }

    private void resetView() {
        lblHeader.setText("Featured");
        renderCards(postService.getAllPosts());
    }

    public void setPosts(List<Post> posts) {
        lblHeader.setText("Featured"); // Reset text
        txtSearch.clear();
        masterData.setAll(posts);
        filteredData = new FilteredList<>(masterData, p -> true);
        renderCards(posts);
    }

    private void loadAllPosts() {
        renderCards(postService.getAllPosts());
    }

    private void renderCards(List<Post> list) {
        cardsFlow.getChildren().clear();

        for (Post post : list) {
            PostCard card = new PostCard(post, p -> {
                if (parentDashboard != null) {
                    parentDashboard.showPostDetail(p);
                }
            });

            cardsFlow.getChildren().add(card);
        }
    }

}