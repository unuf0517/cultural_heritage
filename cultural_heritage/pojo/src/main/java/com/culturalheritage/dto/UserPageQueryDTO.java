package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 账号查询条件。
 */
@Getter
@Setter
public class UserPageQueryDTO extends PageQueryDTO {

    /** 登录用户名，最多 50 个字符。可选。 */
    private String username;

    /** 邮箱地址，最多 128 个字符。可选。 */
    private String email;

    /** 账号类型，1 管理员，2 普通用户，3 商家。可选。 */
    private Integer accountType;

    /** 账号状态，-1 封禁，0 未激活，1 正常。可选。 */
    private Integer status;
}
