package com.culturalheritage.mapper;

import com.culturalheritage.auth.AccountIdentity;
import com.culturalheritage.entity.SysMenu;
import com.culturalheritage.entity.SysRole;
import com.culturalheritage.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/** 管理端菜单、角色、统一账号及授权范围相关的持久化访问。 */
@Mapper
public interface AdminAccessMapper {
    List<SysMenu> findAllMenus();

    List<Long> findMenuIdsByRoleId(@Param("roleId") long roleId);

    List<Long> findExistingMenuIds(@Param("ids") Collection<Long> ids);

    List<String> findPermissionCodesByMenuIds(@Param("ids") Collection<Long> ids);

    List<SysRole> findRoles(@Param("name") String name, @Param("status") Integer status,
                            @Param("offset") int offset, @Param("pageSize") int pageSize);

    long countRoles(@Param("name") String name, @Param("status") Integer status);

    SysRole findRoleById(@Param("id") long id);

    SysRole findRoleByCode(@Param("roleCode") String roleCode);

    /**
     * 批量读取角色，供商家列表批量校验角色状态使用。
     *
     * @param ids 角色 ID 集合
     * @return 角色列表
     */
    List<SysRole> findRoleByIds(@Param("ids") Collection<Long> ids);

    int insertRole(SysRole role);

    int deleteRoleMenusByRoleIds(@Param("roleIds") Collection<Long> roleIds);

    int insertRoleMenus(@Param("roleId") long roleId, @Param("menuIds") Collection<Long> menuIds);

    List<AccountIdentity> findUsers(@Param("username") String username, @Param("email") String email,
                                    @Param("accountType") Integer accountType, @Param("status") Integer status,
                                    @Param("offset") int offset, @Param("pageSize") int pageSize);

    long countUsers(@Param("username") String username, @Param("email") String email,
                    @Param("accountType") Integer accountType, @Param("status") Integer status);

    long countByUsername(@Param("username") String username, @Param("excludeId") Long excludeId);

    long countByEmail(@Param("email") String email, @Param("excludeId") Long excludeId);

    long countByPhone(@Param("phone") String phone, @Param("excludeId") Long excludeId);

    int insertUser(SysUser user);

    int updateUserProfile(SysUser user);

    int updateUserPassword(@Param("id") long id, @Param("passwordHash") String passwordHash);

    int updateUserStatus(@Param("id") long id, @Param("status") int status);

    /** 批量读取当前有效的管理员账号，供“最后管理权限”校验使用。 */
    List<AccountIdentity> findEnabledAdmins();
}
