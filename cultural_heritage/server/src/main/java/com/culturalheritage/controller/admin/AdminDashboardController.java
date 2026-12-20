package com.culturalheritage.controller.admin;

import com.culturalheritage.dto.DashboardQueryDTO;
import com.culturalheritage.result.Result;
import com.culturalheritage.service.AdminDashboardService;
import com.culturalheritage.vo.DashboardVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端全站经营看板接口。
 */
@RestController
public class AdminDashboardController {
    private final AdminDashboardService service;

    public AdminDashboardController(AdminDashboardService service) {
        this.service = service;
    }

    /**
     * 汇总全站用户、商品、订单及每日经营趋势。
     *
     * @param token 管理端 Bearer 请求头
     * @param query 可选的开始和结束日期
     * @return 全站经营看板
     */
    @GetMapping("/admin/dashboard")
    public Result<DashboardVO> summary(@RequestHeader(name = "Authorization", required = false) String token,
                                       DashboardQueryDTO query) {
        return Result.success(service.summary(token, query));
    }
}
