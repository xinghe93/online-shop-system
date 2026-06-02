package com.xinghe.shop.dao;

import com.xinghe.shop.entity.CartItem;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public interface CartDao {
    CartItem findByUserAndProduct(Long userId, Long productId) throws SQLException;

    CartItem findByIdAndUser(Long cartItemId, Long userId) throws SQLException;

    void insert(Long userId, Long productId, int quantity) throws SQLException;

    void updateQuantity(Long id, int quantity) throws SQLException;

    void delete(Long userId, Long cartItemId) throws SQLException;

    List<CartItem> findPageByUser(Long userId, int offset, int pageSize) throws SQLException;

    long countByUser(Long userId) throws SQLException;

    BigDecimal sumAmountByUser(Long userId) throws SQLException;
}
