package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 售后办结。
 */
@Getter
@Setter
public class AfterSaleResolveDTO {

    /** 换货办结时必填，退款时省略，最多 100 个字符。 */
    private String exchangeLogisticsNo;
}
