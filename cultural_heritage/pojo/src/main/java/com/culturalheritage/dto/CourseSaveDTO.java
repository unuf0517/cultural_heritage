package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 新增或修改课程。
 */
@Getter
@Setter
public class CourseSaveDTO {

    /** 课程标题，最多 200 个字符。必填。 */
    private String title;

    /** 难度，1 入门，2 中级，3 高级。必填。 */
    private Integer difficulty;

    /** 封面地址，最多 512 个字符。可选。 */
    private String coverUrl;

    /** 简介。可选。 */
    private String introduction;
}
