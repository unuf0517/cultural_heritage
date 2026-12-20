package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 活动报名记录。
 */
@Getter
@Setter
public class ActivityRegistrationVO {

    /** 报名记录 ID。 */
    private String id;

    /** 报名人账号 ID。 */
    private String userId;

    /** 活动 ID。 */
    private String activityId;

    /** 联系人姓名，最多 50 个字符。 */
    private String contactName;

    /** 联系电话，最多 20 个字符。 */
    private String contactPhone;

    /** 审核状态，0 待审，1 通过，2 拒绝。 */
    private Integer reviewStatus;

    /** 签到时间，未签到时为空，ISO 8601，含时区偏移。可为空。 */
    private OffsetDateTime checkedInAt;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;
}
