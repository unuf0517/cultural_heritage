package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 非遗活动。
 */
@Getter
@Setter
public class ActivityVO {

    /** 活动 ID。 */
    private String id;

    /** 活动标题，最多 200 个字符。 */
    private String title;

    /** 活动类型，1 展演，2 展览，3 培训，4 比赛。 */
    private Integer activityType;

    /** 活动开始时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime startAt;

    /** 结束时间，须晚于开始时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime endAt;

    /** 封面地址，最多 512 个字符。可为空。 */
    private String coverUrl;

    /** 活动地点，最多 255 个字符。可为空。 */
    private String location;

    /** 活动介绍。可为空。 */
    private String description;

    /** 活动状态，0 草稿，1 报名中，2 进行中，3 已结束。 */
    private Integer status;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;

    /** 最近更新时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime updatedAt;
}
