package com.culturalheritage.controller.admin;

import com.culturalheritage.dto.AfterSaleResolveDTO;
import com.culturalheritage.dto.AfterSaleReviewDTO;
import com.culturalheritage.dto.OrderPageQueryDTO;
import com.culturalheritage.dto.OrderShipDTO;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.result.Result;
import com.culturalheritage.service.AdminOrderService;
import com.culturalheritage.vo.AfterSaleVO;
import com.culturalheritage.vo.OrderDetailVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端订单、发货及售后接口。
 */
@RestController
public class AdminOrderController {
    private final AdminOrderService service;

    public AdminOrderController(AdminOrderService service) {
        this.service = service;
    }

    /**
     * 按订单号及展示状态分页查询平台订单。
     *
     * @param token 管理端 Bearer 请求头
     * @param query 订单筛选和分页条件
     * @return 订单分页
     */
    @GetMapping("/admin/orders")
    public Result<PageResult> list(@RequestHeader(name = "Authorization", required = false) String token,
                                   OrderPageQueryDTO query) {
        return Result.success(service.list(token, query));
    }

    /**
     * 查看平台订单详情。
     *
     * @param token 管理端 Bearer 请求头
     * @param orderId 订单 ID
     * @return 订单详情
     */
    @GetMapping("/admin/orders/{orderId}")
    public Result<OrderDetailVO> detail(@RequestHeader(name = "Authorization", required = false) String token,
                                        @PathVariable long orderId) {
        return Result.success(service.detail(token, orderId));
    }

    /**
     * 为已支付未发货订单登记物流并发货。
     *
     * @param token 管理端 Bearer 请求头
     * @param orderId 订单 ID
     * @param request 物流单号
     * @return 更新后的订单详情
     */
    @PostMapping("/admin/orders/{orderId}/ship")
    public Result<OrderDetailVO> ship(@RequestHeader(name = "Authorization", required = false) String token,
                                      @PathVariable long orderId, @RequestBody OrderShipDTO request) {
        return Result.success(service.ship(token, orderId, request));
    }

    /**
     * 查看订单的全部售后历史。
     *
     * @param token 管理端 Bearer 请求头
     * @param orderId 订单 ID
     * @return 售后历史
     */
    @GetMapping("/admin/orders/{orderId}/after-sales")
    public Result<List<AfterSaleVO>> afterSales(@RequestHeader(name = "Authorization", required = false) String token,
                                                @PathVariable long orderId) {
        return Result.success(service.afterSales(token, orderId));
    }

    /**
     * 审核待处理的整单售后申请。
     *
     * @param token 管理端 Bearer 请求头
     * @param afterSaleId 售后 ID
     * @param request 审核结论、拒绝原因和凭证
     * @return 更新后的售后
     */
    @PutMapping("/admin/after-sales/{afterSaleId}/review")
    public Result<AfterSaleVO> reviewAfterSale(
            @RequestHeader(name = "Authorization", required = false) String token,
            @PathVariable long afterSaleId, @RequestBody AfterSaleReviewDTO request) {
        return Result.success(service.reviewAfterSale(token, afterSaleId, request));
    }

    /**
     * 办结已通过的整单退款或换货申请。
     *
     * @param token 管理端 Bearer 请求头
     * @param afterSaleId 售后 ID
     * @param request 换货补发单号或空对象
     * @return 更新后的售后
     */
    @PostMapping("/admin/after-sales/{afterSaleId}/resolve")
    public Result<AfterSaleVO> resolveAfterSale(
            @RequestHeader(name = "Authorization", required = false) String token,
            @PathVariable long afterSaleId,
            @RequestBody(required = false) AfterSaleResolveDTO request) {
        return Result.success(service.resolveAfterSale(token, afterSaleId, request));
    }
}
