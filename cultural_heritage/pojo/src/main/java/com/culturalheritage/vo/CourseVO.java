package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 在线课程。
 */
@Getter
@Setter
public class CourseVO {

    /** 课程 ID。 */
    private String id;

    /** 课程标题，最多 200 个字符。 */
    private String title;

    /** 难度，1 入门，2 中级，3 高级。 */
    private Integer difficulty;

    /** 封面地址，最多 512 个字符。可为空。 */
    private String coverUrl;

    /** 简介。可为空。 */
    private String introduction;

    /** 发布状态，0 未发布，1 已发布。 */
    private Integer status;

    /** 有效章节数，≥ 0。 */
    private Integer chapterCount;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;

    /** 最近更新时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime updatedAt;

    /** 创建人账号 ID。 */
    private String createdBy;
}
