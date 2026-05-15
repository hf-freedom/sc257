package com.exam.controller;

import com.exam.common.Result;
import com.exam.entity.User;
import com.exam.storage.DataStorage;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        for (User user : DataStorage.USERS.values()) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                Map<String, Object> result = new HashMap<>();
                result.put("id", user.getId());
                result.put("name", user.getName());
                result.put("role", user.getRole());
                result.put("username", user.getUsername());
                return Result.success(result);
            }
        }
        return Result.error("用户名或密码错误");
    }

    @GetMapping("/list")
    public Result<java.util.List<User>> listUsers() {
        return Result.success(new java.util.ArrayList<>(DataStorage.USERS.values()));
    }
}
