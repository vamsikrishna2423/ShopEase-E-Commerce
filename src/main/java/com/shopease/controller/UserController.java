
package com.shopease.controller;

import org.springframework.web.bind.annotation.PostMapping;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopease.dto.UserRegisterDTO;
import com.shopease.service.UserService;
import com.shopease.dto.UserLoginDTO;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String registerUser(@Valid @RequestBody UserRegisterDTO userRegisterDTO) {

        return userService.registerUser(userRegisterDTO);
    }
    @PostMapping("/login")
    public String loginUser(@RequestBody UserLoginDTO userLoginDTO) {

        return userService.loginUser(userLoginDTO);
    }
}
