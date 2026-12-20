package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 在线课程（{@code course}）。
 */
@Getter
@Setter
public class Course {

    /** 课程 ID。 */
    private Long id;

    /** 课程标题。 */
    private String title;

    /** 课程难度，1 入门，2 中级，3 高级。 */
    private Integer difficulty;

    /** 课程封面，可为空。 */
    private String coverUrl;

    /** 课程简介，可为空。 */
    private String introduction;

    /** 状态，0 未发布，1 已发布。 */
    private Integer status;

    /** 课程创建人 ID。 */
    private Long createdBy;

    /** 删除标记，0 正常，1 逻辑删除。 */
    private Integer isDeleted;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
