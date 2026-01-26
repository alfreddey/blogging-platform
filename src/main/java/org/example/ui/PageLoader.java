package org.example.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

import java.io.IOException;
import java.util.function.Consumer;

public class PageLoader {

    private final Pane container;

    public PageLoader(Pane container) {
        this.container = container;
    }

    public <T> void load(String fxmlPath, Consumer<T> controllerConfigurer) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node page = loader.load();

            T controller = loader.getController();
            if (controllerConfigurer != null) {
                controllerConfigurer.accept(controller);
            }

            container.getChildren().setAll(page);
        } catch (IOException ex) {
            ex.printStackTrace();
            container.getChildren().setAll(
                    new Label("Failed to load: " + fxmlPath)
            );
        }
    }

    public void load(String fxmlPath) {
        load(fxmlPath, null);
    }
}

