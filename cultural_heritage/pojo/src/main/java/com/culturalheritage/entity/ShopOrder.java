package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商城订单，单商家与整单退款（{@code shop_order}）。
 */
@Getter
@Setter
public class ShopOrder {

    /** 订单 ID。 */
    private Long id;

    /** 唯一业务订单号。 */
    private String orderNo;

    /** 下单用户 ID。 */
    private Long buyerId;

    /** 订单所属商家 ID。 */
    private Long merchantId;

    /** 状态，0 待支付，1 已支付，2 已发货，3 已完成，4 已关闭。 */
    private Integer status;

    /** 订单商品总额。 */
    private BigDecimal totalAmount;

    /** 原始实际支付金额。 */
    private BigDecimal paidAmount;

    /** 实际已退金额。 */
    private BigDecimal refundedAmount;

    /** 支付方式，可为空。 */
    private String paymentMethod;

    /** 下单时收货人。 */
    private String recipient;

    /** 下单时收货电话。 */
    private String recipientPhone;

    /** 下单时完整收货地址。 */
    private String recipientAddress;

    /** 买家订单备注，可为空。 */
    private String remark;

    /** 物流单号，可为空。 */
    private String logisticsNo;

    /** 支付成功时间，可为空。 */
    private LocalDateTime paidAt;

    /** 发货时间，可为空。 */
    private LocalDateTime shippedAt;

    /** 确认收货时间，可为空。 */
    private LocalDateTime completedAt;

    /** 关闭时间，可为空。 */
    private LocalDateTime closedAt;

    /** 整单退款成功时间，可为空。 */
    private LocalDateTime refundedAt;

    /** 下单时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
