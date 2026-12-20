package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 提交订单。
 */
@Getter
@Setter
public class OrderCreateDTO {

    /** 所选购物车条目 ID 列表，去重且全部归本人，1 至 100 项。必填。 */
    private List<String> cartItemIds;

    /** 本人收货地址 ID。必填。 */
    private String addressId;

    /** 预览时的合计金额，仅用于比价，服务端重新计价，元，保留两位小数。必填。 */
    private String expectedTotal;

    /** 买家备注，最多 500 个字符。可选。 */
    private String remark;
}
