package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 设置账号状态。
 */
@Getter
@Setter
public class AccountStatusDTO {

    /** 账号状态，-1 封禁，0 未激活，1 正常。必填。 */
    private Integer status;
}
