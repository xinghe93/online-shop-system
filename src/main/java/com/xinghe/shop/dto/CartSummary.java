package com.xinghe.shop.dto;

import com.xinghe.shop.entity.CartItem;

import java.math.BigDecimal;

public class CartSummary {
    private PageResult<CartItem> page;
    private BigDecimal totalAmount;

    public CartSummary(PageResult<CartItem> page, BigDecimal totalAmount) {
        this.page = page;
        this.totalAmount = totalAmount;
    }

    public PageResult<CartItem> getPage() {
        return page;
    }

    public void setPage(PageResult<CartItem> page) {
        this.page = page;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
