package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 公开课程查询条件。
 */
@Getter
@Setter
public class CoursePageQueryDTO extends PageQueryDTO {

    /** 课程标题关键词，最多 200 个字符。可选。 */
    private String keyword;

    /** 难度，1 入门，2 中级，3 高级。可选。 */
    private Integer difficulty;
}
