package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 按商家分组的预览结果。
 */
@Getter
@Setter
public class CheckoutGroupVO {

    /** 商家账号 ID。 */
    private String merchantId;

    /** 商品明细。 */
    private List<CheckoutItemVO> items;

    /** 本商家商品合计，元，保留两位小数。 */
    private String totalAmount;
}
