package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * 商品信息。
 */
@Getter
@Setter
public class ProductVO {

    /** 商品 ID。 */
    private String id;

    /** 商家账号 ID。 */
    private String merchantId;

    /** 商品分类 ID。 */
    private String categoryId;

    /** 商品名称，最多 200 个字符。 */
    private String title;

    /** 商品副标题，最多 255 个字符。可为空。 */
    private String subtitle;

    /** 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数。 */
    private String price;

    /** 封面地址，最多 512 个字符。可为空。 */
    private String coverUrl;

    /** 有序商品图片地址列表，最多 10 项，每项最多 512 个字符。可为空。 */
    private List<String> images;

    /** 商品详情富文本。可为空。 */
    private String description;

    /** 当前可售库存，≥ 0。 */
    private Integer stock;

    /** 销售状态，0 下架，1 上架。 */
    private Integer status;

    /** 商品审核状态，0 待审，1 通过，2 拒绝。 */
    private Integer auditStatus;

    /** 当前是否可购买。 */
    private Boolean available;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;

    /** 最近更新时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime updatedAt;
}
