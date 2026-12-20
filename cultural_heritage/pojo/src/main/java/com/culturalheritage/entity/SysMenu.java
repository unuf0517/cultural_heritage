package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * 菜单树及可分配权限（{@code sys_menu}）。
 */
@Getter
@Setter
public class SysMenu {

    /** 菜单 ID。 */
    private Long id;

    /** 父菜单 ID，顶层为空。 */
    private Long parentId;

    /** 菜单唯一编码。 */
    private String menuCode;

    /** 菜单名称。 */
    private String name;

    /** 菜单类型，1 目录，2 页面，3 操作权限。 */
    private Integer menuType;

    /** 前端路由路径，可为空。 */
    private String routePath;

    /** 后端权限标识，可为空。 */
    private String permissionCode;

    /** 同级顺序。 */
    private Integer sortOrder;

    /** 状态，0 停用，1 启用。 */
    private Integer status;
}
