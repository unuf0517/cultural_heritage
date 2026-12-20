package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 修改商家。
 */
@Getter
@Setter
public class MerchantUpdateDTO {

    /** 昵称，最多 50 个字符。可选。 */
    private String nickname;

    /** 真实姓名，最多 50 个字符。可选。 */
    private String realName;

    /** 邮箱地址，最多 128 个字符。可选。 */
    private String email;

    /** 手机号码，最多 20 个字符。可选。 */
    private String phone;

    /** 头像地址，最多 512 个字符。可选。 */
    private String avatarUrl;

    /** 要授予的商家角色 ID，需额外的 role:manage 权限。可选。 */
    private String roleId;
}
