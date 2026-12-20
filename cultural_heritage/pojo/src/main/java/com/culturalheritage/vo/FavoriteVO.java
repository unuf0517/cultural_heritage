package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 商品收藏。
 */
@Getter
@Setter
public class FavoriteVO {

    /** 商品信息。 */
    private ProductVO product;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;

    /** 当前是否可购买。 */
    private Boolean available;
}
