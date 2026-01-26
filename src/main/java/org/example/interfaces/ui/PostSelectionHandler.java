package org.example.interfaces.ui;

import org.example.models.Post;

@FunctionalInterface
public interface PostSelectionHandler {
    void onPostSelected(Post post);
}
