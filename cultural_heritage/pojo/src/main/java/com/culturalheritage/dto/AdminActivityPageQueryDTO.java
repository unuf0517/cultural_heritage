package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 活动查询条件。
 */
@Getter
@Setter
public class AdminActivityPageQueryDTO extends PageQueryDTO {

    /** 活动标题关键词，最多 200 个字符。可选。 */
    private String keyword;

    /** 活动类型，1 展演，2 展览，3 培训，4 比赛。可选。 */
    private Integer activityType;

    /** 活动状态，0 草稿，1 报名中，2 进行中，3 已结束。可选。 */
    private Integer status;
}
