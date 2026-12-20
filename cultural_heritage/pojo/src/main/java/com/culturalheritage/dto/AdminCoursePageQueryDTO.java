package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 课程查询条件。
 */
@Getter
@Setter
public class AdminCoursePageQueryDTO extends PageQueryDTO {

    /** 课程标题关键词，最多 200 个字符。可选。 */
    private String keyword;

    /** 难度，1 入门，2 中级，3 高级。可选。 */
    private Integer difficulty;

    /** 发布状态，0 未发布，1 已发布。可选。 */
    private Integer status;
}
