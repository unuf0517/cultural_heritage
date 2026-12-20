package com.culturalheritage.mapper;

import com.culturalheritage.auth.AccountIdentity;
import com.culturalheritage.vo.MenuVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/** 用户端、商家工作台和管理端共用的账号与权限查询。 */
@Mapper
public interface AccountMapper {
    AccountIdentity findByEmail(@Param("email") String email);
    AccountIdentity findByUsername(@Param("username") String username);
    AccountIdentity findById(@Param("id") long id);
    AccountIdentity findByIdForUpdate(@Param("id") long id);
    List<AccountIdentity> findByIds(@Param("ids") Collection<Long> ids);
    List<MenuVO> findEnabledMenus(@Param("roleId") long roleId);
    List<String> findPermissionCodes(@Param("roleId") long roleId);
}
