package com.xinghe.shop.dao.impl;

import com.xinghe.shop.dao.ProductDao;
import com.xinghe.shop.entity.Product;
import com.xinghe.shop.util.JdbcUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ProductDaoImpl implements ProductDao {
    @Override
    public List<Product> findPage(int offset, int pageSize, String keyword) throws SQLException {
        String sql = """
                SELECT p.*, c.name AS category_name
                FROM product p
                LEFT JOIN category c ON p.category_id = c.id
                WHERE p.status = 1 AND (? IS NULL OR p.name LIKE ?)
                ORDER BY p.id DESC
                LIMIT ? OFFSET ?
                """;
        List<Product> products = new ArrayList<>();
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = JdbcUtil.getConnection();
            statement = connection.prepareStatement(sql);
            String likeKeyword = keyword == null || keyword.isBlank() ? null : "%" + keyword.trim() + "%";
            statement.setString(1, likeKeyword);
            statement.setString(2, likeKeyword);
            statement.setInt(3, pageSize);
            statement.setInt(4, offset);
            resultSet = statement.executeQuery();
            while (resultSet.next()) {
                products.add(mapProduct(resultSet));
            }
            return products;
        } finally {
            JdbcUtil.close(resultSet, statement, connection);
        }
    }

    @Override
    public long count(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM product WHERE status = 1 AND (? IS NULL OR name LIKE ?)";
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = JdbcUtil.getConnection();
            statement = connection.prepareStatement(sql);
            String likeKeyword = keyword == null || keyword.isBlank() ? null : "%" + keyword.trim() + "%";
            statement.setString(1, likeKeyword);
            statement.setString(2, likeKeyword);
            resultSet = statement.executeQuery();
            resultSet.next();
            return resultSet.getLong(1);
        } finally {
            JdbcUtil.close(resultSet, statement, connection);
        }
    }

    @Override
    public Product findById(Long id) throws SQLException {
        String sql = """
                SELECT p.*, c.name AS category_name
                FROM product p
                LEFT JOIN category c ON p.category_id = c.id
                WHERE p.id = ? AND p.status = 1
                """;
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = JdbcUtil.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setLong(1, id);
            resultSet = statement.executeQuery();
            return resultSet.next() ? mapProduct(resultSet) : null;
        } finally {
            JdbcUtil.close(resultSet, statement, connection);
        }
    }

    private Product mapProduct(ResultSet resultSet) throws SQLException {
        Product product = new Product();
        product.setId(resultSet.getLong("id"));
        long categoryId = resultSet.getLong("category_id");
        product.setCategoryId(resultSet.wasNull() ? null : categoryId);
        product.setCategoryName(resultSet.getString("category_name"));
        product.setName(resultSet.getString("name"));
        product.setDescription(resultSet.getString("description"));
        product.setImageUrl(resultSet.getString("image_url"));
        product.setPrice(resultSet.getBigDecimal("price"));
        product.setStock(resultSet.getInt("stock"));
        product.setStatus(resultSet.getInt("status"));
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        product.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        return product;
    }
}
