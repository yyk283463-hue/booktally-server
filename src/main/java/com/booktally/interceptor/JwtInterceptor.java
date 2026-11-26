package com.booktally.interceptor;

import com.booktally.annotation.RequireAdmin;
import com.booktally.common.Result;
import com.booktally.common.UserContext;
import com.booktally.dto.LoginUser;
import com.booktally.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String ROLE_ADMIN = "ADMIN";

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    public JwtInterceptor(JwtUtil jwtUtil, ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            writeError(response, 401, "未登录，请先登录");
            return false;
        }

        LoginUser loginUser;
        try {
            Claims claims = jwtUtil.parseToken(header.substring(BEARER_PREFIX.length()));
            loginUser = new LoginUser(
                    Long.parseLong(claims.getSubject()),
                    claims.get("username", String.class),
                    claims.get("role", String.class)
            );
        } catch (Exception e) {
            writeError(response, 401, "登录已失效，请重新登录");
            return false;
        }

        UserContext.set(loginUser);

        if (handler instanceof HandlerMethod handlerMethod
                && handlerMethod.getMethodAnnotation(RequireAdmin.class) != null
                && !ROLE_ADMIN.equals(loginUser.getRole())) {
            writeError(response, 403, "需要管理员权限");
            return false;
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }

    private void writeError(HttpServletResponse response, int status, String msg) throws Exception {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getWriter(), Result.error(status, msg));
    }
}