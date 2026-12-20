package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 公开作品查询条件。
 */
@Getter
@Setter
public class WorkPageQueryDTO extends PageQueryDTO {

    /** 匹配作品标题、类别或地区，最多 200 个字符。可选。 */
    private String keyword;

    /** 非遗类别，最多 50 个字符。可选。 */
    private String category;

    /** 所属地区，最多 100 个字符。可选。 */
    private String region;

    /** 排序字段，publishedAt 按发布时间倒序，createdAt 按创建时间倒序，title 按标题升序。可选。 */
    private String sort;
}
