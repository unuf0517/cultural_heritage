package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 非遗作品。
 */
@Getter
@Setter
public class HeritageWorkVO {

    /** 作品 ID。 */
    private String id;

    /** 作品标题，最多 200 个字符。 */
    private String title;

    /** 非遗类别，最多 50 个字符。 */
    private String category;

    /** 所属地区，最多 100 个字符。可为空。 */
    private String region;

    /** 作品摘要，最多 500 个字符。可为空。 */
    private String summary;

    /** 作品详细介绍。可为空。 */
    private String content;

    /** 封面地址，最多 512 个字符。可为空。 */
    private String coverUrl;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;

    /** 最近更新时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime updatedAt;

    /** 创建人账号 ID。 */
    private String createdBy;

    /** 作品状态，0 草稿，1 待审，2 已发布，3 下架。 */
    private Integer status;

    /** 最近发布时间，ISO 8601，含时区偏移。可为空。 */
    private OffsetDateTime publishedAt;
}
