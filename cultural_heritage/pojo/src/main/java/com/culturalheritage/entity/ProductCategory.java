package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 文创商品分类（{@code product_category}）。
 */
@Getter
@Setter
public class ProductCategory {

    /** 分类 ID。 */
    private Long id;

    /** 分类名称。 */
    private String name;

    /** 状态，0 禁用，1 启用。 */
    private Integer status;

    /** 删除标记，0 正常，1 逻辑删除。 */
    private Integer isDeleted;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
