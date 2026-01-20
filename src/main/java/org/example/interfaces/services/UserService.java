package org.example.interfaces.services;

import org.example.models.User;

public interface UserService {
    User getUserByEmail(String email);
}
