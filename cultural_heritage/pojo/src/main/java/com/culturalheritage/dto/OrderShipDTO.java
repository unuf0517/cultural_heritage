package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 发货。
 */
@Getter
@Setter
public class OrderShipDTO {

    /** 发货物流单号，最多 100 个字符。必填。 */
    private String logisticsNo;
}
