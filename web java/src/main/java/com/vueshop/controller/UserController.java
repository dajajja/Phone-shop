package com.vueshop.controller;

import com.vueshop.common.JwtUtil;
import com.vueshop.common.Result;
import com.vueshop.dto.LoginDTO;
import com.vueshop.dto.RegisterDTO;
import com.vueshop.entity.User;
import com.vueshop.service.UserService;
import com.vueshop.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public UserController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterDTO dto) {
        User user = userService.register(dto);
        return Result.success(UserVO.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .phone(user.getPhone())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .build());
    }

    @PostMapping("/login")
    public Result<String> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7); // 去掉"Bearer "前缀
        userService.logout(token);
        return Result.success();
    }

    @GetMapping("/info")
    public Result<User> getCurrentUserInfo(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7); // 去掉"Bearer "前缀
        String username = jwtUtil.getUsernameFromToken(token);
        User user = userService.getCurrentUserInfo(username);
        return Result.success(user);
    }
}
