package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * 经营汇总及每日趋势查询条件。
 */
@Getter
@Setter
public class DashboardQueryDTO {

    /** 开始日期，含当天，YYYY-MM-DD。可选。 */
    private LocalDate from;

    /** 结束日期，含当天，YYYY-MM-DD。可选。 */
    private LocalDate to;
}
