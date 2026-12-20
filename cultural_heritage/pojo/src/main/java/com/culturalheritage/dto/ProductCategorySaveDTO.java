package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 新增或修改商品分类。
 */
@Getter
@Setter
public class ProductCategorySaveDTO {

    /** 商品分类名称，最多 50 个字符。必填。 */
    private String name;

    /** 启用状态，0 停用，1 启用。可选。 */
    private Integer status;
}
