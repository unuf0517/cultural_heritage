package com.culturalheritage.service;

import com.culturalheritage.auth.AccountIdentity;
import com.culturalheritage.auth.JwtSessions;
import com.culturalheritage.dto.AccountStatusDTO;
import com.culturalheritage.dto.RoleCreateDTO;
import com.culturalheritage.dto.RoleMenusUpdateDTO;
import com.culturalheritage.dto.RolePageQueryDTO;
import com.culturalheritage.dto.UserCreateDTO;
import com.culturalheritage.dto.UserPageQueryDTO;
import com.culturalheritage.entity.SysRole;
import com.culturalheritage.entity.SysUser;
import com.culturalheritage.exception.BusinessException;
import com.culturalheritage.mapper.AccountMapper;
import com.culturalheritage.mapper.AdminAccessMapper;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.service.support.AdminValues;
import com.culturalheritage.service.support.ViewMapper;
import com.culturalheritage.vo.MenuVO;
import com.culturalheritage.vo.RoleVO;
import com.culturalheritage.vo.UserVO;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 管理端菜单树、角色授权及统一账号管理。
 */
@Service
public class AdminAccessService {
    private final LoginService login;
    private final AccountMapper accounts;
    private final AdminAccessMapper access;
    private final JwtSessions sessions;
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();

    public AdminAccessService(LoginService login, AccountMapper accounts, AdminAccessMapper access,
                              JwtSessions sessions) {
        this.login = login;
        this.accounts = accounts;
        this.access = access;
        this.sessions = sessions;
    }

    /**
     * 返回完整可分配菜单树。
     *
     * @param header 管理端 Bearer 请求头
     * @return 完整菜单树
     */
    public List<MenuVO> menus(String header) {
        login.requireAdmin(header, "role:manage");
        return ViewMapper.menuTree(access.findAllMenus());
    }

    /**
     * 按名称和状态分页查询角色。
     *
     * @param header 管理端 Bearer 请求头
     * @param query 筛选与分页参数
     * @return 角色分页
     */
    public PageResult roles(String header, RolePageQueryDTO query) {
        login.requireAdmin(header, "role:manage");
        RolePageQueryDTO request = query == null ? new RolePageQueryDTO() : query;
        String name = AdminValues.text(request.getName(), 50);
        Integer status = AdminValues.optionalEnum(request.getStatus(), 0, 1);
        int page = AdminValues.page(request.getPage());
        int size = AdminValues.pageSize(request.getPageSize());
        List<SysRole> roles = access.findRoles(name, status, AdminValues.offset(page, size), size);
        List<RoleVO> records = new ArrayList<>();
        for (SysRole role : roles) {
            records.add(ViewMapper.role(role));
        }
        return ViewMapper.page(access.countRoles(name, status), records);
    }

    /**
     * 新增一个尚无菜单授权的角色。
     *
     * @param header 管理端 Bearer 请求头
     * @param request 角色编码、名称、账号类型和状态
     * @return 新角色
     */
    @Transactional
    public RoleVO createRole(String header, RoleCreateDTO request) {
        login.requireAdmin(header, "role:manage");
        if (request == null) {
            throw AdminValues.bad("请填写角色信息");
        }
        SysRole role = new SysRole();
        role.setRoleCode(AdminValues.required(request.getRoleCode(), 50));
        role.setName(AdminValues.required(request.getName(), 50));
        role.setAccountType(AdminValues.requiredEnum(request.getAccountType(), 1, 2, 3));
        role.setStatus(request.getStatus() == null ? 1 : AdminValues.requiredEnum(request.getStatus(), 0, 1));
        if (access.findRoleByCode(role.getRoleCode()) != null) {
            throw AdminValues.conflict("角色编码已存在");
        }
        try {
            access.insertRole(role);
        } catch (DuplicateKeyException exception) {
            throw AdminValues.conflict("角色编码已存在");
        }
        return ViewMapper.role(access.findRoleById(role.getId()));
    }

