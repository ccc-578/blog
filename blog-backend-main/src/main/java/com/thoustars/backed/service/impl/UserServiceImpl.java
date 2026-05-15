package com.thoustars.backed.service.impl;

import com.thoustars.backed.dao.UserDao;
import com.thoustars.backed.entity.Role;
import com.thoustars.backed.entity.User;
import com.thoustars.backed.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserDao userDao;

    @Override
    public Boolean addUser(String username, String password, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);
        return userDao.addUser(user) > 0;
    }

    @Override
    public Boolean deleteUser(Integer id) {
        return userDao.deleteUser(id) > 0;
    }

    @Override
    public Boolean updateUser(Integer id, String username, String password, Role role) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);
        return userDao.updateUser(user) > 0;
    }

    @Override
    public User getUserById(Integer id) {
        return userDao.getUserById(id);
    }

    @Override
    public List<User> getAllUsers() {
        return userDao.getAllUser();
    }

    @Override
    public List<User> findByRole(Role role) {
        return userDao.findByRole(role);
    }
}