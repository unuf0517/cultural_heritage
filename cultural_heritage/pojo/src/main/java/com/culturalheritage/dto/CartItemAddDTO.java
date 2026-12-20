package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 加入购物车。
 */
@Getter
@Setter
public class CartItemAddDTO {

    /** 商品 ID。必填。 */
    private String productId;

    /** 购买数量，≥ 1。必填。 */
    private Integer quantity;
}
