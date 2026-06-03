package com.xinghe.shop.controller;

import com.xinghe.shop.dto.ApiResponse;
import com.xinghe.shop.dto.OrderSubmitRequest;
import com.xinghe.shop.service.OrderService;
import com.xinghe.shop.service.impl.OrderServiceImpl;
import com.xinghe.shop.util.JsonUtil;
import com.xinghe.shop.util.ServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class OrderServlet extends HttpServlet {
    private final OrderService orderService = new OrderServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getPathInfo();
        try {
            if (path == null || "/list".equals(path)) {
                Long userId = (Long) request.getSession().getAttribute("userId");
                int page = ServletUtil.getInt(request.getParameter("page"), 1);
                int pageSize = ServletUtil.getInt(request.getParameter("pageSize"), 10);
                ServletUtil.writeJson(response, ApiResponse.ok(orderService.listOrders(userId, page, pageSize)));
                return;
            }
            ServletUtil.writeError(response, HttpServletResponse.SC_NOT_FOUND, "接口不存在");
        } catch (IllegalArgumentException e) {
            ServletUtil.writeError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            ServletUtil.writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getPathInfo();
        try {
            if ("/submit".equals(path)) {
                Long userId = (Long) request.getSession().getAttribute("userId");
                OrderSubmitRequest submitRequest = JsonUtil.fromJson(request.getReader(), OrderSubmitRequest.class);
                ServletUtil.writeJson(response, ApiResponse.ok("下单成功", orderService.submitOrder(userId, submitRequest)));
                return;
            }
            ServletUtil.writeError(response, HttpServletResponse.SC_NOT_FOUND, "接口不存在");
        } catch (IllegalArgumentException e) {
            ServletUtil.writeError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            ServletUtil.writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
}
