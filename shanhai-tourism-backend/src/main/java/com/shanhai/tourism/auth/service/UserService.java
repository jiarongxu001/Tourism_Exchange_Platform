package com.shanhai.tourism.auth.service;

import com.shanhai.tourism.auth.dto.LoginRequest;
import com.shanhai.tourism.auth.dto.LoginResponse;
import com.shanhai.tourism.auth.dto.RegisterRequest;
import com.shanhai.tourism.auth.entity.User;

/**
 * 用户Service接口
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
public interface UserService {

    /**
     * 用户注册
     *
     * @param request 注册请求
     * @return 注册结果
     */
    User register(RegisterRequest request);

    /**
     * 用户登录
     *
     * @param request 登录请求
     * @return 登录响应（包含token和用户信息）
     */
    LoginResponse login(LoginRequest request);

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    User getUserByUsername(String username);

    /**
     * 根据用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    User getUserById(Long userId);

    /**
     * 获取当前登录用户信息
     *
     * @return 用户信息
     */
    LoginResponse.UserInfo getCurrentUserInfo();
}
