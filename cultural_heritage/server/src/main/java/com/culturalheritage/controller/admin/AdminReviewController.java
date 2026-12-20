package com.culturalheritage.controller.admin;

import com.culturalheritage.dto.ReviewPageQueryDTO;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.result.Result;
import com.culturalheritage.service.AdminReviewService;
import com.culturalheritage.vo.ProductReviewVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端商品评价查询和软删除接口。
 */
@RestController
public class AdminReviewController {
    private final AdminReviewService service;

    public AdminReviewController(AdminReviewService service) {
        this.service = service;
    }

    /**
     * 按订单号和评分分页查询评价。
     *
     * @param token 管理端 Bearer 请求头
     * @param query 订单号、评分和分页条件
     * @return 评价分页
     */
    @GetMapping("/admin/reviews")
    public Result<PageResult> list(@RequestHeader(name = "Authorization", required = false) String token,
                                   ReviewPageQueryDTO query) {
        return Result.success(service.list(token, query));
    }

    /**
     * 查看商品评价及其订单明细标识。
     *
     * @param token 管理端 Bearer 请求头
     * @param reviewId 评价 ID
     * @return 评价详情
     */
    @GetMapping("/admin/reviews/{reviewId}")
    public Result<ProductReviewVO> detail(@RequestHeader(name = "Authorization", required = false) String token,
                                          @PathVariable long reviewId) {
        return Result.success(service.detail(token, reviewId));
    }

    /**
     * 软删除违规商品评价。
     *
     * @param token 管理端 Bearer 请求头
     * @param reviewId 评价 ID
     * @return 删除结果
     */
    @DeleteMapping("/admin/reviews/{reviewId}")
    public Result<Void> delete(@RequestHeader(name = "Authorization", required = false) String token,
                               @PathVariable long reviewId) {
        service.delete(token, reviewId);
        return Result.success();
    }
}
