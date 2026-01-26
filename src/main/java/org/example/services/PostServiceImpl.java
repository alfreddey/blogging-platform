package org.example.services;

import org.example.cache.MapBasedPostCache;
import org.example.config.MongoConfig;
import org.example.dao.MongoDBPostDAO;
import org.example.dao.MongoDBUserDAO;
import org.example.interfaces.PostCache;
import org.example.interfaces.dao.PostDAO;
import org.example.interfaces.services.PostService;
import org.example.models.Post;
import org.example.utils.PostSearch;

import java.util.List;

class PostServiceImpl implements PostService {
    public static final String BLOG_PLATFORM = "blogging_platform";
    public static final String POSTS = "posts";
    private final PostDAO postDAO;
    private final PostCache<Post> cache;
    private final int POST_LIMIT = 25;

    PostServiceImpl() {
        this.postDAO = new MongoDBPostDAO(
                new MongoDBUserDAO(),
                MongoConfig.getMongoClient()
                        .getDatabase(BLOG_PLATFORM)
                        .getCollection(POSTS)
        );

        this.cache = new MapBasedPostCache();
    }

    public Post getPostById(String id) {
        Post cached = cache.getById(id);

        if (cached != null) {
            System.out.println("Cache hit");
            return cached;
        }

        System.out.println("Cache miss — fetching from DB");
        Post post = postDAO.getById(id);

        if (post != null) {
            cache.put(post);
        }

        return post;
    }

    public List<Post> getPostsByAuthorEmail(String authorEmail) {
        List<Post> cached = cache.getByAuthorEmail(authorEmail);

        if (!cached.isEmpty()) {
            return cached;
        }

        List<Post> dbPosts = postDAO.getByAuthorEmail(authorEmail);

        dbPosts.forEach(cache::put);

        return dbPosts;
    }

    @Override
    public List<Post> getAllPosts(int limit) {
        List<Post> cached = cache.getAll();

        if (!cached.isEmpty()) {
            return cached;
        }

        List<Post> dbPosts = postDAO.getAll(limit);

        dbPosts.forEach(cache::put);

        return dbPosts;
    }

    public List<Post> getAllPosts() {
        return getAllPosts(POST_LIMIT);
    }

    public void createPost(Post post) {
        postDAO.insert(post);
        cache.put(post); // Keep cache in sync
    }

    public void updatePost(String postId, String newTitle, String newContent) {
        postDAO.update(postId, newTitle, newContent);

        Post updatedPost = postDAO.getById(postId);

        if (updatedPost != null) {
            cache.put(updatedPost); // Refresh cache
        }
    }

    public void deletePost(String id) {
        postDAO.delete(id);
        cache.remove(id); // Invalidate
    }

    public List<Post> searchPosts(String text) {
        List<Post> posts = PostSearch.searchByKeyword(cache, text);

        if (!posts.isEmpty()) {
            return posts;
        }

        return postDAO.search(text);
    }
}