package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 切换分类状态。
 */
@Getter
@Setter
public class CategoryStatusDTO {

    /** 启用状态，0 停用，1 启用。必填。 */
    private Integer status;
}
