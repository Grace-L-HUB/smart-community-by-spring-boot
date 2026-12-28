package com.smartcommunity.common.web;

import com.smartcommunity.common.constant.HeaderConstants;
import com.smartcommunity.common.security.UserContext;
import com.smartcommunity.common.security.UserContextHolder;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 用户上下文过滤器：把网关透传的用户请求头还原为 {@link UserContext}，
 * 供业务代码通过 {@link UserContextHolder} 获取当前登录人。
 */
public class UserContextFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String userId = request.getHeader(HeaderConstants.USER_ID);
        if (StringUtils.hasText(userId)) {
            UserContextHolder.set(new UserContext(
                    Long.valueOf(userId),
                    request.getHeader(HeaderConstants.USER_ROLE),
                    request.getHeader(HeaderConstants.CLIENT_TYPE)));
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            UserContextHolder.clear();
        }
    }
}
