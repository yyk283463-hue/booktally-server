package com.booktally.common;

import com.booktally.dto.LoginUser;

public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser loginUser) {
        HOLDER.set(loginUser);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static Long getUserId() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BizException(401, "未登录");
        }
        return user.getUserId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}