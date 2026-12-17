package com.example.altastore.controller;

import jakarta.servlet.http.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;
import java.util.UUID;

@Configuration
public class AdminAccess implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                                     Object handler) throws Exception {
                HttpSession session = request.getSession();
                String path = request.getRequestURI().substring(request.getContextPath().length());
                boolean login = path.equals("/admin/login") || path.equals("/admin-login");
                if (!login && session.getAttribute("adminUsername") == null) {
                    response.sendRedirect(request.getContextPath() + "/admin/login");
                    return false;
                }
                if (session.getAttribute("adminToken") == null) {
                    session.setAttribute("adminToken", UUID.randomUUID().toString());
                }
                if (!request.getMethod().equals("GET") &&
                    !session.getAttribute("adminToken").equals(request.getParameter("adminToken"))) {
                    response.sendError(403);
                    return false;
                }
                return true;
            }
        }).addPathPatterns("/admin", "/admin/**", "/admin-login");
    }
}
