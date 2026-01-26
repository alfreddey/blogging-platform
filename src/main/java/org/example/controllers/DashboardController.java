package org.example.controllers;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import org.example.dao.MongoDBCommentDAO;
import org.example.interfaces.services.CommentService;
import org.example.models.Post;
import org.example.interfaces.services.PostService;
import org.example.services.CommentServiceImpl;
import org.example.services.PostServiceImplRegistry;
import org.example.ui.PageLoader;
import org.example.utils.AsyncRunner;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

public class DashboardController {

    @FXML
    private Button btnHome, btnCreate, btnLogout, btnManage;
    @FXML
    private StackPane pageContainer;
    private final PostService postService = PostServiceImplRegistry.getInstance();
    private final CommentService commentService = new CommentServiceImpl(new MongoDBCommentDAO());
    private PageLoader pageLoader;


    @FXML
    public void initialize() {
        pageLoader = new PageLoader(pageContainer);

        setIcon(btnHome, "fa-home", "🏠");
        setIcon(btnCreate, "fa-plus", "➕");
        setIcon(btnLogout, "fa-sign-out-alt", "🚪");
        setIcon(btnManage, "fa-edit", "📝");

        btnHome.setOnAction(e -> loadHomeFromDb());
        btnCreate.setOnAction(e -> showCreatePost());
        btnLogout.setOnAction(e -> onLogout());
        btnManage.setOnAction(e -> showManagePost());

        loadHomeFromDb();
    }


    private void loadHomeFromDb() {
        pageContainer.getChildren().setAll(new Label("Loading posts..."));

        AsyncRunner.run(
                postService::getAllPosts,
                posts -> pageLoader.load("/fxml/home.fxml",
                        (HomeController controller) -> {
                            controller.setPosts(posts);
                            controller.setParentController(this);
                        }
                ),
                ex -> {
                    ex.printStackTrace();
                    pageContainer.getChildren().setAll(
                            new Label("Failed to load posts: " + ex.getMessage())
                    );
                }
        );
    }

    private void showCreatePost() {
        pageLoader.load("/fxml/create_post.fxml",
                (CreatePostController controller) ->
                        controller.setParentController(this)
        );
    }

    public void showPostDetail(Post post) {
        pageLoader.load("/fxml/post_detail.fxml",
                (PostDetailController controller) ->
                        controller.setPostData(post, this)
        );
    }

    public void showManagePost() {
        pageLoader.load("/fxml/manage_post.fxml");
    }

    public void navigateToHome() {
        loadHomeFromDb();
    }

    private void onLogout() {
        System.out.println("Logout pressed");
    }

    private void setIcon(Button btn, String ikonli, String fallback) {
        try {
            Class<?> fontIconClass = Class.forName("org.kordamp.ikonli.javafx.FontIcon");
            Constructor<?> ctor = fontIconClass.getConstructor(String.class);
            Object fontIcon = ctor.newInstance(ikonli);
            fontIconClass.getMethod("setIconSize", int.class).invoke(fontIcon, 20);
            btn.setGraphic((Node) fontIcon);
        } catch (Exception ex) {
            Label l = new Label(fallback);
            l.setStyle("-fx-font-size:18px; -fx-text-fill: #cbd5e1;");
            btn.setGraphic(l);
        }
    }
}
