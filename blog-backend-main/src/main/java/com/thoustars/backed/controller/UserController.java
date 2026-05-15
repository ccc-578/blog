package com.thoustars.backed.controller;

import com.thoustars.backed.entity.User;
import com.thoustars.backed.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/users")
    public Map<String, Object> addUser(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();
        Boolean success = userService.addUser(user.getUsername(), user.getPassword(), user.getRole());
        response.put("success", success);
        response.put("message", success ? "用户添加成功" : "用户添加失败");
        return response;
    }

    @DeleteMapping("/users/{id}")
    public Map<String, Object> deleteUser(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        Boolean success = userService.deleteUser(id);
        response.put("success", success);
        response.put("message", success ? "用户删除成功" : "用户删除失败");
        return response;
    }

    @PutMapping("/users/{id}")
    public Map<String, Object> updateUser(@PathVariable Integer id, @RequestBody User user) {
        Map<String, Object> response = new HashMap<>();
        Boolean success = userService.updateUser(id, user.getUsername(), user.getPassword(), user.getRole());
        response.put("success", success);
        response.put("message", success ? "用户更新成功" : "用户更新失败");
        return response;
    }

    @GetMapping("/users/{id}")
    public Map<String, Object> getUserById(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        User user = userService.getUserById(id);
        response.put("success", user != null);
        response.put("user", user);
        return response;
    }

    @GetMapping("/users")
    public Map<String, Object> getAllUsers() {
        Map<String, Object> response = new HashMap<>();
        List<User> users = userService.getAllUsers();
        response.put("success", true);
        response.put("users", users);
        return response;
    }
}
