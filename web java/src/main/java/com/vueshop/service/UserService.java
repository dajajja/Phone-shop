package com.vueshop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vueshop.dto.LoginDTO;
import com.vueshop.dto.RegisterDTO;
import com.vueshop.entity.User;
import com.vueshop.vo.UserVO;

public interface UserService extends IService<User> {

    /** 注册，返回注册成功的用户 */
    User register(RegisterDTO dto);

    /** 登录，返回 JWT Token */
    String login(LoginDTO dto);

    /** 查询用户信息 */
    UserVO getUserInfo(Long userId);

    /** 退出登录：将 token 加入黑名单 */
    void logout(String token);

    /** 根据用户名获取当前用户信息（清除敏感字段） */
    User getCurrentUserInfo(String username);
}
