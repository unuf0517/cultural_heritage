package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 审核商品。
 */
@Getter
@Setter
public class ProductAuditDTO {

    /** 审核结果，1 通过，2 拒绝。必填。 */
    private Integer auditStatus;

    /** 拒绝时必填，须包含非空白字符，最多 500 个字符。 */
    private String auditRemark;
}
