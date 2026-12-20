package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 商家查询条件。
 */
@Getter
@Setter
public class MerchantPageQueryDTO extends PageQueryDTO {

    /** 登录用户名，最多 50 个字符。可选。 */
    private String username;

    /** 邮箱地址，最多 128 个字符。可选。 */
    private String email;

    /** 真实姓名，最多 50 个字符。可选。 */
    private String realName;

    /** 账号状态，-1 封禁，0 未激活，1 正常。可选。 */
    private Integer status;
}
