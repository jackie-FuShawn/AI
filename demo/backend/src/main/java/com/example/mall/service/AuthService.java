package com.example.mall.service;

import com.example.mall.dto.LoginRequest;
import com.example.mall.dto.LoginResponse;
import com.example.mall.security.TokenStore;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * 演示用内存账号；生产环境应接入数据库与密码哈希（如 BCrypt）。
 */
@Service
public class AuthService {

    /**
     * 演示账号：用户名 -&gt; 密码与角色。
     */
    private record DemoAccount(String password, String role) {
    }

    private static final Map<String, DemoAccount> DEMO_USERS = Map.of(
            "admin", new DemoAccount("password", "ADMIN"),
            "user", new DemoAccount("password", "USER")
    );

    private final TokenStore tokenStore;

    public AuthService(TokenStore tokenStore) {
        this.tokenStore = tokenStore;
    }

    public LoginResponse login(LoginRequest request) {
        DemoAccount account = DEMO_USERS.get(request.getUsername());
        if (account == null || !account.password().equals(request.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        String token = tokenStore.generateToken(request.getUsername(), account.role());
        return new LoginResponse(token, request.getUsername(), account.role());
    }
}
