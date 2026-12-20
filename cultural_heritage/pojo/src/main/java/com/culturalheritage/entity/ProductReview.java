package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 商品评价，每条订单明细只能评价一次（{@code product_review}）。
 */
@Getter
@Setter
public class ProductReview {

    /** 评价 ID。 */
    private Long id;

    /** 订单明细 ID，订单、商品、作者均由明细关系取得。 */
    private Long orderItemId;

    /** 评分，1 至 5 星。 */
    private Integer rating;

    /** 富文本评价。 */
    private String content;

    /** 删除标记，0 公开，1 逻辑删除。 */
    private Integer isDeleted;

    /** 评价时间。 */
    private LocalDateTime createdAt;
}
