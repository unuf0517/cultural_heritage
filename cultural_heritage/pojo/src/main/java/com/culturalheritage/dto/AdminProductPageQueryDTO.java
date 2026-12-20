package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 商品查询条件。
 */
@Getter
@Setter
public class AdminProductPageQueryDTO extends PageQueryDTO {

    /** 商品标题关键词，最多 200 个字符。可选。 */
    private String keyword;

    /** 商品分类 ID。可选。 */
    private String categoryId;

    /** 销售状态，0 下架，1 上架。可选。 */
    private Integer status;

    /** 商品审核状态，0 待审，1 通过，2 拒绝。可选。 */
    private Integer auditStatus;

    /** 库存下限，含边界，≥ 0。可选。 */
    private Integer minStock;

    /** 库存上限，含边界，≥ 0。可选。 */
    private Integer maxStock;
}
