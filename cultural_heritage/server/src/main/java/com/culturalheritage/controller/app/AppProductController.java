package com.culturalheritage.controller.app;

import com.culturalheritage.result.Result;
import com.culturalheritage.service.AppProductService;
import com.culturalheritage.vo.ProductCategoryVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AppProductController {
    private final AppProductService service;

    public AppProductController(AppProductService service) {
        this.service = service;
    }

    @GetMapping("/app/product-categories")
    public Result<List<ProductCategoryVO>> categories() {
        return Result.success(service.categories());
    }
}
