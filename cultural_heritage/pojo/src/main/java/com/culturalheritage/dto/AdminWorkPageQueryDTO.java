package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 作品查询条件。
 */
@Getter
@Setter
public class AdminWorkPageQueryDTO extends PageQueryDTO {

    /** 匹配作品标题、类别或地区，最多 200 个字符。可选。 */
    private String keyword;

    /** 非遗类别，最多 50 个字符。可选。 */
    private String category;

    /** 所属地区，最多 100 个字符。可选。 */
    private String region;

    /** 作品状态，0 草稿，1 待审，2 已发布，3 下架。可选。 */
    private Integer status;

    /** 创建时间起点，含该时刻，ISO 8601，含时区偏移。可选。 */
    private OffsetDateTime createdFrom;

    /** 创建时间终点，不含该时刻，ISO 8601，含时区偏移。可选。 */
    private OffsetDateTime createdTo;

    /** 排序字段，publishedAt 按发布时间倒序，createdAt 按创建时间倒序，title 按标题升序。可选。 */
    private String sort;
}
