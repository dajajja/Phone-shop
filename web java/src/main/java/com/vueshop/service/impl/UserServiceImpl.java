package com.vueshop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vueshop.common.BusinessException;
import com.vueshop.dto.LoginDTO;
import com.vueshop.dto.RegisterDTO;
import com.vueshop.entity.User;
import com.vueshop.mapper.UserMapper;
import com.vueshop.common.JwtUtil;
import com.vueshop.service.UserService;
import com.vueshop.vo.UserVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    public UserServiceImpl(BCryptPasswordEncoder passwordEncoder, JwtUtil jwtUtil, UserMapper userMapper) {
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User register(RegisterDTO dto) {
        checkIfExists("username", dto.getUsername(), "用户名已被注册");
        checkIfExists("phone", dto.getPhone(), "手机号已被注册");
        checkIfExists("email", dto.getEmail(), "邮箱已被注册");

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setAvatar("default.avatar.png");
        user.setCreateTime(LocalDateTime.now());
        baseMapper.insert(user);
        return user;
    }

    @Override
    public String login(LoginDTO loginDTO) {
        // 使用 MyBatis-Plus 的 QueryWrapper 查询用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", loginDTO.getUsername());
        // 获取用户（查询一条记录）
        User user = userMapper.selectOne(queryWrapper);
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        // 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        // 生成JWT令牌
        return jwtUtil.generateToken(user.getUsername());
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return toVO(user);
    }

    @Override
    public void logout(String token) {
        // 将令牌加入黑名单
        jwtUtil.invalidateToken(token);
    }

    @Override
    public User getCurrentUserInfo(String username) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        User user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        // 清除敏感信息
        user.setPassword(null);
        return user;
    }

    private void checkIfExists(String field, String value, String errorMessage) {
        Long count = baseMapper.selectCount(new QueryWrapper<User>().eq(field, value));
        if (count != null && count > 0) {
            throw new BusinessException(errorMessage);
        }
    }

    private UserVO toVO(User user) {
        return UserVO.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .phone(user.getPhone())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .build();
    }
}
