package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 商品分类。
 */
@Getter
@Setter
public class ProductCategoryVO {

    /** 商品分类 ID。 */
    private String id;

    /** 商品分类名称，最多 50 个字符。 */
    private String name;

    /** 启用状态，0 停用，1 启用。 */
    private Integer status;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;

    /** 最近更新时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime updatedAt;
}
