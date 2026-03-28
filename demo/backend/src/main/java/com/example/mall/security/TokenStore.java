package com.example.mall.security;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 内存 Token 存储；生产环境应替换为 Redis 或 JWT 等方案。
 */
@Component
public class TokenStore {

    private final Map<String, TokenUser> tokenUserMap = new ConcurrentHashMap<>();

    public String generateToken(String username, String role) {
        String token = UUID.randomUUID().toString();
        tokenUserMap.put(token, new TokenUser(username, role));
        return token;
    }

    public TokenUser getUserByToken(String token) {
        return tokenUserMap.get(token);
    }

    public void invalidate(String token) {
        tokenUserMap.remove(token);
    }
}
