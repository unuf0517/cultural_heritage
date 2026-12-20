package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 结算预览。
 */
@Getter
@Setter
public class CheckoutPreviewDTO {

    /** 所选购物车条目 ID 列表，去重且全部归本人，1 至 100 项。必填。 */
    private List<String> cartItemIds;

    /** 本人收货地址 ID。必填。 */
    private String addressId;
}
