package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 后台商品及审核信息。
 */
@Getter
@Setter
public class AdminProductVO extends ProductVO {

    /** 审核拒绝时返回原因，最多 500 个字符。可为空。 */
    private String auditRemark;
}
