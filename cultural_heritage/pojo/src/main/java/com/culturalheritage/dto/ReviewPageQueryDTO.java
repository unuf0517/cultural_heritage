package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 评价查询条件。
 */
@Getter
@Setter
public class ReviewPageQueryDTO extends PageQueryDTO {

    /** 业务订单号，精确匹配，最多 40 个字符。可选。 */
    private String orderNo;

    /** 星级评分，1 至 5 星。可选。 */
    private Integer rating;
}
