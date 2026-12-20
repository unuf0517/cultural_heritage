package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 订单详情。
 */
@Getter
@Setter
public class OrderDetailVO extends OrderVO {

    /** 收货人，最多 50 个字符。 */
    private String recipient;

    /** 下单时的收货电话，最多 20 个字符。 */
    private String recipientPhone;

    /** 下单时保存的完整收货地址，最多 512 个字符。 */
    private String recipientAddress;

    /** 买家备注，最多 500 个字符。可为空。 */
    private String remark;

    /** 发货物流单号，最多 100 个字符。可为空。 */
    private String logisticsNo;

    /** 支付方式，最多 32 个字符。可为空。 */
    private String paymentMethod;

    /** 售后历史。 */
    private List<AfterSaleVO> afterSales;
}
