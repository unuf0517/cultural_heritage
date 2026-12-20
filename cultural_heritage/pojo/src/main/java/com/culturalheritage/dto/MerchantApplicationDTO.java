package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 提交商家入驻申请。
 */
@Getter
@Setter
public class MerchantApplicationDTO {

    /** 商家认证名称，最多 100 个字符。必填。 */
    private String certificationName;

    /** 联系人姓名，最多 50 个字符。必填。 */
    private String contactName;

    /** 联系电话，最多 20 个字符。必填。 */
    private String contactPhone;

    /** 入驻申请说明，最多 1000 个字符。可选。 */
    private String description;

    /** 认证材料的私有访问地址列表，每项最多 512 个字符。可选。 */
    private List<String> credentialUrls;
}
