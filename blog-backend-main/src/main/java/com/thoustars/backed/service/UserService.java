package com.thoustars.backed.service;

import com.thoustars.backed.entity.Role;
import com.thoustars.backed.entity.User;

import java.util.List;

public interface UserService {
    Boolean addUser(String username, String password, Role role);
    Boolean deleteUser(Integer id);
    Boolean updateUser(Integer id, String username, String password, Role role);
    User getUserById(Integer id);
    List<User> getAllUsers();
    List<User> findByRole(Role role);
}