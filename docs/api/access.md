# 菜单、角色与账号管理

[接口目录与通用约定](README.md) · [OpenAPI](openapi.yaml)

账号表中的 role_id 指向角色主键。accountType 是该角色对应的账号类型。服务端先校验角色和操作权限，再限定数据归属。菜单树的 children 递归使用同一结构。

| 接口 | Method | Path | 访问范围 |
| --- | --- | --- | --- |
| [当前权限菜单](#当前权限菜单) | GET | `/api/v1/admin/menus/me` | 管理员 |
| [商家当前权限菜单](#商家当前权限菜单) | GET | `/api/v1/merchant/menus/me` | 商家 |
| [完整菜单树](#完整菜单树) | GET | `/api/v1/admin/menus` | 管理员 |
| [角色分页](#角色分页) | GET | `/api/v1/admin/roles` | 管理员 |
| [添加角色](#添加角色) | POST | `/api/v1/admin/roles` | 管理员 |
| [已选菜单](#已选菜单) | GET | `/api/v1/admin/roles/{roleId}/menus` | 管理员 |
| [更新角色菜单](#更新角色菜单) | PUT | `/api/v1/admin/roles/{roleId}/menus` | 管理员 |
| [账号分页](#账号分页) | GET | `/api/v1/admin/users` | 管理员 |
| [添加普通用户](#添加普通用户) | POST | `/api/v1/admin/users` | 管理员 |
| [账号详情](#账号详情) | GET | `/api/v1/admin/users/{userId}` | 管理员 |
| [切换账号状态](#切换账号状态) | PUT | `/api/v1/admin/users/{userId}/status` | 管理员 |

## 当前权限菜单

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/menus/me`
- **Method 请求类型** `GET`
- **接口描述** 返回当前管理员获授权且启用的菜单及操作树，按同级顺序排列。
- **访问权限** 管理员

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |

### 3. 返回参数

成功响应 `Result<List<MenuVO>>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`MenuVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MenuVO.java) 数组 | 是 | 否 | 菜单与操作权限节点列表 |
| `data[].id` | `string` | 是 | 否 | 菜单 ID |
| `data[].parentId` | `string` | 否 | 是 | 上级菜单 ID，根节点为空 |
| `data[].menuCode` | `string` | 是 | 否 | 唯一菜单编码，最多 64 个字符 |
| `data[].name` | `string` | 是 | 否 | 菜单名称，最多 50 个字符 |
| `data[].menuType` | `integer` | 是 | 否 | 节点类型，1 目录，2 页面，3 操作 |
| `data[].routePath` | `string` | 否 | 是 | 前端路由，最多 200 个字符 |
| `data[].permissionCode` | `string` | 否 | 是 | 后端操作权限标识，最多 100 个字符 |
| `data[].sortOrder` | `integer` | 是 | 否 | 展示顺序，数值小的在前，≥ 0 |
| `data[].status` | `integer` | 是 | 否 | 启用状态，0 停用，1 启用 |
| `data[].children` | [`MenuVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MenuVO.java) 数组 | 是 | 否 | 下级节点，结构与当前节点相同，叶节点返回空数组 |

## 商家当前权限菜单

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/menus/me`
- **Method 请求类型** `GET`
- **接口描述** 返回当前商家获授权且启用的工作台菜单及操作树，按同级顺序排列。
- **访问权限** 商家

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |

### 3. 返回参数

成功响应 `Result<List<MenuVO>>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`MenuVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MenuVO.java) 数组 | 是 | 否 | 菜单与操作权限节点列表 |
| `data[].id` | `string` | 是 | 否 | 菜单 ID |
| `data[].parentId` | `string` | 否 | 是 | 上级菜单 ID，根节点为空 |
| `data[].menuCode` | `string` | 是 | 否 | 唯一菜单编码，最多 64 个字符 |
| `data[].name` | `string` | 是 | 否 | 菜单名称，最多 50 个字符 |
| `data[].menuType` | `integer` | 是 | 否 | 节点类型，1 目录，2 页面，3 操作 |
| `data[].routePath` | `string` | 否 | 是 | 前端路由，最多 200 个字符 |
| `data[].permissionCode` | `string` | 否 | 是 | 后端操作权限标识，最多 100 个字符 |
| `data[].sortOrder` | `integer` | 是 | 否 | 展示顺序，数值小的在前，≥ 0 |
| `data[].status` | `integer` | 是 | 否 | 启用状态，0 停用，1 启用 |
| `data[].children` | [`MenuVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MenuVO.java) 数组 | 是 | 否 | 下级节点，结构与当前节点相同，叶节点返回空数组 |

## 完整菜单树

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/menus`
- **Method 请求类型** `GET`
- **接口描述** 返回可分配的完整菜单树，供管理员编辑角色权限。
- **访问权限** 管理员，需 `role:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |

### 3. 返回参数

成功响应 `Result<List<MenuVO>>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`MenuVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MenuVO.java) 数组 | 是 | 否 | 菜单与操作权限节点列表 |
| `data[].id` | `string` | 是 | 否 | 菜单 ID |
| `data[].parentId` | `string` | 否 | 是 | 上级菜单 ID，根节点为空 |
| `data[].menuCode` | `string` | 是 | 否 | 唯一菜单编码，最多 64 个字符 |
| `data[].name` | `string` | 是 | 否 | 菜单名称，最多 50 个字符 |
| `data[].menuType` | `integer` | 是 | 否 | 节点类型，1 目录，2 页面，3 操作 |
| `data[].routePath` | `string` | 否 | 是 | 前端路由，最多 200 个字符 |
| `data[].permissionCode` | `string` | 否 | 是 | 后端操作权限标识，最多 100 个字符 |
| `data[].sortOrder` | `integer` | 是 | 否 | 展示顺序，数值小的在前，≥ 0 |
| `data[].status` | `integer` | 是 | 否 | 启用状态，0 停用，1 启用 |
| `data[].children` | [`MenuVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MenuVO.java) 数组 | 是 | 否 | 下级节点，结构与当前节点相同，叶节点返回空数组 |

## 角色分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/roles`
- **Method 请求类型** `GET`
- **接口描述** 按名称和启用状态查询角色，返回每个角色所属的账号类型。
- **访问权限** 管理员，需 `role:manage`

### 2. 请求参数

请求模型 [`RolePageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/RolePageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `name` | Query | `string` | 否 | 角色名称，最多 50 个字符 |
| `status` | Query | `integer` | 否 | 启用状态，0 停用，1 启用 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`RoleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/RoleVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`RoleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/RoleVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 角色 ID |
| `data.records[].roleCode` | `string` | 是 | 否 | 唯一角色编码，最多 50 个字符 |
| `data.records[].name` | `string` | 是 | 否 | 角色名称，最多 50 个字符 |
| `data.records[].accountType` | `integer` | 是 | 否 | 账号类型，1 管理员，2 普通用户，3 商家 |
| `data.records[].status` | `integer` | 是 | 否 | 启用状态，0 停用，1 启用 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": {
    "total": 1,
    "records": [
      {
        "id": "17",
        "roleCode": "SHOP_STAFF",
        "name": "店铺经营",
        "accountType": 3,
        "status": 1,
        "createdAt": "2026-11-18T09:00:00+08:00",
        "updatedAt": "2026-11-18T09:00:00+08:00"
      }
    ]
  }
}
```

## 添加角色

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/roles`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 创建角色并指定账号类型。角色编码须唯一，新增角色初始没有已分配菜单。
- **访问权限** 管理员，需 `role:manage`

### 2. 请求参数

请求模型 [`RoleCreateDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/RoleCreateDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `roleCode` | Body | `string` | 是 | 唯一角色编码，最多 50 个字符 |
| `name` | Body | `string` | 是 | 角色名称，最多 50 个字符 |
| `accountType` | Body | `integer` | 是 | 账号类型，1 管理员，2 普通用户，3 商家 |
| `status` | Body | `integer` | 否 | 启用状态，0 停用，1 启用 |

请求体示例

```json
{
  "roleCode": "SHOP_STAFF",
  "name": "店铺经营",
  "accountType": 3,
  "status": 1
}
```

### 3. 返回参数

成功响应 `Result<RoleVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`RoleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/RoleVO.java) | 是 | 否 | 系统角色 |
| `data.id` | `string` | 是 | 否 | 角色 ID |
| `data.roleCode` | `string` | 是 | 否 | 唯一角色编码，最多 50 个字符 |
| `data.name` | `string` | 是 | 否 | 角色名称，最多 50 个字符 |
| `data.accountType` | `integer` | 是 | 否 | 账号类型，1 管理员，2 普通用户，3 商家 |
| `data.status` | `integer` | 是 | 否 | 启用状态，0 停用，1 启用 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 已选菜单

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/roles/{roleId}/menus`
- **Method 请求类型** `GET`
- **接口描述** 查询指定角色已选的菜单和操作 ID，供权限树回显。
- **访问权限** 管理员，需 `role:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `roleId` | Path | `string` | 是 | 角色 ID，取自角色表主键 |

### 3. 返回参数

成功响应 `Result<List<String>>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `string[]` | 是 | 否 | 已选菜单和操作节点的 ID 数组 |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": [
    "5",
    "12",
    "18"
  ]
}
```

## 更新角色菜单

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/roles/{roleId}/menus`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 整体替换角色菜单关联。校验所有节点及授权范围，禁止越权授予或移除最后一个有效管理员的管理权限。
- **访问权限** 管理员，需 `role:manage`

### 2. 请求参数

请求模型 [`RoleMenusUpdateDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/RoleMenusUpdateDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `roleId` | Path | `string` | 是 | 角色 ID，取自角色表主键 |
| `menuIds` | Body | `string[]` | 是 | 完整的菜单与权限节点 ID 集合，空数组表示清空，最多 100 项 |

请求体示例

```json
{
  "menuIds": [
    "5",
    "12",
    "18"
  ]
}
```

### 3. 返回参数

成功响应 `Result<Void>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `null` | 是 | 是 | 无业务数据，固定为 null |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": null
}
```

## 账号分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/users`
- **Method 请求类型** `GET`
- **接口描述** 按用户名、邮箱、账号类型和状态组合查询统一账号。
- **访问权限** 管理员，需 `user:manage`

### 2. 请求参数

请求模型 [`UserPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/UserPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `username` | Query | `string` | 否 | 登录用户名，最多 50 个字符 |
| `email` | Query | `string` | 否 | 邮箱地址，最多 128 个字符 |
| `accountType` | Query | `integer` | 否 | 账号类型，1 管理员，2 普通用户，3 商家 |
| `status` | Query | `integer` | 否 | 账号状态，-1 封禁，0 未激活，1 正常 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`UserVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/UserVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`UserVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/UserVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 账号 ID |
| `data.records[].username` | `string` | 是 | 否 | 登录用户名，最多 50 个字符 |
| `data.records[].roleId` | `string` | 是 | 否 | 角色 ID，取自角色表主键 |
| `data.records[].accountType` | `integer` | 是 | 否 | 账号类型，1 管理员，2 普通用户，3 商家 |
| `data.records[].status` | `integer` | 是 | 否 | 账号状态，-1 封禁，0 未激活，1 正常 |
| `data.records[].nickname` | `string` | 否 | 是 | 昵称，最多 50 个字符 |
| `data.records[].realName` | `string` | 否 | 是 | 真实姓名，最多 50 个字符 |
| `data.records[].avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.records[].email` | `string` | 否 | 是 | 邮箱地址，最多 128 个字符 |
| `data.records[].phone` | `string` | 否 | 是 | 手机号码，最多 20 个字符 |
| `data.records[].gender` | `integer` | 是 | 否 | 性别，0 未知，1 男，2 女 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 添加普通用户

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/users`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 由管理员创建普通用户，角色由服务端指定，用户名及联系方式须唯一。
- **访问权限** 管理员，需 `user:manage`

### 2. 请求参数

请求模型 [`UserCreateDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/UserCreateDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `username` | Body | `string` | 是 | 登录用户名，最多 50 个字符 |
| `password` | Body | `string` | 是 | 登录密码，8 至 64 个字符 |
| `email` | Body | `string` | 是 | 邮箱地址，最多 128 个字符 |
| `phone` | Body | `string` | 是 | 手机号码，最多 20 个字符 |

请求体示例

```json
{
  "username": "reader02",
  "password": "Example2026!",
  "email": "new@example.com",
  "phone": "13900000000"
}
```

### 3. 返回参数

成功响应 `Result<UserVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`UserVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/UserVO.java) | 是 | 否 | 账号资料 |
| `data.id` | `string` | 是 | 否 | 账号 ID |
| `data.username` | `string` | 是 | 否 | 登录用户名，最多 50 个字符 |
| `data.roleId` | `string` | 是 | 否 | 角色 ID，取自角色表主键 |
| `data.accountType` | `integer` | 是 | 否 | 账号类型，1 管理员，2 普通用户，3 商家 |
| `data.status` | `integer` | 是 | 否 | 账号状态，-1 封禁，0 未激活，1 正常 |
| `data.nickname` | `string` | 否 | 是 | 昵称，最多 50 个字符 |
| `data.realName` | `string` | 否 | 是 | 真实姓名，最多 50 个字符 |
| `data.avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.email` | `string` | 否 | 是 | 邮箱地址，最多 128 个字符 |
| `data.phone` | `string` | 否 | 是 | 手机号码，最多 20 个字符 |
| `data.gender` | `integer` | 是 | 否 | 性别，0 未知，1 男，2 女 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 账号详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/users/{userId}`
- **Method 请求类型** `GET`
- **接口描述** 查看指定账号及其角色资料，排除已删除账号。
- **访问权限** 管理员，需 `user:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `userId` | Path | `string` | 是 | 用户账号 ID |

### 3. 返回参数

成功响应 `Result<UserVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`UserVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/UserVO.java) | 是 | 否 | 账号资料 |
| `data.id` | `string` | 是 | 否 | 账号 ID |
| `data.username` | `string` | 是 | 否 | 登录用户名，最多 50 个字符 |
| `data.roleId` | `string` | 是 | 否 | 角色 ID，取自角色表主键 |
| `data.accountType` | `integer` | 是 | 否 | 账号类型，1 管理员，2 普通用户，3 商家 |
| `data.status` | `integer` | 是 | 否 | 账号状态，-1 封禁，0 未激活，1 正常 |
| `data.nickname` | `string` | 否 | 是 | 昵称，最多 50 个字符 |
| `data.realName` | `string` | 否 | 是 | 真实姓名，最多 50 个字符 |
| `data.avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.email` | `string` | 否 | 是 | 邮箱地址，最多 128 个字符 |
| `data.phone` | `string` | 否 | 是 | 手机号码，最多 20 个字符 |
| `data.gender` | `integer` | 是 | 否 | 性别，0 未知，1 男，2 女 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 切换账号状态

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/users/{userId}/status`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 切换指定账号的状态，禁止将自己设为未激活或封禁。封禁后使现有令牌失效。
- **访问权限** 管理员，需 `user:manage`

### 2. 请求参数

请求模型 [`AccountStatusDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AccountStatusDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `userId` | Path | `string` | 是 | 用户账号 ID |
| `status` | Body | `integer` | 是 | 账号状态，-1 封禁，0 未激活，1 正常 |

请求体示例

```json
{
  "status": -1
}
```

### 3. 返回参数

成功响应 `Result<UserVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`UserVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/UserVO.java) | 是 | 否 | 账号资料 |
| `data.id` | `string` | 是 | 否 | 账号 ID |
| `data.username` | `string` | 是 | 否 | 登录用户名，最多 50 个字符 |
| `data.roleId` | `string` | 是 | 否 | 角色 ID，取自角色表主键 |
| `data.accountType` | `integer` | 是 | 否 | 账号类型，1 管理员，2 普通用户，3 商家 |
| `data.status` | `integer` | 是 | 否 | 账号状态，-1 封禁，0 未激活，1 正常 |
| `data.nickname` | `string` | 否 | 是 | 昵称，最多 50 个字符 |
| `data.realName` | `string` | 否 | 是 | 真实姓名，最多 50 个字符 |
| `data.avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.email` | `string` | 否 | 是 | 邮箱地址，最多 128 个字符 |
| `data.phone` | `string` | 否 | 是 | 手机号码，最多 20 个字符 |
| `data.gender` | `integer` | 是 | 否 | 性别，0 未知，1 男，2 女 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
