package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 提交活动报名。
 */
@Getter
@Setter
public class ActivityRegistrationDTO {

    /** 联系人姓名，最多 50 个字符。必填。 */
    private String contactName;

    /** 联系电话，最多 20 个字符。必填。 */
    private String contactPhone;
}
