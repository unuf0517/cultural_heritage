package com.culturalheritage.controller.admin;

import com.culturalheritage.dto.AccountStatusDTO;
import com.culturalheritage.dto.MerchantApplicationPageQueryDTO;
import com.culturalheritage.dto.MerchantApplicationReviewDTO;
import com.culturalheritage.dto.MerchantPageQueryDTO;
import com.culturalheritage.dto.MerchantUpdateDTO;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.result.Result;
import com.culturalheritage.service.AdminMerchantService;
import com.culturalheritage.vo.MerchantApplicationVO;
import com.culturalheritage.vo.MerchantVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端商家入驻申请审批和商家账号管理接口。
 */
@RestController
public class AdminMerchantController {
    private final AdminMerchantService service;

    public AdminMerchantController(AdminMerchantService service) {
        this.service = service;
    }

    /**
     * 分页查询入驻申请。
     *
     * @param token 管理端 Bearer 请求头
     * @param query 申请筛选及分页条件
     * @return 申请分页
     */
    @GetMapping("/admin/merchant-applications")
    public Result<PageResult> applications(@RequestHeader(name = "Authorization", required = false) String token,
                                           MerchantApplicationPageQueryDTO query) {
        return Result.success(service.applications(token, query));
    }

    /**
     * 查看单个入驻申请及审批信息。
     *
     * @param token 管理端 Bearer 请求头
     * @param applicationId 申请 ID
     * @return 申请详情
     */
    @GetMapping("/admin/merchant-applications/{applicationId}")
    public Result<MerchantApplicationVO> application(
            @RequestHeader(name = "Authorization", required = false) String token,
            @PathVariable long applicationId) {
        return Result.success(service.application(token, applicationId));
    }

    /**
     * 审批待审的商家入驻申请。
     *
     * @param token 管理端 Bearer 请求头
     * @param applicationId 申请 ID
     * @param request 审批结论和拒绝原因
     * @return 更新后的申请
     */
    @PutMapping("/admin/merchant-applications/{applicationId}/review")
    public Result<MerchantApplicationVO> review(
            @RequestHeader(name = "Authorization", required = false) String token,
            @PathVariable long applicationId, @RequestBody MerchantApplicationReviewDTO request) {
        return Result.success(service.review(token, applicationId, request));
    }

    /**
     * 分页查询商家账号。
     *
     * @param token 管理端 Bearer 请求头
     * @param query 商家筛选及分页条件
     * @return 商家分页
     */
    @GetMapping("/admin/merchants")
    public Result<PageResult> merchants(@RequestHeader(name = "Authorization", required = false) String token,
                                        MerchantPageQueryDTO query) {
        return Result.success(service.merchants(token, query));
    }

    /**
     * 查看单个商家资料。
     *
     * @param token 管理端 Bearer 请求头
     * @param merchantId 商家账号 ID
     * @return 商家资料
     */
    @GetMapping("/admin/merchants/{merchantId}")
    public Result<MerchantVO> merchant(@RequestHeader(name = "Authorization", required = false) String token,
                                       @PathVariable long merchantId) {
        return Result.success(service.merchant(token, merchantId));
    }

    /**
     * 更新商家资料或分配商家角色。
     *
     * @param token 管理端 Bearer 请求头
     * @param merchantId 商家账号 ID
     * @param request 待更新资料
     * @return 更新后的商家
     */
    @PutMapping("/admin/merchants/{merchantId}")
    public Result<MerchantVO> updateMerchant(@RequestHeader(name = "Authorization", required = false) String token,
                                             @PathVariable long merchantId,
                                             @RequestBody MerchantUpdateDTO request) {
        return Result.success(service.updateMerchant(token, merchantId, request));
    }

    /**
     * 修改商家账号状态。
     *
     * @param token 管理端 Bearer 请求头
     * @param merchantId 商家账号 ID
     * @param request 目标状态
     * @return 更新后的商家
     */
    @PutMapping("/admin/merchants/{merchantId}/status")
    public Result<MerchantVO> updateMerchantStatus(
            @RequestHeader(name = "Authorization", required = false) String token,
            @PathVariable long merchantId, @RequestBody AccountStatusDTO request) {
        return Result.success(service.updateMerchantStatus(token, merchantId, request));
    }
}
