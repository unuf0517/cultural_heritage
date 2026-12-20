package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 修改购物车数量。
 */
@Getter
@Setter
public class CartQuantityDTO {

    /** 购买数量，≥ 1。必填。 */
    private Integer quantity;
}
