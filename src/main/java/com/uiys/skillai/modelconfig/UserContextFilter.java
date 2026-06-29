package com.uiys.skillai.modelconfig;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class UserContextFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String userId = request.getHeader("X-User-Id"); // 或从 token 解析
        UserContext.setUserId(userId != null ? userId : "anonymous");
        UserContext.setSessionId(request.getSession().getId());
        try {
            chain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }
}