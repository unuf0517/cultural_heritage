package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 系统角色。
 */
@Getter
@Setter
public class RoleVO {

    /** 角色 ID。 */
    private String id;

    /** 唯一角色编码，最多 50 个字符。 */
    private String roleCode;

    /** 角色名称，最多 50 个字符。 */
    private String name;

    /** 账号类型，1 管理员，2 普通用户，3 商家。 */
    private Integer accountType;

    /** 启用状态，0 停用，1 启用。 */
    private Integer status;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;

    /** 最近更新时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime updatedAt;
}
