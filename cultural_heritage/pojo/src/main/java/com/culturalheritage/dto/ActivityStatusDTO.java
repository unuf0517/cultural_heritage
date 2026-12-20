package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 更新活动状态。
 */
@Getter
@Setter
public class ActivityStatusDTO {

    /** 活动状态，0 草稿，1 报名中，2 进行中，3 已结束。必填。 */
    private Integer status;
}
