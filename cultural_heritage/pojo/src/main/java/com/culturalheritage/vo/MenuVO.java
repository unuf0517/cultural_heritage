package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 菜单与操作权限节点。
 */
@Getter
@Setter
public class MenuVO {

    /** 菜单 ID。 */
    private String id;

    /** 上级菜单 ID，根节点为空。可为空。 */
    private String parentId;

    /** 唯一菜单编码，最多 64 个字符。 */
    private String menuCode;

    /** 菜单名称，最多 50 个字符。 */
    private String name;

    /** 节点类型，1 目录，2 页面，3 操作。 */
    private Integer menuType;

    /** 前端路由，最多 200 个字符。可为空。 */
    private String routePath;

    /** 后端操作权限标识，最多 100 个字符。可为空。 */
    private String permissionCode;

    /** 展示顺序，数值小的在前，≥ 0。 */
    private Integer sortOrder;

    /** 启用状态，0 停用，1 启用。 */
    private Integer status;

    /** 下级节点，结构与当前节点相同，叶节点返回空数组。 */
    private List<MenuVO> children;
}
