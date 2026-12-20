package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 订单查询条件。
 */
@Getter
@Setter
public class OrderPageQueryDTO extends PageQueryDTO {

    /** 业务订单号，精确匹配，最多 40 个字符。可选。 */
    private String orderNo;

    /** 按 displayStatus 筛选，含基础状态、售后状态及已评价。可选。 */
    private Integer status;
}
