package com.culturalheritage.service;

import com.culturalheritage.auth.AccountIdentity;
import com.culturalheritage.dto.DashboardQueryDTO;
import com.culturalheritage.mapper.DashboardAdminMapper;
import com.culturalheritage.mapper.projection.DailyAggregate;
import com.culturalheritage.service.support.AdminValues;
import com.culturalheritage.vo.DailyTrendVO;
import com.culturalheritage.vo.DashboardVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端全站用户、商品、订单及销售趋势统计。
 */
@Service
public class AdminDashboardService {
    private final LoginService login;
    private final DashboardAdminMapper dashboard;

    public AdminDashboardService(LoginService login, DashboardAdminMapper dashboard) {
        this.login = login;
        this.dashboard = dashboard;
    }

    /**
     * 汇总日期范围内的全站经营数据，按付款日计收入、退款日计退款。
     *
     * @param header 管理端 Bearer 请求头
     * @param request 可选日期范围
     * @return 全站看板
     */
    public DashboardVO summary(String header, DashboardQueryDTO request) {
        AccountIdentity admin = login.requireAdmin(header, "dashboard:read");
        if (!login.hasPermission(admin, "dashboard:overview")) {
            throw AdminValues.forbidden("查看全站看板需要 dashboard:overview 权限");
        }
        LocalDate today = LocalDate.now(AdminValues.ZONE);
        LocalDate to = request == null || request.getTo() == null ? today : request.getTo();
        LocalDate from = request == null || request.getFrom() == null ? to.minusDays(6) : request.getFrom();
        if (from.isAfter(to)) {
            throw AdminValues.bad("开始日期不能晚于结束日期");
        }
        if (ChronoUnit.DAYS.between(from, to) + 1 > 366) {
            throw AdminValues.bad("查询范围不能超过 366 天");
        }
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.plusDays(1).atStartOfDay();
        Map<LocalDate, long[]> orderCounts = new LinkedHashMap<>();
        Map<LocalDate, BigDecimal> paid = new LinkedHashMap<>();
        Map<LocalDate, BigDecimal> refunded = new LinkedHashMap<>();
        for (DailyAggregate row : dashboard.aggregatePaid(start, end)) {
            orderCounts.put(row.getDate(), new long[]{row.getOrderCount() == null ? 0 : row.getOrderCount()});
            paid.put(row.getDate(), row.getPaidAmount() == null ? BigDecimal.ZERO : row.getPaidAmount());
        }
        for (DailyAggregate row : dashboard.aggregateRefunded(start, end)) {
            refunded.put(row.getDate(), row.getRefundedAmount() == null ? BigDecimal.ZERO : row.getRefundedAmount());
        }
        List<DailyTrendVO> trend = new ArrayList<>();
        long totalOrders = 0;
        BigDecimal totalPaid = zero();
        BigDecimal totalRefunded = zero();
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            long count = orderCounts.containsKey(day) ? orderCounts.get(day)[0] : 0;
            BigDecimal dayPaid = paid.getOrDefault(day, zero());
            BigDecimal dayRefunded = refunded.getOrDefault(day, zero());
            DailyTrendVO row = new DailyTrendVO();
            row.setDate(day);
            row.setOrderCount(count);
            row.setPaidAmount(AdminValues.money(dayPaid));
            row.setRefundedAmount(AdminValues.money(dayRefunded));
            row.setNetSales(AdminValues.money(dayPaid.subtract(dayRefunded)));
            trend.add(row);
            totalOrders += count;
            totalPaid = totalPaid.add(dayPaid);
            totalRefunded = totalRefunded.add(dayRefunded);
        }
        DashboardVO result = new DashboardVO();
        result.setUserCount(dashboard.countUsers());
        result.setOrderCount(totalOrders);
        result.setProductCount(dashboard.countProducts());
        result.setPaidAmount(AdminValues.money(totalPaid));
        result.setRefundedAmount(AdminValues.money(totalRefunded));
        result.setNetSales(AdminValues.money(totalPaid.subtract(totalRefunded)));
        result.setTrend(trend);
        return result;
    }

    private static BigDecimal zero() {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }
}
