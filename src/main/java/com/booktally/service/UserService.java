package com.booktally.service;

import com.booktally.dto.LoginRequest;
import com.booktally.dto.LoginResult;
import com.booktally.dto.RegisterRequest;

public interface UserService {

    void register(RegisterRequest request);

    LoginResult login(LoginRequest request);
}

