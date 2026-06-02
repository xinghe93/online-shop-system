package com.xinghe.shop.dao;

import com.xinghe.shop.entity.User;

import java.sql.SQLException;

public interface UserDao {
    User findByUsername(String username) throws SQLException;

    User findById(Long id) throws SQLException;

    long insert(User user) throws SQLException;
}
