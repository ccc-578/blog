package com.thoustars.backed.service;

import com.thoustars.backed.entity.Role;
import com.thoustars.backed.entity.User;

public interface LoginService {
    User login(String username, String password);
}
