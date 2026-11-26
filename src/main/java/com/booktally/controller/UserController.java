package com.booktally.controller;

import com.booktally.common.Result;
import com.booktally.common.UserContext;
import com.booktally.dto.LoginRequest;
import com.booktally.dto.LoginResult;
import com.booktally.dto.LoginUser;
import com.booktally.dto.RegisterRequest;
import com.booktally.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

     @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        userService.register(request);
        return Result.success();
    }
    @PostMapping("/login")
    public Result<LoginResult> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(userService.login(request));
    }

    @GetMapping("/me")
    public Result<LoginUser> me() {
        return Result.success(UserContext.get());
    }
}