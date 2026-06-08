package com.xinghe.shop.controller;

import com.xinghe.shop.dto.ApiResponse;
import com.xinghe.shop.service.ProductService;
import com.xinghe.shop.service.impl.ProductServiceImpl;
import com.xinghe.shop.util.ServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class ProductServlet extends HttpServlet {
    private final ProductService productService = new ProductServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getPathInfo();
        try {
            if ("/detail".equals(path)) {
                long id = ServletUtil.getLong(request.getParameter("id"), 0);
                ServletUtil.writeJson(response, ApiResponse.ok(productService.getProduct(id)));
                return;
            }
            int page = ServletUtil.getInt(request.getParameter("page"), 1);
            int pageSize = ServletUtil.getInt(request.getParameter("pageSize"), 8);
            String keyword = request.getParameter("keyword");
            String category = request.getParameter("category");
            ServletUtil.writeJson(response, ApiResponse.ok(productService.listProducts(page, pageSize, keyword, category)));
        } catch (IllegalArgumentException e) {
            ServletUtil.writeError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            ServletUtil.writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
}
