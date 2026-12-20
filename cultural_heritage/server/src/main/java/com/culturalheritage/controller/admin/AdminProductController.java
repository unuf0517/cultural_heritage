package com.culturalheritage.controller.admin;

import com.culturalheritage.dto.AdminProductPageQueryDTO;
import com.culturalheritage.dto.CategoryStatusDTO;
import com.culturalheritage.dto.ProductAuditDTO;
import com.culturalheritage.dto.ProductCategoryPageQueryDTO;
import com.culturalheritage.dto.ProductCategorySaveDTO;
import com.culturalheritage.dto.ProductCreateDTO;
import com.culturalheritage.dto.ProductStatusDTO;
import com.culturalheritage.dto.ProductUpdateDTO;
import com.culturalheritage.dto.StockAdjustmentDTO;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.result.Result;
import com.culturalheritage.service.AdminProductService;
import com.culturalheritage.vo.AdminProductVO;
import com.culturalheritage.vo.ProductCategoryVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端商品分类、商品、审核和库存接口。
 */
@RestController
public class AdminProductController {
    private final AdminProductService service;

    public AdminProductController(AdminProductService service) {
        this.service = service;
    }

    /**
     * 分页查询商品分类。
     *
     * @param token 管理端 Bearer 请求头
     * @param query 分类名称、状态和分页条件
     * @return 分类分页
     */
    @GetMapping("/admin/product-categories")
    public Result<PageResult> categories(@RequestHeader(name = "Authorization", required = false) String token,
                                         ProductCategoryPageQueryDTO query) {
        return Result.success(service.categories(token, query));
    }

    /**
     * 新增商品分类。
     *
     * @param token 管理端 Bearer 请求头
     * @param request 分类名称和状态
     * @return 新分类
     */
    @PostMapping("/admin/product-categories")
    public Result<ProductCategoryVO> createCategory(
            @RequestHeader(name = "Authorization", required = false) String token,
            @RequestBody ProductCategorySaveDTO request) {
        return Result.success(service.createCategory(token, request));
    }

    /**
     * 查看商品分类详情。
     *
     * @param token 管理端 Bearer 请求头
     * @param categoryId 分类 ID
     * @return 分类详情
     */
    @GetMapping("/admin/product-categories/{categoryId}")
    public Result<ProductCategoryVO> category(@RequestHeader(name = "Authorization", required = false) String token,
                                              @PathVariable long categoryId) {
        return Result.success(service.category(token, categoryId));
    }

    /**
     * 修改商品分类。
     *
     * @param token 管理端 Bearer 请求头
     * @param categoryId 分类 ID
     * @param request 分类名称和状态
     * @return 更新后的分类
     */
    @PutMapping("/admin/product-categories/{categoryId}")
    public Result<ProductCategoryVO> updateCategory(
            @RequestHeader(name = "Authorization", required = false) String token,
            @PathVariable long categoryId, @RequestBody ProductCategorySaveDTO request) {
        return Result.success(service.updateCategory(token, categoryId, request));
    }

    /**
     * 软删除商品分类。
     *
     * @param token 管理端 Bearer 请求头
     * @param categoryId 分类 ID
     * @return 删除结果
     */
    @DeleteMapping("/admin/product-categories/{categoryId}")
    public Result<Void> deleteCategory(@RequestHeader(name = "Authorization", required = false) String token,
                                       @PathVariable long categoryId) {
        service.deleteCategory(token, categoryId);
        return Result.success();
    }

    /**
     * 切换分类启用状态。
     *
     * @param token 管理端 Bearer 请求头
     * @param categoryId 分类 ID
     * @param request 目标状态
     * @return 更新后的分类
     */
    @PutMapping("/admin/product-categories/{categoryId}/status")
    public Result<ProductCategoryVO> categoryStatus(
            @RequestHeader(name = "Authorization", required = false) String token,
            @PathVariable long categoryId, @RequestBody CategoryStatusDTO request) {
        return Result.success(service.categoryStatus(token, categoryId, request));
    }

    /**
     * 组合筛选并分页查询平台商品。
     *
     * @param token 管理端 Bearer 请求头
     * @param query 商品筛选和分页条件
     * @return 商品分页
     */
    @GetMapping("/admin/products")
    public Result<PageResult> list(@RequestHeader(name = "Authorization", required = false) String token,
                                   AdminProductPageQueryDTO query) {
        return Result.success(service.list(token, query));
    }

    /**
     * 新增平台自营商品。
     *
     * @param token 管理端 Bearer 请求头
     * @param request 商品内容和初始库存
     * @return 新商品
     */
    @PostMapping("/admin/products")
    public Result<AdminProductVO> create(@RequestHeader(name = "Authorization", required = false) String token,
                                         @RequestBody ProductCreateDTO request) {
        return Result.success(service.create(token, request));
    }

    /**
     * 查看后台商品详情。
     *
     * @param token 管理端 Bearer 请求头
     * @param productId 商品 ID
     * @return 商品详情
     */
    @GetMapping("/admin/products/{productId}")
    public Result<AdminProductVO> detail(@RequestHeader(name = "Authorization", required = false) String token,
                                         @PathVariable long productId) {
        return Result.success(service.detail(token, productId));
    }

    /**
     * 修改商品资料。
     *
     * @param token 管理端 Bearer 请求头
     * @param productId 商品 ID
     * @param request 商品资料
     * @return 更新后的商品
     */
    @PutMapping("/admin/products/{productId}")
    public Result<AdminProductVO> update(@RequestHeader(name = "Authorization", required = false) String token,
                                         @PathVariable long productId, @RequestBody ProductUpdateDTO request) {
        return Result.success(service.update(token, productId, request));
    }

    /**
     * 软删除商品。
     *
     * @param token 管理端 Bearer 请求头
     * @param productId 商品 ID
     * @return 删除结果
     */
    @DeleteMapping("/admin/products/{productId}")
    public Result<Void> delete(@RequestHeader(name = "Authorization", required = false) String token,
                               @PathVariable long productId) {
        service.delete(token, productId);
        return Result.success();
    }

    /**
     * 上架或下架商品。
     *
     * @param token 管理端 Bearer 请求头
     * @param productId 商品 ID
     * @param request 目标销售状态
     * @return 更新后的商品
     */
    @PutMapping("/admin/products/{productId}/status")
    public Result<AdminProductVO> status(@RequestHeader(name = "Authorization", required = false) String token,
                                         @PathVariable long productId, @RequestBody ProductStatusDTO request) {
        return Result.success(service.status(token, productId, request));
    }

    /**
     * 审核待审商品。
     *
     * @param token 管理端 Bearer 请求头
     * @param productId 商品 ID
     * @param request 审核结论和拒绝原因
     * @return 更新后的商品
     */
    @PutMapping("/admin/products/{productId}/audit")
    public Result<AdminProductVO> audit(@RequestHeader(name = "Authorization", required = false) String token,
                                        @PathVariable long productId, @RequestBody ProductAuditDTO request) {
        return Result.success(service.audit(token, productId, request));
    }

    /**
     * 按非零增量调整商品库存。
     *
     * @param token 管理端 Bearer 请求头
     * @param productId 商品 ID
     * @param request 库存增量
     * @return 更新后的商品
     */
    @PostMapping("/admin/products/{productId}/stock-adjustments")
    public Result<AdminProductVO> stock(@RequestHeader(name = "Authorization", required = false) String token,
                                        @PathVariable long productId, @RequestBody StockAdjustmentDTO request) {
        return Result.success(service.stock(token, productId, request));
    }
}
