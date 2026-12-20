package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 普通用户、商家和管理员的统一账号（{@code sys_user}）。
 */
@Getter
@Setter
public class SysUser {

    /** 用户 ID。 */
    private Long id;

    /** 所属角色 ID，账号类型从角色获取。 */
    private Long roleId;

    /** 登录用户名。 */
    private String username;

    /** 密码哈希，仅用于身份验证。 */
    private String passwordHash;

    /** 昵称，可为空。 */
    private String nickname;

    /** 真实姓名，可为空。 */
    private String realName;

    /** 头像地址，可为空。 */
    private String avatarUrl;

    /** 邮箱，统一小写，可为空。 */
    private String email;

    /** 手机号，统一格式，可为空。 */
    private String phone;

    /** 性别，0 未知，1 男，2 女。 */
    private Integer gender;

    /** 状态，-1 封禁，0 未激活，1 正常。 */
    private Integer status;

    /** 删除标记，0 正常，1 逻辑删除。 */
    private Integer isDeleted;

    /** 注册时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
