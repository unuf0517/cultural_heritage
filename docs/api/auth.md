# 注册、登录与个人中心

[接口目录与通用约定](README.md) · [OpenAPI](openapi.yaml)

普通用户和商家通过邮箱验证码登录用户端。管理员从独立页面使用用户名、密码和图形验证码登录管理端。入驻通过后，有效用户端会话可直接进入商家工作台。身份和权限以服务端实时查询为准。登录、改密和验证码请求中的凭证均不得写入日志。

已接入邮件登录、管理员登录、退出、两端个人资料查询和认证后的菜单入口。注册、资料修改及商家经营业务待实现。配置缺失或依赖不可用时，已接入的登录相关接口可返回 HTTP 503，响应沿用 Result。

| 接口 | Method | Path | 访问范围 |
| --- | --- | --- | --- |
| [发送邮箱验证码](#发送邮箱验证码) | POST | `/api/v1/auth/codes` | 公开 |
| [管理员图形验证码](#管理员图形验证码) | GET | `/api/v1/auth/captcha` | 公开 |
| [注册](#注册) | POST | `/api/v1/auth/register` | 公开 |
| [用户端验证码登录](#用户端验证码登录) | POST | `/api/v1/auth/login` | 公开 |
| [管理员登录](#管理员登录) | POST | `/api/v1/admin/auth/login` | 公开 |
| [退出登录](#退出登录) | POST | `/api/v1/auth/logout` | 三端登录账号 |
| [本人资料](#本人资料) | GET | `/api/v1/app/profile` | 普通用户、商家 |
| [管理员本人资料](#管理员本人资料) | GET | `/api/v1/admin/profile` | 管理员 |
| [修改资料](#修改资料) | PUT | `/api/v1/app/profile` | 普通用户、商家 |
| [管理员修改资料](#管理员修改资料) | PUT | `/api/v1/admin/profile` | 管理员 |
| [修改头像](#修改头像) | PUT | `/api/v1/app/profile/avatar` | 普通用户、商家 |
| [管理员修改头像](#管理员修改头像) | PUT | `/api/v1/admin/profile/avatar` | 管理员 |
| [修改密码](#修改密码) | PUT | `/api/v1/app/profile/password` | 普通用户、商家 |
| [管理员修改密码](#管理员修改密码) | PUT | `/api/v1/admin/profile/password` | 管理员 |

## 发送邮箱验证码

### 1. 基本信息

- **Path 请求地址** `/api/v1/auth/codes`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 向启用账号的邮箱发送 5 分钟有效的验证码。普通用户和商家用于登录，管理员仅用于本人联系方式修改时的身份核验；响应统一返回受理结果，频繁发送返回 429。
- **访问权限** 公开

### 2. 请求参数

请求模型 [`EmailCodeDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/EmailCodeDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `email` | Body | `string` | 是 | 邮箱地址，最多 128 个字符 |
| `purpose` | Body | `string` | 是 | 当前实现接受 login |

请求体示例

```json
{
  "email": "reader@example.com",
  "purpose": "login"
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

## 管理员图形验证码

### 1. 基本信息

- **Path 请求地址** `/api/v1/auth/captcha`
- **Method 请求类型** `GET`
- **接口描述** 生成一次管理员登录挑战，返回图片和配套的验证码标识。
- **访问权限** 公开

### 2. 请求参数

无请求参数。

### 3. 返回参数

成功响应 `Result<CaptchaVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`CaptchaVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CaptchaVO.java) | 是 | 否 | 图形验证码 |
| `data.captchaId` | `string` | 是 | 否 | 本次图形验证码标识 |
| `data.image` | `string` | 是 | 否 | 验证码图片的 Base64 数据 URI |

## 注册

### 1. 基本信息

- **Path 请求地址** `/api/v1/auth/register`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 校验用户名、邮箱和手机号唯一性，核对两次密码和邮箱验证码，按普通用户角色创建账号。
- **访问权限** 公开

### 2. 请求参数

请求模型 [`RegisterDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/RegisterDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `username` | Body | `string` | 是 | 登录用户名，最多 50 个字符 |
| `password` | Body | `string` | 是 | 登录密码，8 至 64 个字符 |
| `confirmPassword` | Body | `string` | 是 | 再次输入密码，须与本次设置的密码一致，8 至 64 个字符 |
| `email` | Body | `string` | 是 | 邮箱地址，最多 128 个字符 |
| `phone` | Body | `string` | 是 | 手机号码，最多 20 个字符 |
| `verificationCode` | Body | `string` | 是 | 邮箱验证码，最多 10 个字符 |

请求体示例

```json
{
  "username": "reader01",
  "password": "Example2026!",
  "confirmPassword": "Example2026!",
  "email": "reader@example.com",
  "phone": "13800000000",
  "verificationCode": "032146"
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

## 用户端验证码登录

### 1. 基本信息

- **Path 请求地址** `/api/v1/auth/login`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 普通用户和商家均使用邮箱验证码登录。校验账号与角色状态后签发用户端令牌，可用于用户端和授权的商家工作台接口。
- **访问权限** 公开

### 2. 请求参数

请求模型 [`UserLoginDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/UserLoginDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `email` | Body | `string` | 是 | 邮箱地址，最多 128 个字符 |
| `code` | Body | `string` | 是 | 登录邮箱收到的 6 位数字验证码 |
| `rememberMe` | Body | `boolean` | 否 | 是否保持登录，默认 false |

请求体示例

```json
{
  "email": "reader@example.com",
  "code": "032146",
  "rememberMe": false
}
```

### 3. 返回参数

成功响应 `Result<LoginVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`LoginVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/LoginVO.java) | 是 | 否 | 登录凭证及账号资料 |
| `data.token` | `string` | 是 | 否 | 用户端令牌，用于 Bearer 认证 |
| `data.expiresIn` | `integer` | 是 | 否 | 令牌有效期，单位为秒，≥ 1 |
| `data.user` | [`UserVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/UserVO.java) | 是 | 否 | 当前账号资料 |
| `data.user.id` | `string` | 是 | 否 | 账号 ID |
| `data.user.username` | `string` | 是 | 否 | 登录用户名，最多 50 个字符 |
| `data.user.roleId` | `string` | 是 | 否 | 角色 ID，取自角色表主键 |
| `data.user.accountType` | `integer` | 是 | 否 | 账号类型，2 普通用户，3 商家 |
| `data.user.status` | `integer` | 是 | 否 | 账号状态，-1 封禁，0 未激活，1 正常 |
| `data.user.nickname` | `string` | 否 | 是 | 昵称，最多 50 个字符 |
| `data.user.realName` | `string` | 否 | 是 | 真实姓名，最多 50 个字符 |
| `data.user.avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.user.email` | `string` | 否 | 是 | 邮箱地址，最多 128 个字符 |
| `data.user.phone` | `string` | 否 | 是 | 手机号码，最多 20 个字符 |
| `data.user.gender` | `integer` | 是 | 否 | 性别，0 未知，1 男，2 女 |
| `data.user.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.user.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": {
    "token": "example-access-token",
    "expiresIn": 7200,
    "user": {
      "id": "9007199254740993",
      "username": "reader01",
      "accountType": 2,
      "roleId": "16",
      "gender": 0,
      "status": 1,
      "createdAt": "2026-11-18T09:00:00+08:00",
      "updatedAt": "2026-11-18T09:00:00+08:00"
    }
  }
}
```

## 管理员登录

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/auth/login`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 仅接受管理员角色账号。核验用户名、密码、图形验证码及账号和角色状态，签发管理端令牌。
- **访问权限** 公开

### 2. 请求参数

请求模型 [`AdminLoginDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AdminLoginDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `username` | Body | `string` | 是 | 登录用户名，最多 50 个字符 |
| `password` | Body | `string` | 是 | 登录密码，8 至 64 个字符 |
| `captchaId` | Body | `string` | 是 | 本次图形验证码标识 |
| `captchaCode` | Body | `string` | 是 | 图片中显示的验证码，最多 10 个字符 |
| `rememberMe` | Body | `boolean` | 否 | 是否保持登录，默认 false |

请求体示例

```json
{
  "username": "platform_admin",
  "password": "Example2026!",
  "captchaId": "cap-demo",
  "captchaCode": "X6T8",
  "rememberMe": false
}
```

### 3. 返回参数

成功响应 `Result<LoginVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`LoginVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/LoginVO.java) | 是 | 否 | 登录凭证及账号资料 |
| `data.token` | `string` | 是 | 否 | 管理端令牌，用于 Bearer 认证 |
| `data.expiresIn` | `integer` | 是 | 否 | 令牌有效期，单位为秒，≥ 1 |
| `data.user` | [`UserVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/UserVO.java) | 是 | 否 | 当前账号资料 |
| `data.user.id` | `string` | 是 | 否 | 账号 ID |
| `data.user.username` | `string` | 是 | 否 | 登录用户名，最多 50 个字符 |
| `data.user.roleId` | `string` | 是 | 否 | 角色 ID，取自角色表主键 |
| `data.user.accountType` | `integer` | 是 | 否 | 固定为 1，管理员 |
| `data.user.status` | `integer` | 是 | 否 | 账号状态，-1 封禁，0 未激活，1 正常 |
| `data.user.nickname` | `string` | 否 | 是 | 昵称，最多 50 个字符 |
| `data.user.realName` | `string` | 否 | 是 | 真实姓名，最多 50 个字符 |
| `data.user.avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.user.email` | `string` | 否 | 是 | 邮箱地址，最多 128 个字符 |
| `data.user.phone` | `string` | 否 | 是 | 手机号码，最多 20 个字符 |
| `data.user.gender` | `integer` | 是 | 否 | 性别，0 未知，1 男，2 女 |
| `data.user.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.user.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 退出登录

### 1. 基本信息

- **Path 请求地址** `/api/v1/auth/logout`
- **Method 请求类型** `POST`
- **接口描述** 注销当前令牌，退出后使用该令牌访问受保护资源返回 401。
- **访问权限** 三端登录账号

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |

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

## 本人资料

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/profile`
- **Method 请求类型** `GET`
- **接口描述** 按当前登录账号读取最新个人资料及角色。普通用户申请入驻通过后，accountType 为 3 时显示商家工作台入口。
- **访问权限** 普通用户、商家

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |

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

## 管理员本人资料

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/profile`
- **Method 请求类型** `GET`
- **接口描述** 返回当前管理员的个人资料和当前角色。
- **访问权限** 管理员

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |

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

## 修改资料

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/profile`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 只更新提交的资料，至少提交一项资料变更。仅提交验证码无效，更换联系方式时校验本人身份和新值唯一性。
- **访问权限** 普通用户、商家

### 2. 请求参数

请求模型 [`ProfileUpdateDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ProfileUpdateDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `nickname` | Body | `string` | 否 | 昵称，最多 50 个字符 |
| `realName` | Body | `string` | 否 | 真实姓名，最多 50 个字符 |
| `avatarUrl` | Body | `string` | 否 | 头像地址，最多 512 个字符 |
| `email` | Body | `string` | 否 | 邮箱地址，最多 128 个字符 |
| `phone` | Body | `string` | 否 | 手机号码，最多 20 个字符 |
| `gender` | Body | `integer` | 否 | 性别，0 未知，1 男，2 女 |
| `verificationCode` | Body | `string` | 条件必填 | 修改邮箱或手机号时必填，用于核验本人身份，最多 10 个字符 |

请求体示例

```json
{
  "nickname": "青花小筑",
  "gender": 0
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

## 管理员修改资料

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/profile`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 只更新提交的资料，至少提交一项资料变更。仅提交验证码无效，更换联系方式时校验本人身份和新值唯一性。
- **访问权限** 管理员

### 2. 请求参数

请求模型 [`ProfileUpdateDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ProfileUpdateDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `nickname` | Body | `string` | 否 | 昵称，最多 50 个字符 |
| `realName` | Body | `string` | 否 | 真实姓名，最多 50 个字符 |
| `avatarUrl` | Body | `string` | 否 | 头像地址，最多 512 个字符 |
| `email` | Body | `string` | 否 | 邮箱地址，最多 128 个字符 |
| `phone` | Body | `string` | 否 | 手机号码，最多 20 个字符 |
| `gender` | Body | `integer` | 否 | 性别，0 未知，1 男，2 女 |
| `verificationCode` | Body | `string` | 条件必填 | 修改邮箱或手机号时必填，用于核验本人身份，最多 10 个字符 |

请求体示例

```json
{
  "nickname": "青花小筑",
  "gender": 0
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

## 修改头像

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/profile/avatar`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 将本人头像替换为已上传且归属有效的头像地址。
- **访问权限** 普通用户、商家

### 2. 请求参数

请求模型 [`AvatarUpdateDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AvatarUpdateDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `avatarUrl` | Body | `string` | 是 | 头像地址，最多 512 个字符 |

请求体示例

```json
{
  "avatarUrl": "/media/avatar/42.png"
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

## 管理员修改头像

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/profile/avatar`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 将本人头像替换为已上传且归属有效的头像地址。
- **访问权限** 管理员

### 2. 请求参数

请求模型 [`AvatarUpdateDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AvatarUpdateDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `avatarUrl` | Body | `string` | 是 | 头像地址，最多 512 个字符 |

请求体示例

```json
{
  "avatarUrl": "/media/avatar/42.png"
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

## 修改密码

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/profile/password`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 核验原密码和两次新密码，更新成功后使旧令牌失效。
- **访问权限** 普通用户、商家

### 2. 请求参数

请求模型 [`PasswordChangeDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/PasswordChangeDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `oldPassword` | Body | `string` | 是 | 原密码，8 至 64 个字符 |
| `newPassword` | Body | `string` | 是 | 新密码，8 至 64 个字符 |
| `confirmPassword` | Body | `string` | 是 | 再次输入密码，须与本次设置的密码一致，8 至 64 个字符 |

请求体示例

```json
{
  "oldPassword": "Example2026!",
  "newPassword": "Example2027!",
  "confirmPassword": "Example2027!"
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

## 管理员修改密码

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/profile/password`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 核验原密码和两次新密码，更新成功后使旧令牌失效。
- **访问权限** 管理员

### 2. 请求参数

请求模型 [`PasswordChangeDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/PasswordChangeDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `oldPassword` | Body | `string` | 是 | 原密码，8 至 64 个字符 |
| `newPassword` | Body | `string` | 是 | 新密码，8 至 64 个字符 |
| `confirmPassword` | Body | `string` | 是 | 再次输入密码，须与本次设置的密码一致，8 至 64 个字符 |

请求体示例

```json
{
  "oldPassword": "Example2026!",
  "newPassword": "Example2027!",
  "confirmPassword": "Example2027!"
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
