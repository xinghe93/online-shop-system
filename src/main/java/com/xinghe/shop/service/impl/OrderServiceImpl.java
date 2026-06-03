package com.xinghe.shop.service.impl;

import com.xinghe.shop.dao.OrderDao;
import com.xinghe.shop.dao.impl.OrderDaoImpl;
import com.xinghe.shop.dto.OrderSubmitRequest;
import com.xinghe.shop.dto.PageResult;
import com.xinghe.shop.entity.Order;
import com.xinghe.shop.service.OrderService;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class OrderServiceImpl implements OrderService {
    private static final DateTimeFormatter ORDER_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private final OrderDao orderDao = new OrderDaoImpl();

    @Override
    public Order submitOrder(Long userId, OrderSubmitRequest request) {
        ensureUser(userId);
        normalizeAndValidate(request);
        try {
            return orderDao.submit(userId, request, generateOrderNo());
        } catch (SQLException e) {
            throw new RuntimeException("提交订单失败", e);
        }
    }

    @Override
    public PageResult<Order> listOrders(Long userId, int page, int pageSize) {
        ensureUser(userId);
        int safePage = Math.max(page, 1);
        int safePageSize = Math.min(Math.max(pageSize, 1), 50);
        int offset = (safePage - 1) * safePageSize;
        try {
            long total = orderDao.countByUser(userId);
            List<Order> orders = orderDao.findPageByUser(userId, offset, safePageSize);
            return new PageResult<>(orders, safePage, safePageSize, total);
        } catch (SQLException e) {
            throw new RuntimeException("查询订单失败", e);
        }
    }

    private void ensureUser(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("请先登录");
        }
    }

    private void normalizeAndValidate(OrderSubmitRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("订单信息不能为空");
        }
        if (request.getCartItemIds() == null || request.getCartItemIds().isEmpty()) {
            throw new IllegalArgumentException("请选择要结算的商品");
        }
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        for (Long id : request.getCartItemIds()) {
            if (id != null && id > 0) {
                ids.add(id);
            }
        }
        if (ids.isEmpty()) {
            throw new IllegalArgumentException("请选择要结算的商品");
        }
        request.setCartItemIds(new ArrayList<>(ids));

        if (isBlank(request.getContact()) || isBlank(request.getPhone()) || isBlank(request.getAddress())) {
            throw new IllegalArgumentException("请填写完整的收货信息");
        }
        request.setContact(request.getContact().trim());
        request.setPhone(request.getPhone().trim());
        request.setAddress(request.getAddress().trim());
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String generateOrderNo() {
        int suffix = ThreadLocalRandom.current().nextInt(1000, 10000);
        return "ORD" + LocalDateTime.now().format(ORDER_NO_FORMATTER) + suffix;
    }
}
