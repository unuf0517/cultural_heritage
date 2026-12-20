package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 商家账号资料。
 */
@Getter
@Setter
public class MerchantVO {

    /** 商家账号 ID。 */
    private String id;

    /** 登录用户名，最多 50 个字符。 */
    private String username;

    /** 角色 ID，取自角色表主键。 */
    private String roleId;

    /** 账号类型，固定为 3（商家）。 */
    private Integer accountType;

    /** 账号状态，-1 封禁，0 未激活，1 正常。 */
    private Integer status;

    /** 昵称，最多 50 个字符。可为空。 */
    private String nickname;

    /** 真实姓名，最多 50 个字符。可为空。 */
    private String realName;

    /** 头像地址，最多 512 个字符。可为空。 */
    private String avatarUrl;

    /** 邮箱地址，最多 128 个字符。可为空。 */
    private String email;

    /** 手机号码，最多 20 个字符。可为空。 */
    private String phone;

    /** 性别，0 未知，1 男，2 女。 */
    private Integer gender;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;

    /** 最近更新时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime updatedAt;

    /** 最近一次审核通过的入驻申请名称，最多 100 个字符。可为空。 */
    private String certificationName;
}
