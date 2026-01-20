package org.example.services;

import org.example.interfaces.services.PostService;

public class PostServiceImplRegistry {
    private static PostService instance;

    public static synchronized PostService getInstance() {
        if (instance == null) {
            instance = new PostServiceImpl();
        }

        return instance;
    }
}
