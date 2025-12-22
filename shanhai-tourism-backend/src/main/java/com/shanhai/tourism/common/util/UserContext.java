package com.shanhai.tourism.common.util;

import com.shanhai.tourism.auth.entity.User;

/**
 * 用户上下文工具类
 * 用于在线程中存储和获取当前登录用户信息
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
public class UserContext {

    private static final ThreadLocal<User> USER_THREAD_LOCAL = new ThreadLocal<>();

    /**
     * 设置当前用户
     *
     * @param user 用户信息
     */
    public static void setUser(User user) {
        USER_THREAD_LOCAL.set(user);
    }

    /**
     * 获取当前用户
     *
     * @return 用户信息
     */
    public static User getUser() {
        return USER_THREAD_LOCAL.get();
    }

    /**
     * 获取当前用户ID
     *
     * @return 用户ID
     */
    public static Long getUserId() {
        User user = USER_THREAD_LOCAL.get();
        return user != null ? user.getId() : null;
    }

    /**
     * 清除当前用户信息
     */
    public static void clear() {
        USER_THREAD_LOCAL.remove();
    }
}
