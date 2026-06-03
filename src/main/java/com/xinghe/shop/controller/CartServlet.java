package com.xinghe.shop.controller;

import com.xinghe.shop.dto.ApiResponse;
import com.xinghe.shop.dto.CartRequest;
import com.xinghe.shop.service.CartService;
import com.xinghe.shop.service.impl.CartServiceImpl;
import com.xinghe.shop.util.JsonUtil;
import com.xinghe.shop.util.ServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class CartServlet extends HttpServlet {
    private final CartService cartService = new CartServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getPathInfo();
        try {
            if ("/count".equals(path)) {
                Long userId = (Long) request.getSession().getAttribute("userId");
                ServletUtil.writeJson(response, ApiResponse.ok(cartService.countCart(userId)));
                return;
            }
            if (path == null || "/list".equals(path)) {
                Long userId = (Long) request.getSession().getAttribute("userId");
                int page = ServletUtil.getInt(request.getParameter("page"), 1);
                int pageSize = ServletUtil.getInt(request.getParameter("pageSize"), 8);
                ServletUtil.writeJson(response, ApiResponse.ok(cartService.listCart(userId, page, pageSize)));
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
        Long userId = (Long) request.getSession().getAttribute("userId");
        try {
            CartRequest cartRequest = readCartRequest(request);
            if ("/add".equals(path)) {
                cartService.addToCart(userId, cartRequest.getProductId(), safeQuantity(cartRequest.getQuantity(), 1));
                ServletUtil.writeJson(response, ApiResponse.ok("已加入购物车", null));
                return;
            }
            if ("/update".equals(path)) {
                cartService.updateQuantity(userId, cartRequest.getCartItemId(), safeQuantity(cartRequest.getQuantity(), 1));
                ServletUtil.writeJson(response, ApiResponse.ok("购物车数量已更新", null));
                return;
            }
            if ("/delete".equals(path)) {
                cartService.deleteItem(userId, cartRequest.getCartItemId());
                ServletUtil.writeJson(response, ApiResponse.ok("购物车商品已删除", null));
                return;
            }
            ServletUtil.writeError(response, HttpServletResponse.SC_NOT_FOUND, "接口不存在");
        } catch (IllegalArgumentException e) {
            ServletUtil.writeError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            ServletUtil.writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    private CartRequest readCartRequest(HttpServletRequest request) throws IOException {
        if (request.getContentType() != null && request.getContentType().contains("application/json")) {
            return JsonUtil.fromJson(request.getReader(), CartRequest.class);
        }
        CartRequest cartRequest = new CartRequest();
        cartRequest.setProductId(ServletUtil.getLong(request.getParameter("productId"), 0));
        cartRequest.setCartItemId(ServletUtil.getLong(request.getParameter("cartItemId"), 0));
        cartRequest.setQuantity(ServletUtil.getInt(request.getParameter("quantity"), 1));
        return cartRequest;
    }

    private int safeQuantity(Integer quantity, int defaultValue) {
        return quantity == null ? defaultValue : quantity;
    }
}
