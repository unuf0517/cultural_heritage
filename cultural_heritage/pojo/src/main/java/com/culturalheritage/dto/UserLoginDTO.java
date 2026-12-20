package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 用户端验证码登录。
 */
@Getter
@Setter
public class UserLoginDTO {

    /** 邮箱地址，最多 128 个字符。必填。 */
    private String email;

    /** 登录邮箱收到的 6 位数字验证码。必填。 */
    private String code;

    /** 是否保持登录，默认 false。可选。 */
    private Boolean rememberMe;
}
