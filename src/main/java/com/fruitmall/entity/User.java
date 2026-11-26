package com.fruitmall.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户。顾客、商家、管理员共用一张表，靠 role 区分，
 * 三种角色登录入口是同一个，登录后按角色跳不同首页。
 */
@Data
public class User {

    private Long id;
    private String username;

    @JsonIgnore
    private String password;

    @JsonIgnore
    private String salt;

    private String realName;
    private String phone;
    private String email;
    private String avatar;

    /** CUSTOMER / MERCHANT / ADMIN */
    private String role;

    /** 1 正常，0 已禁用 */
    private Integer status;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 非数据库字段：商家名下店铺名，用户列表里展示用 */
    private String shopName;
}
