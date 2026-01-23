package org.example.cache;

import org.example.models.Post;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MapBasedPostCacheTest {
    private MapBasedPostCache cache;
    private Post post;

    @BeforeEach
    void setUp() {
        cache = new MapBasedPostCache();
        post = new Post("Title", "Test content", "Test authorEmail");
        post.setId("1");
    }

    @Test
    void testPutAndGet() {
        cache.put(post);
        assertEquals(post, cache.getById("1"));
        assertEquals(1, cache.getAll().size());
    }

    @Test
    void testRemove() {
        cache.put(post);
        cache.remove("1");
        assertNull(cache.getById("1"));
        assertTrue(cache.getAll().isEmpty());
    }

    @Test
    void testClear() {
        cache.put(post);
        cache.clear();
        assertTrue(cache.getAll().isEmpty());
        assertNull(cache.getById("1"));
    }
}