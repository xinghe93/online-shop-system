package com.xinghe.shop.dao;

import com.xinghe.shop.dto.OrderSubmitRequest;
import com.xinghe.shop.entity.Order;

import java.sql.SQLException;
import java.util.List;

public interface OrderDao {
    Order submit(Long userId, OrderSubmitRequest request, String orderNo) throws SQLException;

    List<Order> findPageByUser(Long userId, int offset, int pageSize) throws SQLException;

    long countByUser(Long userId) throws SQLException;
}
