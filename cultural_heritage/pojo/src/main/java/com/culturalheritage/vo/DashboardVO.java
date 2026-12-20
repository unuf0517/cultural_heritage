package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 经营汇总与趋势。
 */
@Getter
@Setter
public class DashboardVO {

    /** 平台用户数，商家查询时为 null，≥ 0。可为空。 */
    private Long userCount;

    /** 订单数，按订单计数，≥ 0。 */
    private Long orderCount;

    /** 商品数，≥ 0。 */
    private Long productCount;

    /** 实际支付金额，元，保留两位小数。 */
    private String paidAmount;

    /** 已退款金额，元，保留两位小数。 */
    private String refundedAmount;

    /** 净销售额，支付金额减退款金额，可为负数，元，保留两位小数。 */
    private String netSales;

    /** 每日统计，按日期升序，空缺日期补零。 */
    private List<DailyTrendVO> trend;
}
