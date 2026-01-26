package org.example.utils;

import org.example.interfaces.PostCache;
import org.example.models.Post;

import java.util.List;

public class PostSearch {

    public static Post binarySearchByTitle(List<Post> posts, String target) {
        int left = 0;
        int right = posts.size() - 1;

        while (left <= right) {
            int mid = (left + right) / 2;
            int cmp = posts.get(mid).getTitle().compareToIgnoreCase(target);

            if (cmp == 0) return posts.get(mid);
            else if (cmp < 0) left = mid + 1;
            else right = mid - 1;
        }
        return null;
    }

    public static List<Post> searchByKeyword(PostCache<Post> posts, String keyword) {
        return posts.getAll().stream()
                .filter(post -> post.getTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                                post.getContent().toLowerCase().contains(keyword.toLowerCase()))
                .toList();
    }
}

