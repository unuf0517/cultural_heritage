package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 订单明细评价。
 */
@Getter
@Setter
public class ProductReviewVO {

    /** 评价 ID。 */
    private String id;

    /** 业务订单号，最多 40 个字符。 */
    private String orderNo;

    /** 商品 ID。 */
    private String productId;

    /** 星级评分，1 至 5 星。 */
    private Integer rating;

    /** 评价内容，支持富文本。 */
    private String content;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;

    /** 成交订单明细 ID。 */
    private String orderItemId;
}
