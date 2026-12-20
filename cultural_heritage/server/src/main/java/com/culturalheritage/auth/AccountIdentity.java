package com.culturalheritage.auth;

import com.culturalheritage.entity.SysUser;
import lombok.Getter;
import lombok.Setter;

/** 统一账号与当前角色的数据库查询结果。 */
@Getter
@Setter
public class AccountIdentity extends SysUser {
    private Integer accountType;
    private Integer roleStatus;

    public boolean isEnabled() {
        return Integer.valueOf(1).equals(getStatus())
                && Integer.valueOf(0).equals(getIsDeleted())
                && Integer.valueOf(1).equals(roleStatus);
    }
}
