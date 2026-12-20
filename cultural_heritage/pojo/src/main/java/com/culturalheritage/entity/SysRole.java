package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 系统角色（{@code sys_role}）。
 */
@Getter
@Setter
public class SysRole {

    /** 角色 ID。 */
    private Long id;

    /** 角色唯一编码。 */
    private String roleCode;

    /** 角色名称。 */
    private String name;

    /** 账号类型，1 管理员，2 普通用户，3 商家。 */
    private Integer accountType;

    /** 状态，0 禁用，1 启用。 */
    private Integer status;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
