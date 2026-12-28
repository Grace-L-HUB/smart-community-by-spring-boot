package com.smartcommunity.common.security;

import com.smartcommunity.common.api.ErrorCode;
import com.smartcommunity.common.exception.BizException;

/**
 * 基于 ThreadLocal 的当前用户上下文持有器，请求结束必须调用 {@link #clear()}。
 */
public final class UserContextHolder {

    private static final ThreadLocal<UserContext> HOLDER = new ThreadLocal<>();

    private UserContextHolder() {
    }

    public static void set(UserContext userContext) {
        HOLDER.set(userContext);
    }

    public static UserContext get() {
        return HOLDER.get();
    }

    public static UserContext getRequired() {
        UserContext userContext = HOLDER.get();
        if (userContext == null || userContext.userId() == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return userContext;
    }

    public static Long currentUserId() {
        return getRequired().userId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
