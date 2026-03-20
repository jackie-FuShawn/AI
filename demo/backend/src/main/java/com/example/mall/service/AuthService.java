package com.example.mall.service;

import com.example.mall.dto.LoginRequest;
import com.example.mall.dto.LoginResponse;
import com.example.mall.security.TokenStore;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
public class AuthService {

    // 简单内存用户表：用户名 -> [password, role]
    private final Map<String, String[]> users = Map.of(
            "admin", new String[]{"password", "ADMIN"},
            "user", new String[]{"password", "USER"}
    );

    private final TokenStore tokenStore;

    public AuthService(TokenStore tokenStore) {
        this.tokenStore = tokenStore;
    }

    public LoginResponse login(LoginRequest request) {
        String[] info = users.get(request.getUsername());
        if (info == null || !info[0].equals(request.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        String role = info[1];
        String token = tokenStore.generateToken(request.getUsername(), role);
        return new LoginResponse(token, request.getUsername(), role);
    }
}

