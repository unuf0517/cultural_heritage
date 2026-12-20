package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 提交评价。
 */
@Getter
@Setter
public class ProductReviewDTO {

    /** 星级评分，1 至 5 星。必填。 */
    private Integer rating;

    /** 评价内容，支持富文本。必填。 */
    private String content;
}
