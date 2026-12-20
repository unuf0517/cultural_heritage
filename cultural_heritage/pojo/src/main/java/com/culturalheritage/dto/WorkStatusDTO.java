package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 作品状态流转。
 */
@Getter
@Setter
public class WorkStatusDTO {

    /** 作品状态，0 草稿，1 待审，2 已发布，3 下架。必填。 */
    private Integer status;
}
