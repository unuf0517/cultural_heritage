package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 修改密码。
 */
@Getter
@Setter
public class PasswordChangeDTO {

    /** 原密码，8 至 64 个字符。必填。 */
    private String oldPassword;

    /** 新密码，8 至 64 个字符。必填。 */
    private String newPassword;

    /** 再次输入密码，须与本次设置的密码一致，8 至 64 个字符。必填。 */
    private String confirmPassword;
}
