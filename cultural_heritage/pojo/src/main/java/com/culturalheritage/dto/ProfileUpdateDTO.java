package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 修改个人资料。
 */
@Getter
@Setter
public class ProfileUpdateDTO {

    /** 昵称，最多 50 个字符。可选。 */
    private String nickname;

    /** 真实姓名，最多 50 个字符。可选。 */
    private String realName;

    /** 头像地址，最多 512 个字符。可选。 */
    private String avatarUrl;

    /** 邮箱地址，最多 128 个字符。可选。 */
    private String email;

    /** 手机号码，最多 20 个字符。可选。 */
    private String phone;

    /** 性别，0 未知，1 男，2 女。可选。 */
    private Integer gender;

    /** 修改邮箱或手机号时必填，用于核验本人身份，最多 10 个字符。 */
    private String verificationCode;
}
