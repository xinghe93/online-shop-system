package com.xinghe.shop.service;

import com.xinghe.shop.dto.PageResult;
import com.xinghe.shop.entity.Product;

public interface ProductService {
    PageResult<Product> listProducts(int page, int pageSize, String keyword, String category);

    Product getProduct(Long id);
}
