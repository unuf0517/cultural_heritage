package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 非遗活动（{@code activity}）。
 */
@Getter
@Setter
public class Activity {

    /** 活动 ID。 */
    private Long id;

    /** 活动标题。 */
    private String title;

    /** 活动类型，1 展演，2 展览，3 培训，4 比赛。 */
    private Integer activityType;

    /** 封面地址，可为空。 */
    private String coverUrl;

    /** 开始时间。 */
    private LocalDateTime startAt;

    /** 结束时间。 */
    private LocalDateTime endAt;

    /** 活动地点，可为空。 */
    private String location;

    /** 活动详情，可为空。 */
    private String description;

    /** 状态，0 草稿，1 报名中，2 进行中，3 已结束。 */
    private Integer status;

    /** 删除标记，0 正常，1 逻辑删除。 */
    private Integer isDeleted;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
