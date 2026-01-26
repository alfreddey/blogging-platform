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

//    @FXML
//    public void onSearchClick() {
//        String query = txtSearch.getText().toLowerCase();
//
//        if (query.isBlank()) {
//            lblHeader.setText("Featured");
//            renderCards(postService.getAllPosts());
//            return;
//        }
//
//        lblHeader.setText("Results");
//
//        renderCards(postService.searchPosts(query));
//    }

    @FXML
    public void onSearchClick() {
        String rawInput = txtSearch.getText();

        // 1. Handle Null or empty/blank inputs (Trimming is key)
        if (rawInput == null || rawInput.isBlank()) {
            resetView();
            return;
        }

        String query = rawInput.strip().toLowerCase();

        // 2. Prevent short/spammy queries (Optional but recommended)
        if (query.length() < 2) {
            lblHeader.setText("Search term too short...");
            return;
        }

        // 3. Execute Search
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