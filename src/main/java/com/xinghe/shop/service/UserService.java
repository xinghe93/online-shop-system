package com.xinghe.shop.service;

import com.xinghe.shop.entity.User;

public interface UserService {
    User login(String username, String password);

    User register(User user);
}
