package com.xinghe.shop.service.impl;

import com.xinghe.shop.dao.UserDao;
import com.xinghe.shop.dao.impl.UserDaoImpl;
import com.xinghe.shop.entity.User;
import com.xinghe.shop.service.UserService;

import java.sql.SQLException;

public class UserServiceImpl implements UserService {
    private final UserDao userDao = new UserDaoImpl();

    @Override
    public User login(String username, String password) {
        if (isBlank(username) || isBlank(password)) {
            throw new IllegalArgumentException("用户名和密码不能为空");
        }
        try {
            User user = userDao.findByUsername(username.trim());
            if (user == null || !password.equals(user.getPassword())) {
                throw new IllegalArgumentException("用户名或密码错误");
            }
            user.setPassword(null);
            return user;
        } catch (SQLException e) {
            throw new RuntimeException("登录失败", e);
        }
    }

    @Override
    public User register(User user) {
        if (user == null || isBlank(user.getUsername()) || isBlank(user.getPassword())) {
            throw new IllegalArgumentException("用户名和密码不能为空");
        }
        if (isBlank(user.getNickname())) {
            user.setNickname(user.getUsername());
        }
        try {
            if (userDao.findByUsername(user.getUsername().trim()) != null) {
                throw new IllegalArgumentException("用户名已存在");
            }
            user.setUsername(user.getUsername().trim());
            long id = userDao.insert(user);
            User created = userDao.findById(id);
            created.setPassword(null);
            return created;
        } catch (SQLException e) {
            throw new RuntimeException("注册失败", e);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
