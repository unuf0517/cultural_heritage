package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 章节目录项。
 */
@Getter
@Setter
public class CourseChapterSummaryVO {

    /** 章节 ID。 */
    private String id;

    /** 课程 ID。 */
    private String courseId;

    /** 章节标题，最多 200 个字符。 */
    private String title;

    /** 展示顺序，数值小的在前，≥ 0。 */
    private Integer sortOrder;
}
