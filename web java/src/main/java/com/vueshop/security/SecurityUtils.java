package com.vueshop.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vueshop.common.BusinessException;
import com.vueshop.entity.User;
import com.vueshop.mapper.UserMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * 当前登录用户工具类。
 * JWT 过滤器将用户名（String）写入 SecurityContext 的 principal，
 * 这里再根据用户名反查数据库得到 userId，供业务层使用。
 */
@Component
public class SecurityUtils {

    private static UserMapper userMapper;

    public SecurityUtils(UserMapper userMapper) {
        SecurityUtils.userMapper = userMapper;
    }

    /** 获取当前登录用户名，未登录抛业务异常 */
    public static String currentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof String username) {
            return username;
        }
        throw new BusinessException("未登录或登录已过期");
    }

    /** 获取当前登录用户 ID */
    public static Long currentUserId() {
        String username = currentUsername();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user.getUserId();
    }
}
