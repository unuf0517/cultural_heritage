package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 文创商品，单规格（{@code product}）。
 */
@Getter
@Setter
public class Product {

    /** 商品 ID。 */
    private Long id;

    /** 商品分类 ID。 */
    private Long categoryId;

    /** 所有者账号 ID，自营商品用管理员账号。 */
    private Long merchantId;

    /** 商品标题。 */
    private String title;

    /** 副标题，可为空。 */
    private String subtitle;

    /** 单价，人民币元。 */
    private BigDecimal price;

    /** 当前可售库存。 */
    private Integer stock;

    /** 商品封面地址，可为空。 */
    private String coverUrl;

    /** 商品图片 URL 的有序 JSON 数组，最多 10 张，可为空。 */
    private String images;

    /** 商品详情富文本，可为空。 */
    private String description;

    /** 状态，0 下架，1 上架。 */
    private Integer status;

    /** 商品审核状态，0 待审，1 通过，2 拒绝。 */
    private Integer auditStatus;

    /** 审核拒绝原因，可为空。 */
    private String auditRemark;

    /** 删除标记，0 正常，1 逻辑删除。 */
    private Integer isDeleted;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
