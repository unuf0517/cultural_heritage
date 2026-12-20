package com.culturalheritage.controller.admin;

import com.culturalheritage.dto.AccountStatusDTO;
import com.culturalheritage.dto.RoleCreateDTO;
import com.culturalheritage.dto.RoleMenusUpdateDTO;
import com.culturalheritage.dto.RolePageQueryDTO;
import com.culturalheritage.dto.UserCreateDTO;
import com.culturalheritage.dto.UserPageQueryDTO;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.result.Result;
import com.culturalheritage.service.AdminAccessService;
import com.culturalheritage.vo.MenuVO;
import com.culturalheritage.vo.RoleVO;
import com.culturalheritage.vo.UserVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端菜单树、角色授权和统一账号接口。
 */
@RestController
public class AdminAccessController {
    private final AdminAccessService service;

    public AdminAccessController(AdminAccessService service) {
        this.service = service;
    }

    /**
     * 查询可分配的完整菜单树。
     *
     * @param token 管理端 Bearer 请求头
     * @return 完整菜单树
     */
    @GetMapping("/admin/menus")
    public Result<List<MenuVO>> menus(@RequestHeader(name = "Authorization", required = false) String token) {
        return Result.success(service.menus(token));
    }

    /**
     * 按名称和状态分页查询角色。
     *
     * @param token 管理端 Bearer 请求头
     * @param query 角色查询条件
     * @return 角色分页
     */
    @GetMapping("/admin/roles")
    public Result<PageResult> roles(@RequestHeader(name = "Authorization", required = false) String token,
                                    RolePageQueryDTO query) {
        return Result.success(service.roles(token, query));
    }

    /**
     * 新增角色并返回角色信息。
     *
     * @param token 管理端 Bearer 请求头
     * @param request 角色信息
     * @return 新角色
     */
    @PostMapping("/admin/roles")
    public Result<RoleVO> createRole(@RequestHeader(name = "Authorization", required = false) String token,
                                     @RequestBody RoleCreateDTO request) {
        return Result.success(service.createRole(token, request));
    }

    /**
     * 查询角色已选菜单和操作节点。
     *
     * @param token 管理端 Bearer 请求头
     * @param roleId 角色 ID
     * @return 已选菜单 ID 字符串列表
     */
    @GetMapping("/admin/roles/{roleId}/menus")
    public Result<List<String>> roleMenus(@RequestHeader(name = "Authorization", required = false) String token,
                                          @PathVariable long roleId) {
        return Result.success(service.roleMenus(token, roleId));
    }

    /**
     * 整体替换角色菜单。
     *
     * @param token 管理端 Bearer 请求头
     * @param roleId 角色 ID
     * @param request 完整菜单 ID 列表
     * @return 更新结果
     */
    @PutMapping("/admin/roles/{roleId}/menus")
    public Result<Void> updateRoleMenus(@RequestHeader(name = "Authorization", required = false) String token,
                                        @PathVariable long roleId,
                                        @RequestBody RoleMenusUpdateDTO request) {
        service.updateRoleMenus(token, roleId, request);
        return Result.success();
    }

    /**
     * 按用户名、邮箱、类型和状态分页查询统一账号。
     *
     * @param token 管理端 Bearer 请求头
     * @param query 账号查询条件
     * @return 账号分页
     */
    @GetMapping("/admin/users")
    public Result<PageResult> users(@RequestHeader(name = "Authorization", required = false) String token,
                                    UserPageQueryDTO query) {
        return Result.success(service.users(token, query));
    }

    /**
     * 创建普通用户并返回账号资料。
     *
     * @param token 管理端 Bearer 请求头
     * @param request 用户信息
     * @return 新账号资料
     */
    @PostMapping("/admin/users")
    public Result<UserVO> createUser(@RequestHeader(name = "Authorization", required = false) String token,
                                     @RequestBody UserCreateDTO request) {
        return Result.success(service.createUser(token, request));
    }

    /**
     * 查询单个未删除账号资料。
     *
     * @param token 管理端 Bearer 请求头
     * @param userId 账号 ID
     * @return 账号资料
     */
    @GetMapping("/admin/users/{userId}")
    public Result<UserVO> user(@RequestHeader(name = "Authorization", required = false) String token,
                               @PathVariable long userId) {
        return Result.success(service.user(token, userId));
    }

    /**
     * 修改指定账号状态。
     *
     * @param token 管理端 Bearer 请求头
     * @param userId 账号 ID
     * @param request 目标状态
     * @return 更新后的账号
     */
    @PutMapping("/admin/users/{userId}/status")
    public Result<UserVO> updateUserStatus(@RequestHeader(name = "Authorization", required = false) String token,
                                           @PathVariable long userId,
                                           @RequestBody AccountStatusDTO request) {
        return Result.success(service.updateUserStatus(token, userId, request));
    }
}
