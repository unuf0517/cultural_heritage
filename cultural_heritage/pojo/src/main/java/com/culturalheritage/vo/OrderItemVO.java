package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 成交商品快照。
 */
@Getter
@Setter
public class OrderItemVO {

    /** 订单明细 ID。 */
    private String id;

    /** 商品 ID。 */
    private String productId;

    /** 成交时的商品名称，最多 200 个字符。 */
    private String productTitle;

    /** 成交时商品封面，最多 512 个字符。可为空。 */
    private String productCover;

    /** 成交单价，元，整数部分最多 10 位，保留两位小数。 */
    private String unitPrice;

    /** 购买数量，≥ 1。 */
    private Integer quantity;

    /** 明细小计，单价乘数量，元，保留两位小数。 */
    private String subtotal;

    /** 该明细是否已评价。 */
    private Boolean reviewed;
}
