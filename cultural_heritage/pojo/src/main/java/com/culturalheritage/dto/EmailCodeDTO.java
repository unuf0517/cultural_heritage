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

    /** 验证码用途，当前接受 login。必填。 */
    private String purpose;
}
