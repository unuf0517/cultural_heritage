package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 发送邮箱验证码。
 */
@Getter
@Setter
public class EmailCodeDTO {

    /** 邮箱地址，最多 128 个字符。必填。 */
    private String email;

    /** 验证码用途，register 注册，login 登录，profile 本人资料核验。必填。 */
    private String purpose;
}
