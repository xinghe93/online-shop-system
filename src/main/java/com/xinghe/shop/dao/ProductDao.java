package com.xinghe.shop.dao;

import com.xinghe.shop.entity.Product;

import java.sql.SQLException;
import java.util.List;

public interface ProductDao {
    List<Product> findPage(int offset, int pageSize, String keyword, String category) throws SQLException;

    long count(String keyword, String category) throws SQLException;

    Product findById(Long id) throws SQLException;
}
