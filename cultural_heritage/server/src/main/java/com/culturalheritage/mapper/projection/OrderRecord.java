package com.culturalheritage.mapper.projection;

import com.culturalheritage.entity.ShopOrder;
import lombok.Getter;
import lombok.Setter;

/** 订单及由最新售后、评价派生的展示状态。 */
@Getter
@Setter
public class OrderRecord extends ShopOrder {
    private Integer displayStatus;
}
