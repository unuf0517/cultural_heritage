package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 活动报名及签到（{@code activity_registration}）。
 */
@Getter
@Setter
public class ActivityRegistration {

    /** 报名 ID。 */
    private Long id;

    /** 活动 ID。 */
    private Long activityId;

    /** 报名用户 ID。 */
    private Long userId;

    /** 报名时填写的姓名。 */
    private String contactName;

    /** 报名时填写的电话。 */
    private String contactPhone;

    /** 审核状态，0 待审，1 通过，2 拒绝。 */
    private Integer reviewStatus;

    /** 签到时间，为空表示未签到。 */
    private LocalDateTime checkedInAt;

    /** 报名时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
