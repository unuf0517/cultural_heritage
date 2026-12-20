package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 用户商品收藏（{@code product_favorite}）。
 */
@Getter
@Setter
public class ProductFavorite {

    /** 用户 ID。 */
    private Long userId;

    /** 收藏商品 ID。 */
    private Long productId;

    /** 收藏时间。 */
    private LocalDateTime createdAt;
}
