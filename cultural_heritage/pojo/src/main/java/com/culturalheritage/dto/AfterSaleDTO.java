package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 申请整单售后。
 */
@Getter
@Setter
public class AfterSaleDTO {

    /** 售后类型，1 退款，2 换货。必填。 */
    private Integer serviceType;

    /** 售后申请说明，最多 1000 个字符。必填。 */
    private String reason;

    /** 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符。必填。 */
    private List<String> evidenceUrls;
}
