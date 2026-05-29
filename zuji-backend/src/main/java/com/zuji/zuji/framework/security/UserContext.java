package com.zuji.zuji.framework.security;

/**
 * 当前登录用户的 ThreadLocal 上下文。
 * 由 JwtTokenInterceptor 在请求进入时 set，请求结束时 clear。
 * 业务层取当前用户：UserContext.getUserId()
 */
public class UserContext {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();

    private UserContext() {}

    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    public static Long getUserId() {
        return USER_ID.get();
    }

    public static void clear() {
        USER_ID.remove();
    }
}
