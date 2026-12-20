package com.culturalheritage.mapper.projection;

import com.culturalheritage.entity.ProductReview;
import lombok.Getter;
import lombok.Setter;

/** 管理端评价及对应订单号、商品 ID。 */
@Getter
@Setter
public class ReviewRecord extends ProductReview {
    private String orderNo;
    private Long productId;
}
