package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 切换课程状态。
 */
@Getter
@Setter
public class CourseStatusDTO {

    /** 发布状态，0 未发布，1 已发布。必填。 */
    private Integer status;
}
