package com.culturalheritage.mapper.projection;

import com.culturalheritage.entity.Course;
import lombok.Getter;
import lombok.Setter;

/** 课程及其有效章节数。 */
@Getter
@Setter
public class CourseRecord extends Course {
    private Integer chapterCount;
}
