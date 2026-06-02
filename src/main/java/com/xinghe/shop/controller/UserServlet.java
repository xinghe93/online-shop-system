package com.xinghe.shop.controller;

import com.xinghe.shop.dto.ApiResponse;
import com.xinghe.shop.dto.LoginRequest;
import com.xinghe.shop.entity.User;
import com.xinghe.shop.service.UserService;
import com.xinghe.shop.service.impl.UserServiceImpl;
import com.xinghe.shop.util.JsonUtil;
import com.xinghe.shop.util.ServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class UserServlet extends HttpServlet {
    private final UserService userService = new UserServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getPathInfo();
        if ("/me".equals(path)) {
            HttpSession session = request.getSession(false);
            Object user = session == null ? null : session.getAttribute("currentUser");
            ServletUtil.writeJson(response, ApiResponse.ok(user));
            return;
        }
        ServletUtil.writeError(response, HttpServletResponse.SC_NOT_FOUND, "接口不存在");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getPathInfo();
        try {
            if ("/login".equals(path)) {
                LoginRequest loginRequest = readLoginRequest(request);
                User user = userService.login(loginRequest.getUsername(), loginRequest.getPassword());
                request.getSession(true).setAttribute("userId", user.getId());
                request.getSession(true).setAttribute("currentUser", user);
                ServletUtil.writeJson(response, ApiResponse.ok("登录成功", user));
                return;
            }
            if ("/register".equals(path)) {
                User user = JsonUtil.fromJson(request.getReader(), User.class);
                User created = userService.register(user);
                request.getSession(true).setAttribute("userId", created.getId());
                request.getSession(true).setAttribute("currentUser", created);
                ServletUtil.writeJson(response, ApiResponse.ok("注册成功", created));
                return;
            }
            if ("/logout".equals(path)) {
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                ServletUtil.writeJson(response, ApiResponse.ok("退出成功", null));
                return;
            }
            ServletUtil.writeError(response, HttpServletResponse.SC_NOT_FOUND, "接口不存在");
        } catch (IllegalArgumentException e) {
            ServletUtil.writeError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            ServletUtil.writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    private LoginRequest readLoginRequest(HttpServletRequest request) throws IOException {
        if (request.getContentType() != null && request.getContentType().contains("application/json")) {
            return JsonUtil.fromJson(request.getReader(), LoginRequest.class);
        }
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername(request.getParameter("username"));
        loginRequest.setPassword(request.getParameter("password"));
        return loginRequest;
    }
}
