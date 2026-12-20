package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 用户注册。
 */
@Getter
@Setter
public class RegisterDTO {

    /** 登录用户名，最多 50 个字符。必填。 */
    private String username;

    /** 登录密码，8 至 64 个字符。必填。 */
    private String password;

    /** 再次输入密码，须与本次设置的密码一致，8 至 64 个字符。必填。 */
    private String confirmPassword;

    /** 邮箱地址，最多 128 个字符。必填。 */
    private String email;

    /** 手机号码，最多 20 个字符。必填。 */
    private String phone;

    /** 邮箱验证码，最多 10 个字符。必填。 */
    private String verificationCode;
}
