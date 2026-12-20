package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 报名查询条件。
 */
@Getter
@Setter
public class RegistrationPageQueryDTO extends PageQueryDTO {

    /** 审核状态，0 待审，1 通过，2 拒绝。可选。 */
    private Integer reviewStatus;
}
