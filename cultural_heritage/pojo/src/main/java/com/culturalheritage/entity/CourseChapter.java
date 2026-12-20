package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 课程章节，可同时包含图文及视频（{@code course_chapter}）。
 */
@Getter
@Setter
public class CourseChapter {

    /** 章节 ID。 */
    private Long id;

    /** 所属课程 ID。 */
    private Long courseId;

    /** 章节标题。 */
    private String title;

    /** 章节顺序。 */
    private Integer sortOrder;

    /** 图文内容，可为空。 */
    private String content;

    /** 教学视频地址，可为空。 */
    private String videoUrl;

    /** 删除标记，0 正常，1 逻辑删除。 */
    private Integer isDeleted;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
