package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 订单商品快照，明细小计按单价乘数量计算（{@code order_item}）。
 */
@Getter
@Setter
public class OrderItem {

    /** 订单明细 ID。 */
    private Long id;

    /** 订单 ID。 */
    private Long orderId;

    /** 商品 ID。 */
    private Long productId;

    /** 成交时商品名称快照。 */
    private String productTitle;

    /** 成交时商品封面快照，可为空。 */
    private String productCover;

    /** 成交时商品单价。 */
    private BigDecimal unitPrice;

    /** 成交数量。 */
    private Integer quantity;
}
