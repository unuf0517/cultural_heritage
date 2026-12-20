package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 添加普通用户。
 */
@Getter
@Setter
public class UserCreateDTO {

    /** 登录用户名，最多 50 个字符。必填。 */
    private String username;

    /** 登录密码，8 至 64 个字符。必填。 */
    private String password;

    /** 邮箱地址，最多 128 个字符。必填。 */
    private String email;

    /** 手机号码，最多 20 个字符。必填。 */
    private String phone;
}