    /**
     * 查询角色已选菜单和操作节点 ID。
     *
     * @param header 管理端 Bearer 请求头
     * @param roleId 角色 ID
     * @return 菜单节点 ID 字符串列表
     */
    public List<String> roleMenus(String header, long roleId) {
        login.requireAdmin(header, "role:manage");
        role(roleId);
        return stringIds(access.findMenuIdsByRoleId(roleId));
    }

    /**
     * 整体替换角色菜单，限制授权范围并保证仍存在可审批的有效管理员。
     *
     * @param header 管理端 Bearer 请求头
     * @param roleId 角色 ID
     * @param request 完整菜单 ID 列表
     */
    @Transactional
    public void updateRoleMenus(String header, long roleId, RoleMenusUpdateDTO request) {
        AccountIdentity operator = login.requireAdmin(header, "role:manage");
        SysRole role = role(roleId);
        if (request == null) {
            throw AdminValues.bad("请提交完整菜单列表");
        }
        List<Long> requested = AdminValues.ids(request.getMenuIds(), 100, true);
        if (!requested.isEmpty() && access.findExistingMenuIds(requested).size() != requested.size()) {
            throw AdminValues.bad("存在无效的菜单节点");
        }
        Set<Long> ownMenus = new HashSet<>(access.findMenuIdsByRoleId(operator.getRoleId()));
        if (!ownMenus.containsAll(requested)) {
            throw AdminValues.forbidden("不能授予自身未拥有的权限");
        }
        if (Integer.valueOf(1).equals(role.getAccountType()) && !hasApprovalAdminAfter(role.getId(), requested)) {
            throw AdminValues.conflict("必须保留至少一个具备审批权限的有效管理员");
        }
        access.deleteRoleMenusByRoleIds(List.of(roleId));
        if (!requested.isEmpty()) {
            access.insertRoleMenus(roleId, requested);
        }
    }

    /**
     * 分页查询统一账号，可按账号类型和状态组合筛选。
     *
     * @param header 管理端 Bearer 请求头
     * @param query 筛选与分页参数
     * @return 账号分页
     */
    public PageResult users(String header, UserPageQueryDTO query) {
        login.requireAdmin(header, "user:manage");
        UserPageQueryDTO request = query == null ? new UserPageQueryDTO() : query;
        String username = AdminValues.text(request.getUsername(), 50);
        String email = AdminValues.email(request.getEmail());
        Integer accountType = AdminValues.optionalEnum(request.getAccountType(), 1, 2, 3);
        Integer status = AdminValues.optionalEnum(request.getStatus(), -1, 0, 1);
        int page = AdminValues.page(request.getPage());
        int size = AdminValues.pageSize(request.getPageSize());
        List<AccountIdentity> rows = access.findUsers(username, email, accountType, status,
                AdminValues.offset(page, size), size);
        List<UserVO> records = new ArrayList<>();
        for (AccountIdentity row : rows) {
            records.add(ViewMapper.user(row));
        }
        return ViewMapper.page(access.countUsers(username, email, accountType, status), records);
    }

    /**
     * 创建普通用户，角色由服务端固定为启用的 USER 角色。
     *
     * @param header 管理端 Bearer 请求头
     * @param request 用户名、密码、邮箱、手机号
     * @return 新账号资料
     */
    @Transactional
    public UserVO createUser(String header, UserCreateDTO request) {
        login.requireAdmin(header, "user:manage");
        if (request == null) {
            throw AdminValues.bad("请填写用户信息");
        }
        String username = AdminValues.required(request.getUsername(), 50);
        String password = AdminValues.password(request.getPassword());
        String email = requireEmail(request.getEmail());
        String phone = requirePhone(request.getPhone());
        if (access.countByUsername(username, null) > 0) {
            throw AdminValues.conflict("用户名已存在");
        }
        if (access.countByEmail(email, null) > 0) {
            throw AdminValues.conflict("邮箱已被使用");
        }
        if (access.countByPhone(phone, null) > 0) {
            throw AdminValues.conflict("手机号已被使用");
        }
        SysRole role = access.findRoleByCode("USER");
        if (role == null || !Integer.valueOf(2).equals(role.getAccountType())
                || !Integer.valueOf(1).equals(role.getStatus())) {
            throw AdminValues.conflict("普通用户默认角色不可用");
        }
        SysUser user = new SysUser();
        user.setRoleId(role.getId());
        user.setUsername(username);
        user.setPasswordHash(passwords.encode(password));
        user.setEmail(email);
        user.setPhone(phone);
        user.setGender(0);
        user.setStatus(1);
        user.setIsDeleted(0);
        try {
            access.insertUser(user);
        } catch (DuplicateKeyException exception) {
            throw AdminValues.conflict("用户名、邮箱或手机号已存在");
        }
        return ViewMapper.user(accounts.findById(user.getId()));
    }

