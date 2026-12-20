package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 公开商品评价。
 */
@Getter
@Setter
public class PublicReviewVO {

    /** 评价 ID。 */
    private String id;

    /** 星级评分，1 至 5 星。 */
    private Integer rating;

    /** 评价内容，支持富文本。 */
    private String content;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;
}
