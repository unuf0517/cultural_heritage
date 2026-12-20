package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 非遗作品（{@code heritage_work}）。
 */
@Getter
@Setter
public class HeritageWork {

    /** 作品 ID。 */
    private Long id;

    /** 作品标题。 */
    private String title;

    /** 非遗类别。 */
    private String category;

    /** 所属地区，可为空。 */
    private String region;

    /** 作品摘要，可为空。 */
    private String summary;

    /** 详细介绍，含历史、艺术特色等，可为空。 */
    private String content;

    /** 封面地址，可为空。 */
    private String coverUrl;

    /** 状态，0 草稿，1 待审，2 已发布，3 下架。 */
    private Integer status;

    /** 创建人 ID。 */
    private Long createdBy;

    /** 最近发布时间，可为空。 */
    private LocalDateTime publishedAt;

    /** 删除标记，0 正常，1 逻辑删除。 */
    private Integer isDeleted;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
