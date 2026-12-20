package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 审批商家入驻。
 */
@Getter
@Setter
public class MerchantApplicationReviewDTO {

    /** 审批结果，1 通过，2 拒绝。必填。 */
    private Integer status;

    /** 拒绝时必填，须包含非空白字符，最多 500 个字符。 */
    private String rejectReason;
}
