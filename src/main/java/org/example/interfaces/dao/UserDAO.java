package org.example.interfaces.dao;

import org.example.models.User;

public interface UserDAO {
    User getById(String id);
    User getByEmail(String email);
}
