package org.example.ui;

public class DeletablePostWrapper extends javafx.scene.layout.StackPane {
    public DeletablePostWrapper(PostCard card, Runnable onDelete) {
        this.getChildren().add(card);

        javafx.scene.control.Button deleteBtn = new javafx.scene.control.Button("");
        deleteBtn.getStyleClass().add("delete-button");

        javafx.scene.layout.StackPane.setAlignment(deleteBtn, javafx.geometry.Pos.TOP_RIGHT);
        javafx.scene.layout.StackPane.setMargin(deleteBtn, new javafx.geometry.Insets(5));

        deleteBtn.setOnAction(e -> {
            e.consume();
            onDelete.run();
        });

        this.getChildren().add(deleteBtn);
    }
}
