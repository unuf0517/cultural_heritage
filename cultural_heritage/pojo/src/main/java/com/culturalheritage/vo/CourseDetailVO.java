package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 课程详情。
 */
@Getter
@Setter
public class CourseDetailVO extends CourseVO {

    /** 课程章节目录。 */
    private List<CourseChapterSummaryVO> chapters;
}
