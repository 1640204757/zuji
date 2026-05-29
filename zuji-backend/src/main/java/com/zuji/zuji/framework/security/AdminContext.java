package com.zuji.zuji.framework.security;

/**
 * 管理端请求上下文：ThreadLocal 存当前管理员 ID
 * afterCompletion 中必须 clear，防止线程复用导致脏数据
 */
public class AdminContext {

    private static final ThreadLocal<Long> ADMIN_ID = new ThreadLocal<>();

    public static void setAdminId(Long adminId) {
        ADMIN_ID.set(adminId);
    }

    public static Long getAdminId() {
        return ADMIN_ID.get();
    }

    public static void clear() {
        ADMIN_ID.remove();
    }
}