    /**
     * 查询指定未删除账号及其当前角色。
     *
     * @param header 管理端 Bearer 请求头
     * @param userId 账号 ID
     * @return 账号资料
     */
    public UserVO user(String header, long userId) {
        login.requireAdmin(header, "user:manage");
        AccountIdentity user = accounts.findById(userId);
        if (user == null || Integer.valueOf(1).equals(user.getIsDeleted())) {
            throw AdminValues.notFound("账号");
        }
        return ViewMapper.user(user);
    }

    /**
     * 修改非本人账号状态；封禁或停用后立即注销该账号有效会话。
     *
     * @param header 管理端 Bearer 请求头
     * @param userId 目标账号 ID
     * @param request 目标状态
     * @return 更新后的账号资料
     */
    @Transactional
    public UserVO updateUserStatus(String header, long userId, AccountStatusDTO request) {
        AccountIdentity admin = login.requireAdmin(header, "user:manage");
        if (request == null) {
            throw AdminValues.bad("请填写目标状态");
        }
        int status = AdminValues.requiredEnum(request.getStatus(), -1, 0, 1);
        AccountIdentity target = accounts.findById(userId);
        if (target == null || Integer.valueOf(1).equals(target.getIsDeleted())) {
            throw AdminValues.notFound("账号");
        }
        if (target.getId().equals(admin.getId()) && status != 1) {
            throw AdminValues.conflict("不能停用当前登录的管理员账号");
        }
        access.updateUserStatus(userId, status);
        if (status != 1) {
            sessions.revokeUser(userId);
        }
        return ViewMapper.user(accounts.findById(userId));
    }

    private SysRole role(long roleId) {
        SysRole role = access.findRoleById(roleId);
        if (role == null) {
            throw AdminValues.notFound("角色");
        }
        return role;
    }

    private boolean hasApprovalAdminAfter(long changedRoleId, List<Long> requestedMenuIds) {
        List<AccountIdentity> admins = access.findEnabledAdmins();
        if (admins.isEmpty()) {
            return false;
        }
        Map<Long, Boolean> roleHasApproval = new HashMap<>();
        for (AccountIdentity admin : admins) {
            Long roleId = admin.getRoleId();
            Boolean has = roleHasApproval.get(roleId);
            if (has == null) {
                List<String> permissions;
                if (roleId == changedRoleId) {
                    permissions = requestedMenuIds.isEmpty()
                            ? List.of() : access.findPermissionCodesByMenuIds(requestedMenuIds);
                } else {
                    permissions = accounts.findPermissionCodes(roleId);
                }
                has = permissions.contains("application:manage");
                roleHasApproval.put(roleId, has);
            }
            if (has) {
                return true;
            }
        }
        return false;
    }

    private static List<String> stringIds(List<Long> ids) {
        List<String> values = new ArrayList<>();
        for (Long id : ids) {
            values.add(String.valueOf(id));
        }
        return values;
    }

    private static String requireEmail(String value) {
        String result = AdminValues.email(value);
        if (result == null) {
            throw AdminValues.bad("请填写邮箱");
        }
        return result;
    }

    private static String requirePhone(String value) {
        String result = AdminValues.phone(value);
        if (result == null) {
            throw AdminValues.bad("请填写手机号");
        }
        return result;
    }
}
