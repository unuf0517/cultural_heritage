package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 新增或修改课程章节。
 */
@Getter
@Setter
public class CourseChapterSaveDTO {

    /** 章节标题，最多 200 个字符。必填。 */
    private String title;

    /** 展示顺序，数值小的在前，≥ 0。可选。 */
    private Integer sortOrder;

    /** 章节图文，与 videoUrl 至少提供一项。 */
    private String content;

    /** 教学视频地址，与 content 至少提供一项，最多 512 个字符。 */
    private String videoUrl;
}
