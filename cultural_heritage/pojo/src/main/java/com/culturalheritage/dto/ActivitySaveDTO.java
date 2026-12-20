package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 新增或修改活动。
 */
@Getter
@Setter
public class ActivitySaveDTO {

    /** 活动标题，最多 200 个字符。必填。 */
    private String title;

    /** 活动类型，1 展演，2 展览，3 培训，4 比赛。必填。 */
    private Integer activityType;

    /** 活动开始时间，ISO 8601，含时区偏移。必填。 */
    private OffsetDateTime startAt;

    /** 结束时间，须晚于开始时间，ISO 8601，含时区偏移。必填。 */
    private OffsetDateTime endAt;

    /** 封面地址，最多 512 个字符。可选。 */
    private String coverUrl;

    /** 活动地点，最多 255 个字符。可选。 */
    private String location;

    /** 活动介绍。可选。 */
    private String description;
}
