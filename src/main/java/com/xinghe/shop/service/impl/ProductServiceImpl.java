package com.xinghe.shop.service.impl;

import com.xinghe.shop.dao.ProductDao;
import com.xinghe.shop.dao.impl.ProductDaoImpl;
import com.xinghe.shop.dto.PageResult;
import com.xinghe.shop.entity.Product;
import com.xinghe.shop.service.ProductService;

import java.sql.SQLException;
import java.util.List;

public class ProductServiceImpl implements ProductService {
    private final ProductDao productDao = new ProductDaoImpl();

    @Override
    public PageResult<Product> listProducts(int page, int pageSize, String keyword, String category) {
        int safePage = Math.max(page, 1);
        int safePageSize = Math.min(Math.max(pageSize, 1), 50);
        int offset = (safePage - 1) * safePageSize;
        try {
            long total = productDao.count(keyword, category);
            List<Product> products = productDao.findPage(offset, safePageSize, keyword, category);
            return new PageResult<>(products, safePage, safePageSize, total);
        } catch (SQLException e) {
            throw new RuntimeException("查询商品列表失败", e);
        }
    }

    @Override
    public Product getProduct(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("商品编号不能为空");
        }
        try {
            Product product = productDao.findById(id);
            if (product == null) {
                throw new IllegalArgumentException("商品不存在或已下架");
            }
            return product;
        } catch (SQLException e) {
            throw new RuntimeException("查询商品详情失败", e);
        }
    }
}
