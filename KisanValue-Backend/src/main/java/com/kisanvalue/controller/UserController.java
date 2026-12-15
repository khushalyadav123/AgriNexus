package com.kisanvalue.controller;

import com.kisanvalue.Service.UserService;
import com.kisanvalue.dto.UserRequest;
import com.kisanvalue.model.User;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public User createUser(@Valid @RequestBody UserRequest request) {
        return userService.create(request);
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAll();
    }
}