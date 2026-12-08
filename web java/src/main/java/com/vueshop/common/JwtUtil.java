package com.vueshop.common;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Component
public class JwtUtil {
    @Value("${jwt.secret}") // 从application.yml读取
    private String secret;
    @Value("${jwt.expiration:604800}") // 默认7天(秒)
    private Long expiration;

    // 添加一个黑名单集合
    private static final Set<String> tokenBlacklist = Collections.synchronizedSet(new HashSet<>());

    // 生成JWT令牌
    public String generateToken(String username) {
        SecretKey key = getSecretKey();

        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration * 1000))
                .signWith(key)
                .compact();
    }
    // 解析令牌中的用户名
    public String getUsernameFromToken(String token) {
        SecretKey key = getSecretKey();

        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    // 添加将令牌加入黑名单的方法
    public void invalidateToken(String token) {
        tokenBlacklist.add(token);
    }

    // 验证令牌有效性（检查是否在黑名单中）
    public boolean validateToken(String token) {
        try {
            if (tokenBlacklist.contains(token)) {
                return false; // 令牌已失效
            }
            SecretKey key = getSecretKey();
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
    private SecretKey getSecretKey() {
        // 确保密钥长度足够
        if (secret.length() < 32) {
            throw new IllegalArgumentException("JWT密钥长度不足，至少需要32字符");
        }
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}
