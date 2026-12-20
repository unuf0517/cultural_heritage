package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 报名审核。
 */
@Getter
@Setter
public class RegistrationReviewDTO {

    /** 审核结果，1 通过，2 拒绝。必填。 */
    private Integer reviewStatus;
}
