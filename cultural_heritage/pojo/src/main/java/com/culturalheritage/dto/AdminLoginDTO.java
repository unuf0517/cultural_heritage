package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 商家与管理员登录。
 */
@Getter
@Setter
public class AdminLoginDTO {

    /** 登录用户名，最多 50 个字符。必填。 */
    private String username;

    /** 登录密码，8 至 64 个字符。必填。 */
    private String password;

    /** 本次图形验证码标识。必填。 */
    private String captchaId;

    /** 图片中显示的验证码，最多 10 个字符。必填。 */
    private String captchaCode;

    /** 是否保持登录，默认 false。可选。 */
    private Boolean rememberMe;
}
