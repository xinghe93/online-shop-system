package com.xinghe.shop.dao.impl;

import com.xinghe.shop.dao.CartDao;
import com.xinghe.shop.entity.CartItem;
import com.xinghe.shop.util.JdbcUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CartDaoImpl implements CartDao {
    @Override
    public CartItem findByUserAndProduct(Long userId, Long productId) throws SQLException {
        String sql = "SELECT * FROM cart WHERE user_id = ? AND product_id = ?";
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = JdbcUtil.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setLong(1, userId);
            statement.setLong(2, productId);
            resultSet = statement.executeQuery();
            if (!resultSet.next()) {
                return null;
            }
            CartItem item = new CartItem();
            item.setId(resultSet.getLong("id"));
            item.setUserId(resultSet.getLong("user_id"));
            item.setProductId(resultSet.getLong("product_id"));
            item.setQuantity(resultSet.getInt("quantity"));
            return item;
        } finally {
            JdbcUtil.close(resultSet, statement, connection);
        }
    }

    @Override
    public CartItem findByIdAndUser(Long cartItemId, Long userId) throws SQLException {
        String sql = "SELECT * FROM cart WHERE id = ? AND user_id = ?";
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = JdbcUtil.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setLong(1, cartItemId);
            statement.setLong(2, userId);
            resultSet = statement.executeQuery();
            if (!resultSet.next()) {
                return null;
            }
            CartItem item = new CartItem();
            item.setId(resultSet.getLong("id"));
            item.setUserId(resultSet.getLong("user_id"));
            item.setProductId(resultSet.getLong("product_id"));
            item.setQuantity(resultSet.getInt("quantity"));
            return item;
        } finally {
            JdbcUtil.close(resultSet, statement, connection);
        }
    }

    @Override
    public void insert(Long userId, Long productId, int quantity) throws SQLException {
        String sql = "INSERT INTO cart (user_id, product_id, quantity) VALUES (?, ?, ?)";
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = JdbcUtil.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setLong(1, userId);
            statement.setLong(2, productId);
            statement.setInt(3, quantity);
            statement.executeUpdate();
        } finally {
            JdbcUtil.close(null, statement, connection);
        }
    }

    @Override
    public void updateQuantity(Long id, int quantity) throws SQLException {
        String sql = "UPDATE cart SET quantity = ? WHERE id = ?";
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = JdbcUtil.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setInt(1, quantity);
            statement.setLong(2, id);
            statement.executeUpdate();
        } finally {
            JdbcUtil.close(null, statement, connection);
        }
    }

    @Override
    public void delete(Long userId, Long cartItemId) throws SQLException {
        String sql = "DELETE FROM cart WHERE id = ? AND user_id = ?";
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = JdbcUtil.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setLong(1, cartItemId);
            statement.setLong(2, userId);
            statement.executeUpdate();
        } finally {
            JdbcUtil.close(null, statement, connection);
        }
    }

    @Override
    public List<CartItem> findPageByUser(Long userId, int offset, int pageSize) throws SQLException {
        String sql = """
                SELECT ci.*, p.name AS product_name, p.image_url AS product_image_url,
                       p.price AS product_price, p.stock AS product_stock,
                       p.price * ci.quantity AS subtotal
                FROM cart ci
                INNER JOIN product p ON ci.product_id = p.id
                WHERE ci.user_id = ?
                ORDER BY ci.created_at DESC, ci.id DESC
                LIMIT ? OFFSET ?
                """;
        List<CartItem> items = new ArrayList<>();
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
            while (resultSet.next()) {
                items.add(mapCartItem(resultSet));
            }
            return items;
        } finally {
            JdbcUtil.close(resultSet, statement, connection);
        }
    }

    @Override
    public long countByUser(Long userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM cart WHERE user_id = ?";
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

    @Override
    public BigDecimal sumAmountByUser(Long userId) throws SQLException {
        String sql = """
                SELECT COALESCE(SUM(p.price * ci.quantity), 0)
                FROM cart ci
                INNER JOIN product p ON ci.product_id = p.id
                WHERE ci.user_id = ?
                """;
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = JdbcUtil.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setLong(1, userId);
            resultSet = statement.executeQuery();
            resultSet.next();
            return resultSet.getBigDecimal(1);
        } finally {
            JdbcUtil.close(resultSet, statement, connection);
        }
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
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        item.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        item.setUpdatedAt(updatedAt == null ? null : updatedAt.toLocalDateTime());
        return item;
    }
}
