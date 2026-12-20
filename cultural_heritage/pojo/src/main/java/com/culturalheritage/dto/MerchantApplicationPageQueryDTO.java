package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 入驻申请查询条件。
 */
@Getter
@Setter
public class MerchantApplicationPageQueryDTO extends PageQueryDTO {

    /** 商家认证名称，最多 100 个字符。可选。 */
    private String certificationName;

    /** 联系电话，最多 20 个字符。可选。 */
    private String contactPhone;

    /** 入驻状态，0 待审，1 通过，2 拒绝。可选。 */
    private Integer status;
}
