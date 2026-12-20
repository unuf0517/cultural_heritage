package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * 订单摘要。
 */
@Getter
@Setter
public class OrderVO {

    /** 订单 ID。 */
    private String id;

    /** 业务订单号，最多 40 个字符。 */
    private String orderNo;

    /** 买家账号 ID。 */
    private String buyerId;

    /** 商家账号 ID。 */
    private String merchantId;

    /** 订单基础状态，0 待支付，1 已支付，2 已发货，3 已完成，4 已关闭。 */
    private Integer status;

    /** 展示状态，0 至 4 为基础状态，5 至 7 为退款申请、通过、拒绝，8 至 10 为换货申请、通过、拒绝，11 已评价。 */
    private Integer displayStatus;

    /** 商品合计金额，元，保留两位小数。 */
    private String totalAmount;

    /** 实际支付金额，元，保留两位小数。 */
    private String paidAmount;

    /** 已退款金额，元，保留两位小数。 */
    private String refundedAmount;

    /** 支付成功时间，ISO 8601，含时区偏移。可为空。 */
    private OffsetDateTime paidAt;

    /** 发货时间，ISO 8601，含时区偏移。可为空。 */
    private OffsetDateTime shippedAt;

    /** 订单完成时间，ISO 8601，含时区偏移。可为空。 */
    private OffsetDateTime completedAt;

    /** 订单关闭时间，ISO 8601，含时区偏移。可为空。 */
    private OffsetDateTime closedAt;

    /** 整单退款完成时间，ISO 8601，含时区偏移。可为空。 */
    private OffsetDateTime refundedAt;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;

    /** 商品明细。 */
    private List<OrderItemVO> items;
}
