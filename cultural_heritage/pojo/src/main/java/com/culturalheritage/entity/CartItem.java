package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 购物车商品条目（{@code cart_item}）。
 */
@Getter
@Setter
public class CartItem {

    /** 购物车条目 ID。 */
    private Long id;

    /** 用户 ID。 */
    private Long userId;

    /** 商品 ID。 */
    private Long productId;

    /** 购买数量。 */
    private Integer quantity;

    /** 加入时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
