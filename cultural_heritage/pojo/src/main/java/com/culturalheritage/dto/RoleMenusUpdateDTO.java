package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 更新角色菜单。
 */
@Getter
@Setter
public class RoleMenusUpdateDTO {

    /** 完整的菜单与权限节点 ID 集合，空数组表示清空，最多 100 项。必填。 */
    private List<String> menuIds;
}
