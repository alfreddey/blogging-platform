package org.example.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.example.cache.MapBasedPostCache;
import org.example.dao.MongoDBPostDAO;
import org.example.dao.MongoDBUserDAO;
import org.example.interfaces.services.PostService;
import org.example.models.Post;
//import org.example.services.PostServiceImpl;
import org.example.services.PostServiceImplRegistry;

import java.util.List;

public class HomeController {
    @FXML private FlowPane cardsFlow;
    @FXML private TextField txtSearch;
    @FXML private Label lblHeader;

    private ObservableList<Post> masterData = FXCollections.observableArrayList();
    private FilteredList<Post> filteredData;

    private DashboardController parentDashboard;

//    private final PostService postService = new PostServiceImpl(new MongoDBPostDAO(new MongoDBUserDAO()), new MapBasedPostCache());
    private final PostService postService = PostServiceImplRegistry.getInstance();
    public void setParentController(DashboardController parent) {
        this.parentDashboard = parent;
    }

    @FXML
    public void onSearchClick() {
        String query = txtSearch.getText().toLowerCase();

        if (query.isBlank()) {
            lblHeader.setText("Featured");
            renderCards(postService.getAllPosts());
            return;
        }

        filteredData.setPredicate(post -> {
                lblHeader.setText("Search Results");
                return post.getTitle().toLowerCase().contains(query) ||
                        post.getContent().toLowerCase().contains(query);
        });

        renderCards(filteredData);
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

        for (Post p : list) {
            VBox card = new VBox(8);
            card.getStyleClass().add("post-card");
            card.setPrefWidth(280);

            Label title = new Label(p.getTitle());
            title.getStyleClass().add("card-title");

            Text excerpt = new Text();
            String content = p.getContent() == null ? "" : p.getContent();
            excerpt.setText(content.length() > 200 ? content.substring(0, 200) + "..." : content);
            excerpt.getStyleClass().add("card-excerpt");
            excerpt.wrappingWidthProperty().set(260);

            Separator divider = new Separator();
            divider.getStyleClass().add("card-divider");

            HBox meta = new HBox(12);
            meta.getStyleClass().add("card-meta");
            Label author = new Label(p.getAuthorEmail());
            author.getStyleClass().add("card-author");
            Label likes = new Label(String.valueOf(p.getLikes()) + " ♥");
            likes.getStyleClass().add("card-likes");
            meta.getChildren().addAll(author, likes);

            card.getChildren().addAll(title, excerpt, divider, meta);
            FlowPane.setMargin(card, new Insets(8));

            card.setOnMouseClicked(e -> {
                if (parentDashboard != null) {
                    parentDashboard.showPostDetail(p);
                }
            });

            cardsFlow.getChildren().add(card);
        }
    }
}