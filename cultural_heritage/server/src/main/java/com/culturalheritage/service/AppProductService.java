package com.culturalheritage.service;

import com.culturalheritage.mapper.ProductAdminMapper;
import com.culturalheritage.service.support.ViewMapper;
import com.culturalheritage.vo.ProductCategoryVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppProductService {
    private final ProductAdminMapper products;

    public AppProductService(ProductAdminMapper products) {
        this.products = products;
    }

    public List<ProductCategoryVO> categories() {
        return products.findActiveCategories().stream().map(ViewMapper::category).toList();
    }
}
