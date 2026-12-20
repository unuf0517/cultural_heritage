package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 角色查询条件。
 */
@Getter
@Setter
public class RolePageQueryDTO extends PageQueryDTO {

    /** 角色名称，最多 50 个字符。可选。 */
    private String name;

    /** 启用状态，0 停用，1 启用。可选。 */
    private Integer status;
}
