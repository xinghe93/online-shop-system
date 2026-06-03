package com.xinghe.shop.service.impl;

import com.xinghe.shop.dao.CartDao;
import com.xinghe.shop.dao.ProductDao;
import com.xinghe.shop.dao.impl.CartDaoImpl;
import com.xinghe.shop.dao.impl.ProductDaoImpl;
import com.xinghe.shop.dto.CartSummary;
import com.xinghe.shop.dto.PageResult;
import com.xinghe.shop.entity.CartItem;
import com.xinghe.shop.entity.Product;
import com.xinghe.shop.service.CartService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class CartServiceImpl implements CartService {
    private final CartDao cartDao = new CartDaoImpl();
    private final ProductDao productDao = new ProductDaoImpl();

    @Override
    public void addToCart(Long userId, Long productId, int quantity) {
        ensureUser(userId);
        ensurePositive(quantity, "商品数量必须大于 0");
        try {
            Product product = productDao.findById(productId);
            if (product == null) {
                throw new IllegalArgumentException("商品不存在或已下架");
            }
            CartItem oldItem = cartDao.findByUserAndProduct(userId, productId);
            int newQuantity = quantity + (oldItem == null ? 0 : oldItem.getQuantity());
            ensureStock(product, newQuantity);
            if (oldItem == null) {
                cartDao.insert(userId, productId, quantity);
            } else {
                cartDao.updateQuantity(oldItem.getId(), newQuantity);
            }
        } catch (SQLException e) {
            throw new RuntimeException("加入购物车失败", e);
        }
    }

    @Override
    public void updateQuantity(Long userId, Long cartItemId, int quantity) {
        ensureUser(userId);
        ensurePositive(cartItemId == null ? 0 : cartItemId, "购物车项不能为空");
        ensurePositive(quantity, "商品数量必须大于 0");
        try {
            CartItem item = cartDao.findByIdAndUser(cartItemId, userId);
            if (item == null) {
                throw new IllegalArgumentException("购物车商品不存在");
            }
            Product product = productDao.findById(item.getProductId());
            ensureStock(product, quantity);
            cartDao.updateQuantity(cartItemId, quantity);
        } catch (SQLException e) {
            throw new RuntimeException("修改购物车数量失败", e);
        }
    }

    @Override
    public void deleteItem(Long userId, Long cartItemId) {
        ensureUser(userId);
        ensurePositive(cartItemId == null ? 0 : cartItemId, "购物车项不能为空");
        try {
            cartDao.delete(userId, cartItemId);
        } catch (SQLException e) {
            throw new RuntimeException("删除购物车商品失败", e);
        }
    }

    @Override
    public CartSummary listCart(Long userId, int page, int pageSize) {
        ensureUser(userId);
        int safePage = Math.max(page, 1);
        int safePageSize = Math.min(Math.max(pageSize, 1), 50);
        int offset = (safePage - 1) * safePageSize;
        try {
            long total = cartDao.countByUser(userId);
            List<CartItem> items = cartDao.findPageByUser(userId, offset, safePageSize);
            BigDecimal totalAmount = cartDao.sumAmountByUser(userId);
            return new CartSummary(new PageResult<>(items, safePage, safePageSize, total), totalAmount);
        } catch (SQLException e) {
            throw new RuntimeException("查询购物车失败", e);
        }
    }

    @Override
    public long countCart(Long userId) {
        ensureUser(userId);
        try {
            return cartDao.countByUser(userId);
        } catch (SQLException e) {
            throw new RuntimeException("查询购物车数量失败", e);
        }
    }

    private void ensureUser(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("请先登录");
        }
    }

    private void ensurePositive(long value, String message) {
        if (value <= 0) {
            throw new IllegalArgumentException(message);
        }
    }

    private void ensureStock(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("商品不存在或已下架");
        }
        if (product.getStock() < quantity) {
            throw new IllegalArgumentException("商品库存不足");
        }
    }
}
