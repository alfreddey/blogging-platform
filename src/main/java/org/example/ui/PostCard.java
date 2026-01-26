package org.example.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.example.interfaces.ui.PostSelectionHandler;
import org.example.models.Post;

public class PostCard extends VBox {

    private final Post post;

    public PostCard(Post post, PostSelectionHandler handler) {
        super(8);
        this.post = post;

        buildUI();
        registerClickHandler(handler);
    }

    private void buildUI() {
        getStyleClass().add("post-card");
        setPrefWidth(280);

        Label title = new Label(post.getTitle());
        title.getStyleClass().add("card-title");

        Text excerpt = new Text(createExcerpt());
        excerpt.getStyleClass().add("card-excerpt");
        excerpt.setWrappingWidth(260);

        Separator divider = new Separator();
        divider.getStyleClass().add("card-divider");

        HBox meta = new HBox(12);
        meta.getStyleClass().add("card-meta");

        Label author = new Label(post.getAuthorEmail());
        author.getStyleClass().add("card-author");

        Label likes = new Label(post.getLikes() + " ♥");
        likes.getStyleClass().add("card-likes");

        meta.getChildren().addAll(author, likes);
        getChildren().addAll(title, excerpt, divider, meta);

        FlowPane.setMargin(this, new Insets(8));
    }

    private String createExcerpt() {
        String content = post.getContent() == null ? "" : post.getContent();
        return content.length() > 200
                ? content.substring(0, 200) + "..."
                : content;
    }

    private void registerClickHandler(PostSelectionHandler handler) {
        setOnMouseClicked(e -> {
            if (handler != null) {
                handler.onPostSelected(post);
            }
        });
    }
}
