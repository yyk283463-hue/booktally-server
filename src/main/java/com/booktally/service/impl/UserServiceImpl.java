package com.booktally.service.impl;

import com.booktally.common.BizException;
import com.booktally.dto.LoginRequest;
import com.booktally.dto.LoginResult;
import com.booktally.dto.RegisterRequest;
import com.booktally.entity.User;
import com.booktally.mapper.UserMapper;
import com.booktally.service.UserService;
import com.booktally.util.JwtUtil;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final JwtUtil jwtUtil;

    public UserServiceImpl(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void register(RegisterRequest request) {
        if (userMapper.selectByUsername(request.getUsername()) != null) {
            throw new BizException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("CLERK");

        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw new BizException("用户名已存在");
        }
    }
    @Override
    public LoginResult login(LoginRequest request) {
        User user = userMapper.selectByUsername(request.getUsername());

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            throw new BizException(403, "账号已被禁用");
        }

        String token = jwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());
        return new LoginResult(token, user.getUsername(), user.getRole());
    }
}