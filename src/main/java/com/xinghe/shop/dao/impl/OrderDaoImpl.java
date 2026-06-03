package com.xinghe.shop.dao.impl;

import com.xinghe.shop.dao.OrderDao;
import com.xinghe.shop.dto.OrderSubmitRequest;
import com.xinghe.shop.entity.CartItem;
import com.xinghe.shop.entity.Order;
import com.xinghe.shop.entity.OrderItem;
import com.xinghe.shop.util.JdbcUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

public class OrderDaoImpl implements OrderDao {
    @Override
    public Order submit(Long userId, OrderSubmitRequest request, String orderNo) throws SQLException {
        Connection connection = null;
        try {
            connection = JdbcUtil.getConnection();
            connection.setAutoCommit(false);

            List<CartItem> cartItems = findCartItemsForUpdate(connection, userId, request.getCartItemIds());
            if (cartItems.size() != request.getCartItemIds().size()) {
                throw new IllegalArgumentException("部分商品已不在购物车中");
            }

            BigDecimal totalAmount = BigDecimal.ZERO;
            for (CartItem item : cartItems) {
                if (item.getProductStock() < item.getQuantity()) {
                    throw new IllegalArgumentException("商品「" + item.getProductName() + "」库存不足");
                }
                totalAmount = totalAmount.add(item.getSubtotal());
            }

            long orderId = insertOrder(connection, userId, request, orderNo, totalAmount);
            insertOrderItems(connection, orderId, cartItems);
            decreaseProductStock(connection, cartItems);
            deleteCartItems(connection, userId, request.getCartItemIds());

            connection.commit();
            return findById(connection, orderId);
        } catch (SQLException | RuntimeException e) {
            rollback(connection);
            throw e;
        } finally {
            closeConnection(connection);
        }
    }

