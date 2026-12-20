package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 新增角色。
 */
@Getter
@Setter
public class RoleCreateDTO {

    /** 唯一角色编码，最多 50 个字符。必填。 */
    private String roleCode;

    /** 角色名称，最多 50 个字符。必填。 */
    private String name;

    /** 账号类型，1 管理员，2 普通用户，3 商家。必填。 */
    private Integer accountType;

    /** 启用状态，0 停用，1 启用。可选。 */
    private Integer status;
}
