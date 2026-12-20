package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 结算预览结果。
 */
@Getter
@Setter
public class CheckoutPreviewVO {

    /** 按商家拆分的结算分组。 */
    private List<CheckoutGroupVO> groups;

    /** 商品合计金额，元，保留两位小数。 */
    private String totalAmount;
}
