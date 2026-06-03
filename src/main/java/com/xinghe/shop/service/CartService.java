package com.xinghe.shop.service;

import com.xinghe.shop.dto.CartSummary;

public interface CartService {
    void addToCart(Long userId, Long productId, int quantity);

    void updateQuantity(Long userId, Long cartItemId, int quantity);

    void deleteItem(Long userId, Long cartItemId);

    CartSummary listCart(Long userId, int page, int pageSize);

    long countCart(Long userId);
}
