package org.example.services;

import org.example.interfaces.dao.UserDAO;
import org.example.interfaces.services.UserService;
import org.example.models.User;

public class UserServiceImpl implements UserService {
    public UserDAO userDAO;

    public UserServiceImpl(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @Override
    public User getUserByEmail(String email) {
        return userDAO.getByEmail(email);
    }
}
