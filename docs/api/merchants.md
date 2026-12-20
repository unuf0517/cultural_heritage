# 商家入驻与商家管理

[接口目录与通用约定](README.md) · [OpenAPI](openapi.yaml)

入驻申请绑定现有账号，审批记录与角色变更须同时成功。通过后本人刷新用户端资料即可看到商家工作台入口，沿用有效用户端会话。路径参数 `merchantId`、商家资料的 `id` 和入驻申请的 `userId` 均指向 `sys_user.id`。

| 接口 | Method | Path | 访问范围 |
| --- | --- | --- | --- |
| [提交入驻申请](#提交入驻申请) | POST | `/api/v1/app/merchant-applications` | 普通用户 |
| [本人入驻申请](#本人入驻申请) | GET | `/api/v1/app/merchant-applications` | 登录用户（本人） |
| [入驻申请分页](#入驻申请分页) | GET | `/api/v1/admin/merchant-applications` | 管理员 |
| [申请详情](#申请详情) | GET | `/api/v1/admin/merchant-applications/{applicationId}` | 管理员 |
| [审批商家入驻](#审批商家入驻) | PUT | `/api/v1/admin/merchant-applications/{applicationId}/review` | 管理员 |
| [商家分页](#商家分页) | GET | `/api/v1/admin/merchants` | 管理员 |
| [商家详情](#商家详情) | GET | `/api/v1/admin/merchants/{merchantId}` | 管理员 |
| [修改商家](#修改商家) | PUT | `/api/v1/admin/merchants/{merchantId}` | 管理员 |
| [切换商家状态](#切换商家状态) | PUT | `/api/v1/admin/merchants/{merchantId}/status` | 管理员 |

## 提交入驻申请

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/merchant-applications`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 普通用户使用当前账号申请入驻。已有待审或已通过申请时返回冲突，拒绝后允许重提。
- **访问权限** 普通用户

### 2. 请求参数

请求模型 [`MerchantApplicationDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/MerchantApplicationDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `certificationName` | Body | `string` | 是 | 商家认证名称，最多 100 个字符 |
| `contactName` | Body | `string` | 是 | 联系人姓名，最多 50 个字符 |
| `contactPhone` | Body | `string` | 是 | 联系电话，最多 20 个字符 |
| `description` | Body | `string` | 否 | 入驻申请说明，最多 1000 个字符 |
| `credentialUrls` | Body | `string[]` | 否 | 认证材料的私有访问地址列表，每项最多 512 个字符 |

请求体示例

```json
{
  "certificationName": "青花瓷工坊",
  "contactName": "陈一",
  "contactPhone": "13800000000",
  "description": "主营手绘青花瓷器",
  "credentialUrls": [
    "/api/v1/files/7201"
  ]
}
```

### 3. 返回参数

成功响应 `Result<MerchantApplicationVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`MerchantApplicationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MerchantApplicationVO.java) | 是 | 否 | 商家入驻申请及审批结果 |
| `data.id` | `string` | 是 | 否 | 入驻申请 ID |
| `data.userId` | `string` | 是 | 否 | 申请人账号 ID |
| `data.certificationName` | `string` | 是 | 否 | 商家认证名称，最多 100 个字符 |
| `data.contactName` | `string` | 是 | 否 | 联系人姓名，最多 50 个字符 |
| `data.contactPhone` | `string` | 是 | 否 | 联系电话，最多 20 个字符 |
| `data.description` | `string` | 否 | 是 | 入驻申请说明，最多 1000 个字符 |
| `data.credentialUrls` | `string[]` | 否 | 是 | 认证材料的私有访问地址列表，每项最多 512 个字符 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.status` | `integer` | 是 | 否 | 入驻状态，0 待审，1 通过，2 拒绝 |
| `data.reviewerId` | `string` | 否 | 是 | 审批管理员账号 ID |
| `data.reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.rejectReason` | `string` | 条件必填 | 是 | status 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": {
    "id": "501",
    "userId": "9007199254740993",
    "certificationName": "青花瓷工坊",
    "contactName": "陈一",
    "contactPhone": "13800000000",
    "description": "主营手绘青花瓷器",
    "credentialUrls": [
      "/api/v1/files/7201"
    ],
    "status": 0,
    "reviewerId": null,
    "reviewedAt": null,
    "rejectReason": null,
    "createdAt": "2026-11-19T09:00:00+08:00"
  }
}
```

## 本人入驻申请

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/merchant-applications`
- **Method 请求类型** `GET`
- **接口描述** 按提交时间倒序列出本人历次申请及审核结果。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`PageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/PageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`MerchantApplicationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MerchantApplicationVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`MerchantApplicationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MerchantApplicationVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 入驻申请 ID |
| `data.records[].userId` | `string` | 是 | 否 | 申请人账号 ID |
| `data.records[].certificationName` | `string` | 是 | 否 | 商家认证名称，最多 100 个字符 |
| `data.records[].contactName` | `string` | 是 | 否 | 联系人姓名，最多 50 个字符 |
| `data.records[].contactPhone` | `string` | 是 | 否 | 联系电话，最多 20 个字符 |
| `data.records[].description` | `string` | 否 | 是 | 入驻申请说明，最多 1000 个字符 |
| `data.records[].credentialUrls` | `string[]` | 否 | 是 | 认证材料的私有访问地址列表，每项最多 512 个字符 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].status` | `integer` | 是 | 否 | 入驻状态，0 待审，1 通过，2 拒绝 |
| `data.records[].reviewerId` | `string` | 否 | 是 | 审批管理员账号 ID |
| `data.records[].reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.records[].rejectReason` | `string` | 条件必填 | 是 | status 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

## 入驻申请分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/merchant-applications`
- **Method 请求类型** `GET`
- **接口描述** 按认证名称、联系电话和审批状态筛选入驻申请。
- **访问权限** 管理员，需 `application:manage`

### 2. 请求参数

请求模型 [`MerchantApplicationPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/MerchantApplicationPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `certificationName` | Query | `string` | 否 | 商家认证名称，最多 100 个字符 |
| `contactPhone` | Query | `string` | 否 | 联系电话，最多 20 个字符 |
| `status` | Query | `integer` | 否 | 入驻状态，0 待审，1 通过，2 拒绝 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`MerchantApplicationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MerchantApplicationVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`MerchantApplicationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MerchantApplicationVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 入驻申请 ID |
| `data.records[].userId` | `string` | 是 | 否 | 申请人账号 ID |
| `data.records[].certificationName` | `string` | 是 | 否 | 商家认证名称，最多 100 个字符 |
| `data.records[].contactName` | `string` | 是 | 否 | 联系人姓名，最多 50 个字符 |
| `data.records[].contactPhone` | `string` | 是 | 否 | 联系电话，最多 20 个字符 |
| `data.records[].description` | `string` | 否 | 是 | 入驻申请说明，最多 1000 个字符 |
| `data.records[].credentialUrls` | `string[]` | 否 | 是 | 认证材料的私有访问地址列表，每项最多 512 个字符 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].status` | `integer` | 是 | 否 | 入驻状态，0 待审，1 通过，2 拒绝 |
| `data.records[].reviewerId` | `string` | 否 | 是 | 审批管理员账号 ID |
| `data.records[].reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.records[].rejectReason` | `string` | 条件必填 | 是 | status 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

## 申请详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/merchant-applications/{applicationId}`
- **Method 请求类型** `GET`
- **接口描述** 查看指定入驻申请、联系资料、受保护的材料地址和审批结果。
- **访问权限** 管理员，需 `application:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `applicationId` | Path | `string` | 是 | 商家入驻申请 ID |

### 3. 返回参数

成功响应 `Result<MerchantApplicationVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`MerchantApplicationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MerchantApplicationVO.java) | 是 | 否 | 商家入驻申请及审批结果 |
| `data.id` | `string` | 是 | 否 | 入驻申请 ID |
| `data.userId` | `string` | 是 | 否 | 申请人账号 ID |
| `data.certificationName` | `string` | 是 | 否 | 商家认证名称，最多 100 个字符 |
| `data.contactName` | `string` | 是 | 否 | 联系人姓名，最多 50 个字符 |
| `data.contactPhone` | `string` | 是 | 否 | 联系电话，最多 20 个字符 |
| `data.description` | `string` | 否 | 是 | 入驻申请说明，最多 1000 个字符 |
| `data.credentialUrls` | `string[]` | 否 | 是 | 认证材料的私有访问地址列表，每项最多 512 个字符 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.status` | `integer` | 是 | 否 | 入驻状态，0 待审，1 通过，2 拒绝 |
| `data.reviewerId` | `string` | 否 | 是 | 审批管理员账号 ID |
| `data.reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.rejectReason` | `string` | 条件必填 | 是 | status 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

## 审批商家入驻

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/merchant-applications/{applicationId}/review`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 只审批待审申请，禁止自审。记录审核人及时间，通过时在同一事务切换原账号为商家角色，保留有效用户端会话。拒绝时保留原角色。
- **访问权限** 管理员，需 `application:manage`

### 2. 请求参数

请求模型 [`MerchantApplicationReviewDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/MerchantApplicationReviewDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `applicationId` | Path | `string` | 是 | 商家入驻申请 ID |
| `status` | Body | `integer` | 是 | 审批结果，1 通过，2 拒绝 |
| `rejectReason` | Body | `string` | 条件必填 | 拒绝时必填，须包含非空白字符，最多 500 个字符 |

请求体示例

```json
{
  "status": 2,
  "rejectReason": "请补充清晰的认证材料"
}
```

### 3. 返回参数

成功响应 `Result<MerchantApplicationVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`MerchantApplicationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MerchantApplicationVO.java) | 是 | 否 | 商家入驻申请及审批结果 |
| `data.id` | `string` | 是 | 否 | 入驻申请 ID |
| `data.userId` | `string` | 是 | 否 | 申请人账号 ID |
| `data.certificationName` | `string` | 是 | 否 | 商家认证名称，最多 100 个字符 |
| `data.contactName` | `string` | 是 | 否 | 联系人姓名，最多 50 个字符 |
| `data.contactPhone` | `string` | 是 | 否 | 联系电话，最多 20 个字符 |
| `data.description` | `string` | 否 | 是 | 入驻申请说明，最多 1000 个字符 |
| `data.credentialUrls` | `string[]` | 否 | 是 | 认证材料的私有访问地址列表，每项最多 512 个字符 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.status` | `integer` | 是 | 否 | 入驻状态，0 待审，1 通过，2 拒绝 |
| `data.reviewerId` | `string` | 否 | 是 | 审批管理员账号 ID |
| `data.reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.rejectReason` | `string` | 条件必填 | 是 | status 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

## 商家分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/merchants`
- **Method 请求类型** `GET`
- **接口描述** 仅查询商家类型的账号，按用户名、邮箱、真实姓名和状态筛选。
- **访问权限** 管理员，需 `merchant:manage`

### 2. 请求参数

请求模型 [`MerchantPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/MerchantPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `username` | Query | `string` | 否 | 登录用户名，最多 50 个字符 |
| `email` | Query | `string` | 否 | 邮箱地址，最多 128 个字符 |
| `realName` | Query | `string` | 否 | 真实姓名，最多 50 个字符 |
| `status` | Query | `integer` | 否 | 账号状态，-1 封禁，0 未激活，1 正常 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`MerchantVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MerchantVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`MerchantVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MerchantVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 商家账号 ID |
| `data.records[].username` | `string` | 是 | 否 | 登录用户名，最多 50 个字符 |
| `data.records[].roleId` | `string` | 是 | 否 | 角色 ID，取自角色表主键 |
| `data.records[].accountType` | `integer` | 是 | 否 | 账号类型，固定为 3（商家） |
| `data.records[].status` | `integer` | 是 | 否 | 账号状态，-1 封禁，0 未激活，1 正常 |
| `data.records[].nickname` | `string` | 否 | 是 | 昵称，最多 50 个字符 |
| `data.records[].realName` | `string` | 否 | 是 | 真实姓名，最多 50 个字符 |
| `data.records[].avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.records[].email` | `string` | 否 | 是 | 邮箱地址，最多 128 个字符 |
| `data.records[].phone` | `string` | 否 | 是 | 手机号码，最多 20 个字符 |
| `data.records[].gender` | `integer` | 是 | 否 | 性别，0 未知，1 男，2 女 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.records[].certificationName` | `string` | 否 | 是 | 最近一次审核通过的入驻申请名称，最多 100 个字符 |

## 商家详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/merchants/{merchantId}`
- **Method 请求类型** `GET`
- **接口描述** 按商家账号 ID 查看资料，认证名称取最近一次通过的入驻申请。
- **访问权限** 管理员，需 `merchant:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `merchantId` | Path | `string` | 是 | 商家账号 ID |

### 3. 返回参数

成功响应 `Result<MerchantVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`MerchantVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MerchantVO.java) | 是 | 否 | 商家账号资料 |
| `data.id` | `string` | 是 | 否 | 商家账号 ID |
| `data.username` | `string` | 是 | 否 | 登录用户名，最多 50 个字符 |
| `data.roleId` | `string` | 是 | 否 | 角色 ID，取自角色表主键 |
| `data.accountType` | `integer` | 是 | 否 | 账号类型，固定为 3（商家） |
| `data.status` | `integer` | 是 | 否 | 账号状态，-1 封禁，0 未激活，1 正常 |
| `data.nickname` | `string` | 否 | 是 | 昵称，最多 50 个字符 |
| `data.realName` | `string` | 否 | 是 | 真实姓名，最多 50 个字符 |
| `data.avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.email` | `string` | 否 | 是 | 邮箱地址，最多 128 个字符 |
| `data.phone` | `string` | 否 | 是 | 手机号码，最多 20 个字符 |
| `data.gender` | `integer` | 是 | 否 | 性别，0 未知，1 男，2 女 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.certificationName` | `string` | 否 | 是 | 最近一次审核通过的入驻申请名称，最多 100 个字符 |

## 修改商家

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/merchants/{merchantId}`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 修改指定商家的资料，至少提交一个字段。调整角色另需 role:manage，目标必须为可授予的启用商家角色，新的权限以服务端当前角色为准。
- **访问权限** 管理员，需 `merchant:manage`

### 2. 请求参数

请求模型 [`MerchantUpdateDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/MerchantUpdateDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `merchantId` | Path | `string` | 是 | 商家账号 ID |
| `nickname` | Body | `string` | 否 | 昵称，最多 50 个字符 |
| `realName` | Body | `string` | 否 | 真实姓名，最多 50 个字符 |
| `email` | Body | `string` | 否 | 邮箱地址，最多 128 个字符 |
| `phone` | Body | `string` | 否 | 手机号码，最多 20 个字符 |
| `avatarUrl` | Body | `string` | 否 | 头像地址，最多 512 个字符 |
| `roleId` | Body | `string` | 否 | 要授予的商家角色 ID，需额外的 role:manage 权限 |

请求体示例

```json
{
  "nickname": "青花瓷工坊",
  "roleId": "17"
}
```

### 3. 返回参数

成功响应 `Result<MerchantVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`MerchantVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MerchantVO.java) | 是 | 否 | 商家账号资料 |
| `data.id` | `string` | 是 | 否 | 商家账号 ID |
| `data.username` | `string` | 是 | 否 | 登录用户名，最多 50 个字符 |
| `data.roleId` | `string` | 是 | 否 | 角色 ID，取自角色表主键 |
| `data.accountType` | `integer` | 是 | 否 | 账号类型，固定为 3（商家） |
| `data.status` | `integer` | 是 | 否 | 账号状态，-1 封禁，0 未激活，1 正常 |
| `data.nickname` | `string` | 否 | 是 | 昵称，最多 50 个字符 |
| `data.realName` | `string` | 否 | 是 | 真实姓名，最多 50 个字符 |
| `data.avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.email` | `string` | 否 | 是 | 邮箱地址，最多 128 个字符 |
| `data.phone` | `string` | 否 | 是 | 手机号码，最多 20 个字符 |
| `data.gender` | `integer` | 是 | 否 | 性别，0 未知，1 男，2 女 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.certificationName` | `string` | 否 | 是 | 最近一次审核通过的入驻申请名称，最多 100 个字符 |

## 切换商家状态

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/merchants/{merchantId}/status`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 变更商家账号状态。封禁后使现有令牌失效，保留历史订单。
- **访问权限** 管理员，需 `merchant:manage`

### 2. 请求参数

请求模型 [`AccountStatusDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AccountStatusDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `merchantId` | Path | `string` | 是 | 商家账号 ID |
| `status` | Body | `integer` | 是 | 账号状态，-1 封禁，0 未激活，1 正常 |

请求体示例

```json
{
  "status": 1
}
```

### 3. 返回参数

成功响应 `Result<MerchantVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`MerchantVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/MerchantVO.java) | 是 | 否 | 商家账号资料 |
| `data.id` | `string` | 是 | 否 | 商家账号 ID |
| `data.username` | `string` | 是 | 否 | 登录用户名，最多 50 个字符 |
| `data.roleId` | `string` | 是 | 否 | 角色 ID，取自角色表主键 |
| `data.accountType` | `integer` | 是 | 否 | 账号类型，固定为 3（商家） |
| `data.status` | `integer` | 是 | 否 | 账号状态，-1 封禁，0 未激活，1 正常 |
| `data.nickname` | `string` | 否 | 是 | 昵称，最多 50 个字符 |
| `data.realName` | `string` | 否 | 是 | 真实姓名，最多 50 个字符 |
| `data.avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.email` | `string` | 否 | 是 | 邮箱地址，最多 128 个字符 |
| `data.phone` | `string` | 否 | 是 | 手机号码，最多 20 个字符 |
| `data.gender` | `integer` | 是 | 否 | 性别，0 未知，1 男，2 女 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.certificationName` | `string` | 否 | 是 | 最近一次审核通过的入驻申请名称，最多 100 个字符 |
