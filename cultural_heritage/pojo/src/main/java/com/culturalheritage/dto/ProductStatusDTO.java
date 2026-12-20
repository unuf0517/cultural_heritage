package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 商品上下架。
 */
@Getter
@Setter
public class ProductStatusDTO {

    /** 销售状态，0 下架，1 上架。必填。 */
    private Integer status;
}
