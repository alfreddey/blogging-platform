package org.example.utils;

import org.example.cache.MapBasedPostCache;
import org.example.models.Post;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PostSearchTest {

    @Test
    void testBinarySearchByTitle_Found() {
        Post post1 = new Post("Apple", "Content A", "c1");
        post1.setId("1");
        Post post2 = new Post("Banana", "Content B", "c2");
        post2.setId("2");
        Post post3 = new Post("Cherry", "Content C", "c3");
        post3.setId("3");

        List<Post> sortedPosts = List.of(
                post1,
                post2,
                post3
        );

        Post result = PostSearch.binarySearchByTitle(sortedPosts, "Banana");
        assertNotNull(result);
        assertEquals("Banana", result.getTitle());
    }

    @Test
    void testSearchByKeyword_MatchesContentOrTitle() {
        MapBasedPostCache cache = new MapBasedPostCache();
        Post post1 = new Post("Java News", "Learn coding", "email.com");
        Post post2 = new Post("Cooking", "Java beans recipe", "outlook.com");

        post1.setId("1");
        post2.setId("2");

        cache.put(post1);
        cache.put(post2);

        List<Post> results = PostSearch.searchByKeyword(cache, "java");
        assertEquals(2, results.size());
    }

    @Test
    void testBinarySearch_NotFound() {
        Post post = new Post("A", "S", "x1");
        post.setId("1");
        List<Post> posts = List.of(post);
        assertNull(PostSearch.binarySearchByTitle(posts, "Z"));
    }
}
