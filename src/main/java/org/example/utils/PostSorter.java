package org.example.utils;

import org.example.models.Post;

import java.util.Collections;
import java.util.List;

public class PostSorter {

    public static void quickSortByTitle(List<Post> posts, int low, int high) {
        if (low < high) {
            int pi = partition(posts, low, high);
            quickSortByTitle(posts, low, pi - 1);
            quickSortByTitle(posts, pi + 1, high);
        }
    }

    private static int partition(List<Post> posts, int low, int high) {
        String pivot = posts.get(high).getTitle();
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (posts.get(j).getTitle().compareToIgnoreCase(pivot) <= 0) {
                i++;
                Collections.swap(posts, i, j);
            }
        }
        Collections.swap(posts, i + 1, high);
        return i + 1;
    }
}
