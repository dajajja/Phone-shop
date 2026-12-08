package com.vueshop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息表
 */
@Data
@TableName("`user`")
public class User {

    @TableId(value = "user_id", type = IdType.AUTO)
    private Long userId;

    private String username;

    /** 密码，禁止序列化到响应 */
    @JsonIgnore
    private String password;

    private String phone;

    private String email;

    private String avatar;

    private LocalDateTime createTime;
}
