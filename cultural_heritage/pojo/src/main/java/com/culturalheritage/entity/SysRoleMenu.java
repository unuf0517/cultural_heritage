package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * 角色菜单与权限关联（{@code sys_role_menu}）。
 */
@Getter
@Setter
public class SysRoleMenu {

    /** 角色 ID。 */
    private Long roleId;

    /** 菜单 ID。 */
    private Long menuId;
}
