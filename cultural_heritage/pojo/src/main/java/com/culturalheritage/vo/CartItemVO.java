package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 购物车条目。
 */
@Getter
@Setter
public class CartItemVO {

    /** 购物车条目 ID。 */
    private String id;

    /** 商品信息。 */
    private ProductVO product;

    /** 购买数量，≥ 1。 */
    private Integer quantity;

    /** 当前是否可购买。 */
    private Boolean available;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;
}
