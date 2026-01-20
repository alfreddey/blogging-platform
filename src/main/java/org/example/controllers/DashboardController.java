package org.example.controllers;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import org.example.cache.MapBasedPostCache;
import org.example.dao.MongoDBPostDAO;
import org.example.dao.MongoDBUserDAO;
import org.example.models.Post;
import org.example.interfaces.services.PostService;
import org.example.services.PostServiceImplRegistry;
//import org.example.services.PostServiceImpl;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.util.List;

public class DashboardController {

    @FXML private Button btnHome, btnCreate, btnLogout;
    @FXML private StackPane pageContainer;

//    private final PostService postService = new PostServiceImpl(new MongoDBPostDAO(new MongoDBUserDAO()), new MapBasedPostCache());
    private final PostService postService = PostServiceImplRegistry.getInstance();
    @FXML
    public void initialize() {
        setIcon(btnHome, "fa-home", "🏠");
        setIcon(btnCreate, "fa-plus", "➕");
        setIcon(btnLogout, "fa-sign-out-alt", "🚪");

        btnHome.setOnAction(e -> loadHomeFromDb());
        btnCreate.setOnAction(e -> showCreatePost());
        btnLogout.setOnAction(e -> onLogout());

        loadHomeFromDb();
    }

    private void loadHomeFromDb() {
        pageContainer.getChildren().setAll(new Label("Loading posts..."));

        Task<List<Post>> task = new Task<>() {
            @Override
            protected List<Post> call() {
                System.out.println("Fetching posts from DB...");
                return postService.getAllPosts();
            }
        };

        task.setOnSucceeded(evt -> {
            System.out.println("Posts loaded: " + task.getValue().size());
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/home.fxml"));
                Node page = loader.load();

                HomeController controller = loader.getController();
                controller.setPosts(task.getValue());
                controller.setParentController(this);

                pageContainer.getChildren().setAll(page);
            } catch (Exception ex) {
                ex.printStackTrace();
                pageContainer.getChildren().setAll(new Label("Failed to load home.fxml"));
            }
        });

        task.setOnFailed(evt -> {
            Throwable ex = task.getException();
            ex.printStackTrace();
            pageContainer.getChildren().setAll(
                    new Label("Failed to load posts: " + ex.getMessage())
            );
        });

        Thread t = new Thread(task, "post-loader");
        t.setDaemon(true);
        t.start();
    }


    private void showCreatePost() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/create_post.fxml"));
            Node page = loader.load();

            CreatePostController controller = loader.getController();
            controller.setParentController(this);

            pageContainer.getChildren().setAll(page);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public void navigateToHome() {
        loadHomeFromDb();
    }

    private void onLogout() { System.out.println("Logout pressed"); }

    private void setIcon(Button btn, String ikonli, String fallback) {
        try {
            Class<?> fontIconClass = Class.forName("org.kordamp.ikonli.javafx.FontIcon");
            Constructor<?> ctor = fontIconClass.getConstructor(String.class);
            Object fontIcon = ctor.newInstance(ikonli);
            // set a style on the icon if desired
            fontIconClass.getMethod("setIconSize", int.class).invoke(fontIcon, 20);
            btn.setGraphic((Node) fontIcon);
        } catch (Exception ex) {
            // fallback to emoji label
            Label l = new Label(fallback);
            l.setStyle("-fx-font-size:18px; -fx-text-fill: #cbd5e1;");
            btn.setGraphic(l);
        }
    }

    public void showPostDetail(Post post) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/post_detail.fxml"));
            Node page = loader.load();
            PostDetailController controller = loader.getController();
            controller.setPostData(post, this);
            pageContainer.getChildren().setAll(page);
        } catch (IOException e) { e.printStackTrace(); }
    }
}
