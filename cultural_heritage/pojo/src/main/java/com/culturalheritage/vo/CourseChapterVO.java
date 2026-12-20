package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 课程章节。
 */
@Getter
@Setter
public class CourseChapterVO {

    /** 章节 ID。 */
    private String id;

    /** 课程 ID。 */
    private String courseId;

    /** 章节标题，最多 200 个字符。 */
    private String title;

    /** 展示顺序，数值小的在前，≥ 0。 */
    private Integer sortOrder;

    /** 章节图文。可为空。 */
    private String content;

    /** 教学视频地址，最多 512 个字符。可为空。 */
    private String videoUrl;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;

    /** 最近更新时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime updatedAt;
}
