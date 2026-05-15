package com.thoustars.backed.service.impl;

import com.thoustars.backed.dao.UserDao;
import com.thoustars.backed.entity.Role;
import com.thoustars.backed.entity.User;
import com.thoustars.backed.service.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LoginServiceImpl implements LoginService {
    @Autowired
    UserDao userDao;

    @Override
    public User login(String username, String password) {
        User user = null;
        try {
            user = userDao.getUserByUsername(username);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }
}