    @Override
    public List<Order> findPageByUser(Long userId, int offset, int pageSize) throws SQLException {
        String sql = """
                SELECT *
                FROM orders
                WHERE user_id = ?
                ORDER BY created_at DESC
                LIMIT ? OFFSET ?
                """;

        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = JdbcUtil.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setLong(1, userId);
            statement.setInt(2, pageSize);
            statement.setInt(3, offset);
            resultSet = statement.executeQuery();
            List<Order> orders = new ArrayList<>();
            while (resultSet.next()) {
                orders.add(mapOrder(resultSet));
            }
            attachItems(connection, orders);
            return orders;
        } finally {
            JdbcUtil.close(resultSet, statement, connection);
        }
    }

    @Override
    public long countByUser(Long userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders WHERE user_id = ?";
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = JdbcUtil.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setLong(1, userId);
            resultSet = statement.executeQuery();
            resultSet.next();
            return resultSet.getLong(1);
        } finally {
            JdbcUtil.close(resultSet, statement, connection);
        }
    }

    private List<CartItem> findCartItemsForUpdate(Connection connection, Long userId, List<Long> cartItemIds) throws SQLException {
        String sql = """
                SELECT ci.*, p.name AS product_name, p.image_url AS product_image_url,
                       p.price AS product_price, p.stock AS product_stock,
                       p.price * ci.quantity AS subtotal
                FROM cart ci
                INNER JOIN product p ON ci.product_id = p.id
                WHERE ci.user_id = ? AND ci.id IN (%s)
                FOR UPDATE
                """.formatted(placeholders(cartItemIds.size()));
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            statement = connection.prepareStatement(sql);
            statement.setLong(1, userId);
            for (int i = 0; i < cartItemIds.size(); i++) {
                statement.setLong(i + 2, cartItemIds.get(i));
            }
            resultSet = statement.executeQuery();
            List<CartItem> items = new ArrayList<>();
            while (resultSet.next()) {
                items.add(mapCartItem(resultSet));
            }
            return items;
        } finally {
            JdbcUtil.close(resultSet, statement, null);
        }
    }

    private long insertOrder(Connection connection, Long userId, OrderSubmitRequest request, String orderNo, BigDecimal totalAmount) throws SQLException {
        String sql = """
                INSERT INTO orders (order_no, user_id, total_amount, contact, phone, address)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        PreparedStatement statement = null;
        ResultSet keys = null;
        try {
            statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, orderNo);
            statement.setLong(2, userId);
            statement.setBigDecimal(3, totalAmount);
            statement.setString(4, request.getContact());
            statement.setString(5, request.getPhone());
            statement.setString(6, request.getAddress());
            statement.executeUpdate();
            keys = statement.getGeneratedKeys();
            if (!keys.next()) {
                throw new SQLException("创建订单失败");
            }
            return keys.getLong(1);
        } finally {
            JdbcUtil.close(keys, statement, null);
        }
    }

    private void insertOrderItems(Connection connection, long orderId, List<CartItem> cartItems) throws SQLException {
        String sql = """
                INSERT INTO order_item
                  (order_id, product_id, product_name, product_image_url, product_price, quantity, subtotal)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        PreparedStatement statement = null;
        try {
            statement = connection.prepareStatement(sql);
            for (CartItem item : cartItems) {
                statement.setLong(1, orderId);
                statement.setLong(2, item.getProductId());
                statement.setString(3, item.getProductName());
                statement.setString(4, item.getProductImageUrl());
                statement.setBigDecimal(5, item.getProductPrice());
                statement.setInt(6, item.getQuantity());
                statement.setBigDecimal(7, item.getSubtotal());
                statement.addBatch();
            }
            statement.executeBatch();
        } finally {
            JdbcUtil.close(null, statement, null);
        }
    }

    private void decreaseProductStock(Connection connection, List<CartItem> cartItems) throws SQLException {
        String sql = "UPDATE product SET stock = stock - ? WHERE id = ? AND stock >= ?";
        PreparedStatement statement = null;
        try {
            statement = connection.prepareStatement(sql);
            for (CartItem item : cartItems) {
                statement.setInt(1, item.getQuantity());
                statement.setLong(2, item.getProductId());
                statement.setInt(3, item.getQuantity());
                int updated = statement.executeUpdate();
                if (updated != 1) {
                    throw new IllegalArgumentException("商品「" + item.getProductName() + "」库存不足");
                }
            }
        } finally {
            JdbcUtil.close(null, statement, null);
        }
    }

    private void deleteCartItems(Connection connection, Long userId, List<Long> cartItemIds) throws SQLException {
        String sql = "DELETE FROM cart WHERE user_id = ? AND id IN (" + placeholders(cartItemIds.size()) + ")";
        PreparedStatement statement = null;
        try {
            statement = connection.prepareStatement(sql);
            statement.setLong(1, userId);
            for (int i = 0; i < cartItemIds.size(); i++) {
                statement.setLong(i + 2, cartItemIds.get(i));
            }
            statement.executeUpdate();
        } finally {
            JdbcUtil.close(null, statement, null);
        }
    }

    private Order findById(Connection connection, long orderId) throws SQLException {
        String sql = "SELECT * FROM orders WHERE id = ?";
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            statement = connection.prepareStatement(sql);
            statement.setLong(1, orderId);
            resultSet = statement.executeQuery();
            if (!resultSet.next()) {
                return null;
            }
            Order order = mapOrder(resultSet);
            order.setItems(findItemsByOrderId(connection, orderId));
            return order;
        } finally {
            JdbcUtil.close(resultSet, statement, null);
        }
    }

    private void attachItems(Connection connection, List<Order> orders) throws SQLException {
        if (orders.isEmpty()) {
            return;
        }
        Map<Long, Order> orderMap = new LinkedHashMap<>();
        for (Order order : orders) {
            order.setItems(new ArrayList<>());
            orderMap.put(order.getId(), order);
        }

        String sql = "SELECT * FROM order_item WHERE order_id IN (" + placeholders(orders.size()) + ") ORDER BY id";
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            statement = connection.prepareStatement(sql);
            int index = 1;
            for (Order order : orders) {
                statement.setLong(index++, order.getId());
            }
            resultSet = statement.executeQuery();
            while (resultSet.next()) {
                OrderItem item = mapOrderItem(resultSet);
                Order order = orderMap.get(item.getOrderId());
                if (order != null) {
                    order.getItems().add(item);
                }
            }
        } finally {
            JdbcUtil.close(resultSet, statement, null);
        }
    }

    private List<OrderItem> findItemsByOrderId(Connection connection, long orderId) throws SQLException {
        String sql = "SELECT * FROM order_item WHERE order_id = ? ORDER BY id";
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            statement = connection.prepareStatement(sql);
            statement.setLong(1, orderId);
            resultSet = statement.executeQuery();
            List<OrderItem> items = new ArrayList<>();
            while (resultSet.next()) {
                items.add(mapOrderItem(resultSet));
            }
            return items;
        } finally {
            JdbcUtil.close(resultSet, statement, null);
        }
    }

    private String placeholders(int count) {
        StringJoiner joiner = new StringJoiner(",");
        for (int i = 0; i < count; i++) {
            joiner.add("?");
        }
        return joiner.toString();
    }

    private CartItem mapCartItem(ResultSet resultSet) throws SQLException {
        CartItem item = new CartItem();
        item.setId(resultSet.getLong("id"));
        item.setUserId(resultSet.getLong("user_id"));
        item.setProductId(resultSet.getLong("product_id"));
        item.setQuantity(resultSet.getInt("quantity"));
        item.setProductName(resultSet.getString("product_name"));
        item.setProductImageUrl(resultSet.getString("product_image_url"));
        item.setProductPrice(resultSet.getBigDecimal("product_price"));
        item.setProductStock(resultSet.getInt("product_stock"));
        item.setSubtotal(resultSet.getBigDecimal("subtotal"));
        return item;
    }

    private Order mapOrder(ResultSet resultSet) throws SQLException {
        Order order = new Order();
        order.setId(resultSet.getLong("id"));
        order.setOrderNo(resultSet.getString("order_no"));
        order.setUserId(resultSet.getLong("user_id"));
        order.setTotalAmount(resultSet.getBigDecimal("total_amount"));
        order.setContact(resultSet.getString("contact"));
        order.setPhone(resultSet.getString("phone"));
        order.setAddress(resultSet.getString("address"));
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        order.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        return order;
    }

    private OrderItem mapOrderItem(ResultSet resultSet) throws SQLException {
        OrderItem item = new OrderItem();
        item.setId(resultSet.getLong("id"));
        item.setOrderId(resultSet.getLong("order_id"));
        item.setProductId(resultSet.getLong("product_id"));
        item.setProductName(resultSet.getString("product_name"));
        item.setProductImageUrl(resultSet.getString("product_image_url"));
        item.setProductPrice(resultSet.getBigDecimal("product_price"));
        item.setQuantity(resultSet.getInt("quantity"));
        item.setSubtotal(resultSet.getBigDecimal("subtotal"));
        return item;
    }

    private void rollback(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.rollback();
        } catch (SQLException ignored) {
        }
    }

    private void closeConnection(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.setAutoCommit(true);
        } catch (SQLException ignored) {
        }
        JdbcUtil.release(connection);
    }
}
