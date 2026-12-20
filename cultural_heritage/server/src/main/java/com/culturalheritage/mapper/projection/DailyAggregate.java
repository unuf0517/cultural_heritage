package com.culturalheritage.mapper.projection;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 数据看板的按日聚合结果。 */
@Getter
@Setter
public class DailyAggregate {
    private LocalDate date;
    private Long orderCount;
    private BigDecimal paidAmount;
    private BigDecimal refundedAmount;
}
