package com.xinghe.shop.service;

import com.xinghe.shop.dto.OrderSubmitRequest;
import com.xinghe.shop.dto.PageResult;
import com.xinghe.shop.entity.Order;

public interface OrderService {
    Order submitOrder(Long userId, OrderSubmitRequest request);

    PageResult<Order> listOrders(Long userId, int page, int pageSize);
}
