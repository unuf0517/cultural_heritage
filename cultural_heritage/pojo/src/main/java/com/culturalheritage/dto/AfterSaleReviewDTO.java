package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 售后审核。
 */
@Getter
@Setter
public class AfterSaleReviewDTO {

    /** 审核结果，1 通过，2 拒绝。必填。 */
    private Integer reviewStatus;

    /** 拒绝时必填，须包含非空白字符，最多 500 个字符。 */
    private String rejectReason;

    /** 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符。可选。 */
    private List<String> rejectEvidenceUrls;
}
