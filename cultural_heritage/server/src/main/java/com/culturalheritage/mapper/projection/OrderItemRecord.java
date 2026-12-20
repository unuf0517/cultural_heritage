package com.culturalheritage.mapper.projection;

import com.culturalheritage.entity.OrderItem;
import lombok.Getter;
import lombok.Setter;

/** 订单明细及是否已经评价。 */
@Getter
@Setter
public class OrderItemRecord extends OrderItem {
    private Boolean reviewed;
}
