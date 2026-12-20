package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * 单日经营数据。
 */
@Getter
@Setter
public class DailyTrendVO {

    /** 统计日期，YYYY-MM-DD。 */
    private LocalDate date;

    /** 订单数，按订单计数，≥ 0。 */
    private Long orderCount;

    /** 实际支付金额，元，保留两位小数。 */
    private String paidAmount;

    /** 已退款金额，元，保留两位小数。 */
    private String refundedAmount;

    /** 净销售额，支付金额减退款金额，可为负数，元，保留两位小数。 */
    private String netSales;
}
