package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 登录凭证及账号资料。
 */
@Getter
@Setter
public class LoginVO {

    /** 登录令牌，用于 Bearer 认证。 */
    private String token;

    /** 令牌有效期，单位为秒，≥ 1。 */
    private Integer expiresIn;

    /** 当前账号资料。 */
    private UserVO user;
}
