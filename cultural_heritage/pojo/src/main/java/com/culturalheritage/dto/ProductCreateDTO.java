package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 新增商品。
 */
@Getter
@Setter
public class ProductCreateDTO {

    /** 商品分类 ID。必填。 */
    private String categoryId;

    /** 商品名称，最多 200 个字符。必填。 */
    private String title;

    /** 商品副标题，最多 255 个字符。可选。 */
    private String subtitle;

    /** 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数。必填。 */
    private String price;

    /** 封面地址，最多 512 个字符。可选。 */
    private String coverUrl;

    /** 有序商品图片地址列表，最多 10 项，每项最多 512 个字符。可选。 */
    private List<String> images;

    /** 商品详情富文本。可选。 */
    private String description;

    /** 初始可售库存，≥ 0。必填。 */
    private Integer stock;
}
