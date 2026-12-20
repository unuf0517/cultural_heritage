package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 预览商品明细。
 */
@Getter
@Setter
public class CheckoutItemVO {

    /** 商品 ID。 */
    private String productId;

    /** 商品名称，最多 200 个字符。 */
    private String productTitle;

    /** 当前商品单价，元，整数部分最多 10 位，保留两位小数。 */
    private String unitPrice;

    /** 购买数量，≥ 1。 */
    private Integer quantity;

    /** 明细小计，单价乘数量，元，保留两位小数。 */
    private String subtotal;
}
