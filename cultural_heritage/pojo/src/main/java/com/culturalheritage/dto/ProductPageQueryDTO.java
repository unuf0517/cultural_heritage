package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 在售商品查询条件。
 */
@Getter
@Setter
public class ProductPageQueryDTO extends PageQueryDTO {

    /** 商品标题关键词，最多 200 个字符。可选。 */
    private String keyword;

    /** 商品分类 ID。可选。 */
    private String categoryId;

    /** 最低单价，含边界，元，整数部分最多 10 位，保留两位小数。可选。 */
    private String minPrice;

    /** 最高单价，含边界，元，整数部分最多 10 位，保留两位小数。可选。 */
    private String maxPrice;
}
