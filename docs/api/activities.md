# 活动、报名与签到

[接口目录与通用约定](README.md) · [OpenAPI](openapi.yaml)

状态 0 为草稿，1 为报名中，2 为进行中，3 为已结束。报名审核状态单独记录。只有审核通过且活动进行中的报名可以签到。

| 接口 | Method | Path | 访问范围 |
| --- | --- | --- | --- |
| [公开活动分页](#公开活动分页) | GET | `/api/v1/app/activities` | 公开 |
| [公开活动详情](#公开活动详情) | GET | `/api/v1/app/activities/{activityId}` | 公开 |
| [提交活动报名](#提交活动报名) | POST | `/api/v1/app/activities/{activityId}/registrations` | 登录用户（本人） |
| [本人报名记录](#本人报名记录) | GET | `/api/v1/app/registrations` | 登录用户（本人） |
| [活动分页](#活动分页) | GET | `/api/v1/admin/activities` | 管理员 |
| [新增活动](#新增活动) | POST | `/api/v1/admin/activities` | 管理员 |
| [活动详情](#活动详情) | GET | `/api/v1/admin/activities/{activityId}` | 管理员 |
| [修改活动](#修改活动) | PUT | `/api/v1/admin/activities/{activityId}` | 管理员 |
| [删除活动](#删除活动) | DELETE | `/api/v1/admin/activities/{activityId}` | 管理员 |
| [更新活动状态](#更新活动状态) | PUT | `/api/v1/admin/activities/{activityId}/status` | 管理员 |
| [报名分页](#报名分页) | GET | `/api/v1/admin/activities/{activityId}/registrations` | 管理员 |
| [报名审核](#报名审核) | PUT | `/api/v1/admin/registrations/{registrationId}/review` | 管理员 |
| [活动签到](#活动签到) | POST | `/api/v1/admin/registrations/{registrationId}/check-in` | 管理员 |

## 公开活动分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/activities`
- **Method 请求类型** `GET`
- **接口描述** 按活动标题、类型和状态浏览活动，公开列表隐藏草稿。
- **访问权限** 公开

### 2. 请求参数

请求模型 [`ActivityPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ActivityPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `keyword` | Query | `string` | 否 | 活动标题关键词，最多 200 个字符 |
| `activityType` | Query | `integer` | 否 | 活动类型，1 展演，2 展览，3 培训，4 比赛 |
| `status` | Query | `integer` | 否 | 活动状态，1 报名中，2 进行中，3 已结束 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`ActivityVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`ActivityVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 活动 ID |
| `data.records[].title` | `string` | 是 | 否 | 活动标题，最多 200 个字符 |
| `data.records[].activityType` | `integer` | 是 | 否 | 活动类型，1 展演，2 展览，3 培训，4 比赛 |
| `data.records[].startAt` | `string (date-time)` | 是 | 否 | 活动开始时间，ISO 8601，含时区偏移 |
| `data.records[].endAt` | `string (date-time)` | 是 | 否 | 结束时间，须晚于开始时间，ISO 8601，含时区偏移 |
| `data.records[].coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.records[].location` | `string` | 否 | 是 | 活动地点，最多 255 个字符 |
| `data.records[].description` | `string` | 否 | 是 | 活动介绍 |
| `data.records[].status` | `integer` | 是 | 否 | 活动状态，0 草稿，1 报名中，2 进行中，3 已结束 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 公开活动详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/activities/{activityId}`
- **Method 请求类型** `GET`
- **接口描述** 查看公开活动的时间、地点与详情。
- **访问权限** 公开

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `activityId` | Path | `string` | 是 | 活动 ID |

### 3. 返回参数

成功响应 `Result<ActivityVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ActivityVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityVO.java) | 是 | 否 | 非遗活动 |
| `data.id` | `string` | 是 | 否 | 活动 ID |
| `data.title` | `string` | 是 | 否 | 活动标题，最多 200 个字符 |
| `data.activityType` | `integer` | 是 | 否 | 活动类型，1 展演，2 展览，3 培训，4 比赛 |
| `data.startAt` | `string (date-time)` | 是 | 否 | 活动开始时间，ISO 8601，含时区偏移 |
| `data.endAt` | `string (date-time)` | 是 | 否 | 结束时间，须晚于开始时间，ISO 8601，含时区偏移 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.location` | `string` | 否 | 是 | 活动地点，最多 255 个字符 |
| `data.description` | `string` | 否 | 是 | 活动介绍 |
| `data.status` | `integer` | 是 | 否 | 活动状态，0 草稿，1 报名中，2 进行中，3 已结束 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 提交活动报名

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/activities/{activityId}/registrations`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 在活动开始前且报名开放时提交本人信息。同一账号每场限报一次，初始待审。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`ActivityRegistrationDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ActivityRegistrationDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `activityId` | Path | `string` | 是 | 活动 ID |
| `contactName` | Body | `string` | 是 | 联系人姓名，最多 50 个字符 |
| `contactPhone` | Body | `string` | 是 | 联系电话，最多 20 个字符 |

请求体示例

```json
{
  "contactName": "李文",
  "contactPhone": "13800000000"
}
```

### 3. 返回参数

成功响应 `Result<ActivityRegistrationVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ActivityRegistrationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityRegistrationVO.java) | 是 | 否 | 活动报名记录 |
| `data.id` | `string` | 是 | 否 | 报名记录 ID |
| `data.userId` | `string` | 是 | 否 | 报名人账号 ID |
| `data.activityId` | `string` | 是 | 否 | 活动 ID |
| `data.contactName` | `string` | 是 | 否 | 联系人姓名，最多 50 个字符 |
| `data.contactPhone` | `string` | 是 | 否 | 联系电话，最多 20 个字符 |
| `data.reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.checkedInAt` | `string (date-time)` | 否 | 是 | 签到时间，未签到时为空，ISO 8601，含时区偏移 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": {
    "id": "401",
    "userId": "9007199254740993",
    "activityId": "12",
    "contactName": "李文",
    "contactPhone": "13800000000",
    "reviewStatus": 0,
    "createdAt": "2027-04-25T10:00:00+08:00",
    "checkedInAt": null
  }
}
```

## 本人报名记录

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/registrations`
- **Method 请求类型** `GET`
- **接口描述** 查询本人报名记录、审核结果和签到时间。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`PageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/PageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`ActivityRegistrationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityRegistrationVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`ActivityRegistrationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityRegistrationVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 报名记录 ID |
| `data.records[].userId` | `string` | 是 | 否 | 报名人账号 ID |
| `data.records[].activityId` | `string` | 是 | 否 | 活动 ID |
| `data.records[].contactName` | `string` | 是 | 否 | 联系人姓名，最多 50 个字符 |
| `data.records[].contactPhone` | `string` | 是 | 否 | 联系电话，最多 20 个字符 |
| `data.records[].reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.records[].checkedInAt` | `string (date-time)` | 否 | 是 | 签到时间，未签到时为空，ISO 8601，含时区偏移 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 活动分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/activities`
- **Method 请求类型** `GET`
- **接口描述** 查询包含草稿在内的活动列表，支持标题、类型和状态组合筛选。
- **访问权限** 管理员，需 `activity:manage`

### 2. 请求参数

请求模型 [`AdminActivityPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AdminActivityPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `keyword` | Query | `string` | 否 | 活动标题关键词，最多 200 个字符 |
| `activityType` | Query | `integer` | 否 | 活动类型，1 展演，2 展览，3 培训，4 比赛 |
| `status` | Query | `integer` | 否 | 活动状态，0 草稿，1 报名中，2 进行中，3 已结束 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`ActivityVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`ActivityVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 活动 ID |
| `data.records[].title` | `string` | 是 | 否 | 活动标题，最多 200 个字符 |
| `data.records[].activityType` | `integer` | 是 | 否 | 活动类型，1 展演，2 展览，3 培训，4 比赛 |
| `data.records[].startAt` | `string (date-time)` | 是 | 否 | 活动开始时间，ISO 8601，含时区偏移 |
| `data.records[].endAt` | `string (date-time)` | 是 | 否 | 结束时间，须晚于开始时间，ISO 8601，含时区偏移 |
| `data.records[].coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.records[].location` | `string` | 否 | 是 | 活动地点，最多 255 个字符 |
| `data.records[].description` | `string` | 否 | 是 | 活动介绍 |
| `data.records[].status` | `integer` | 是 | 否 | 活动状态，0 草稿，1 报名中，2 进行中，3 已结束 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 新增活动

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/activities`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 创建活动草稿，结束时间必须晚于开始时间。
- **访问权限** 管理员，需 `activity:manage`

### 2. 请求参数

请求模型 [`ActivitySaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ActivitySaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `title` | Body | `string` | 是 | 活动标题，最多 200 个字符 |
| `activityType` | Body | `integer` | 是 | 活动类型，1 展演，2 展览，3 培训，4 比赛 |
| `startAt` | Body | `string (date-time)` | 是 | 活动开始时间，ISO 8601，含时区偏移 |
| `endAt` | Body | `string (date-time)` | 是 | 结束时间，须晚于开始时间，ISO 8601，含时区偏移 |
| `coverUrl` | Body | `string` | 否 | 封面地址，最多 512 个字符 |
| `location` | Body | `string` | 否 | 活动地点，最多 255 个字符 |
| `description` | Body | `string` | 否 | 活动介绍 |

请求体示例

```json
{
  "title": "青花瓷绘制体验",
  "activityType": 3,
  "startAt": "2027-05-02T09:00:00+08:00",
  "endAt": "2027-05-02T11:00:00+08:00",
  "location": "陶瓷工坊"
}
```

### 3. 返回参数

成功响应 `Result<ActivityVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ActivityVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityVO.java) | 是 | 否 | 非遗活动 |
| `data.id` | `string` | 是 | 否 | 活动 ID |
| `data.title` | `string` | 是 | 否 | 活动标题，最多 200 个字符 |
| `data.activityType` | `integer` | 是 | 否 | 活动类型，1 展演，2 展览，3 培训，4 比赛 |
| `data.startAt` | `string (date-time)` | 是 | 否 | 活动开始时间，ISO 8601，含时区偏移 |
| `data.endAt` | `string (date-time)` | 是 | 否 | 结束时间，须晚于开始时间，ISO 8601，含时区偏移 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.location` | `string` | 否 | 是 | 活动地点，最多 255 个字符 |
| `data.description` | `string` | 否 | 是 | 活动介绍 |
| `data.status` | `integer` | 是 | 否 | 活动状态，0 草稿，1 报名中，2 进行中，3 已结束 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 活动详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/activities/{activityId}`
- **Method 请求类型** `GET`
- **接口描述** 查看活动详情和当前状态。
- **访问权限** 管理员，需 `activity:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `activityId` | Path | `string` | 是 | 活动 ID |

### 3. 返回参数

成功响应 `Result<ActivityVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ActivityVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityVO.java) | 是 | 否 | 非遗活动 |
| `data.id` | `string` | 是 | 否 | 活动 ID |
| `data.title` | `string` | 是 | 否 | 活动标题，最多 200 个字符 |
| `data.activityType` | `integer` | 是 | 否 | 活动类型，1 展演，2 展览，3 培训，4 比赛 |
| `data.startAt` | `string (date-time)` | 是 | 否 | 活动开始时间，ISO 8601，含时区偏移 |
| `data.endAt` | `string (date-time)` | 是 | 否 | 结束时间，须晚于开始时间，ISO 8601，含时区偏移 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.location` | `string` | 否 | 是 | 活动地点，最多 255 个字符 |
| `data.description` | `string` | 否 | 是 | 活动介绍 |
| `data.status` | `integer` | 是 | 否 | 活动状态，0 草稿，1 报名中，2 进行中，3 已结束 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 修改活动

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/activities/{activityId}`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 更新活动内容及时间，结束时间必须晚于开始时间。
- **访问权限** 管理员，需 `activity:manage`

### 2. 请求参数

请求模型 [`ActivitySaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ActivitySaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `activityId` | Path | `string` | 是 | 活动 ID |
| `title` | Body | `string` | 是 | 活动标题，最多 200 个字符 |
| `activityType` | Body | `integer` | 是 | 活动类型，1 展演，2 展览，3 培训，4 比赛 |
| `startAt` | Body | `string (date-time)` | 是 | 活动开始时间，ISO 8601，含时区偏移 |
| `endAt` | Body | `string (date-time)` | 是 | 结束时间，须晚于开始时间，ISO 8601，含时区偏移 |
| `coverUrl` | Body | `string` | 否 | 封面地址，最多 512 个字符 |
| `location` | Body | `string` | 否 | 活动地点，最多 255 个字符 |
| `description` | Body | `string` | 否 | 活动介绍 |

请求体示例

```json
{
  "title": "青花瓷绘制体验",
  "activityType": 3,
  "startAt": "2027-05-02T09:00:00+08:00",
  "endAt": "2027-05-02T11:00:00+08:00",
  "location": "陶瓷工坊"
}
```

### 3. 返回参数

成功响应 `Result<ActivityVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ActivityVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityVO.java) | 是 | 否 | 非遗活动 |
| `data.id` | `string` | 是 | 否 | 活动 ID |
| `data.title` | `string` | 是 | 否 | 活动标题，最多 200 个字符 |
| `data.activityType` | `integer` | 是 | 否 | 活动类型，1 展演，2 展览，3 培训，4 比赛 |
| `data.startAt` | `string (date-time)` | 是 | 否 | 活动开始时间，ISO 8601，含时区偏移 |
| `data.endAt` | `string (date-time)` | 是 | 否 | 结束时间，须晚于开始时间，ISO 8601，含时区偏移 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.location` | `string` | 否 | 是 | 活动地点，最多 255 个字符 |
| `data.description` | `string` | 否 | 是 | 活动介绍 |
| `data.status` | `integer` | 是 | 否 | 活动状态，0 草稿，1 报名中，2 进行中，3 已结束 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 删除活动

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/activities/{activityId}`
- **Method 请求类型** `DELETE`
- **接口描述** 软删除活动，保留报名与签到记录。
- **访问权限** 管理员，需 `activity:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `activityId` | Path | `string` | 是 | 活动 ID |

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

## 更新活动状态

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/activities/{activityId}/status`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 按活动进程切换草稿、报名中、进行中和已结束状态，禁止倒退或跳过必要阶段。
- **访问权限** 管理员，需 `activity:manage`

### 2. 请求参数

请求模型 [`ActivityStatusDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ActivityStatusDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `activityId` | Path | `string` | 是 | 活动 ID |
| `status` | Body | `integer` | 是 | 活动状态，0 草稿，1 报名中，2 进行中，3 已结束 |

请求体示例

```json
{
  "status": 1
}
```

### 3. 返回参数

成功响应 `Result<ActivityVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ActivityVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityVO.java) | 是 | 否 | 非遗活动 |
| `data.id` | `string` | 是 | 否 | 活动 ID |
| `data.title` | `string` | 是 | 否 | 活动标题，最多 200 个字符 |
| `data.activityType` | `integer` | 是 | 否 | 活动类型，1 展演，2 展览，3 培训，4 比赛 |
| `data.startAt` | `string (date-time)` | 是 | 否 | 活动开始时间，ISO 8601，含时区偏移 |
| `data.endAt` | `string (date-time)` | 是 | 否 | 结束时间，须晚于开始时间，ISO 8601，含时区偏移 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.location` | `string` | 否 | 是 | 活动地点，最多 255 个字符 |
| `data.description` | `string` | 否 | 是 | 活动介绍 |
| `data.status` | `integer` | 是 | 否 | 活动状态，0 草稿，1 报名中，2 进行中，3 已结束 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 报名分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/activities/{activityId}/registrations`
- **Method 请求类型** `GET`
- **接口描述** 按报名审核状态列出本场活动报名者。
- **访问权限** 管理员，需 `registration:manage`

### 2. 请求参数

请求模型 [`RegistrationPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/RegistrationPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `activityId` | Path | `string` | 是 | 活动 ID |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `reviewStatus` | Query | `integer` | 否 | 审核状态，0 待审，1 通过，2 拒绝 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`ActivityRegistrationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityRegistrationVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`ActivityRegistrationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityRegistrationVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 报名记录 ID |
| `data.records[].userId` | `string` | 是 | 否 | 报名人账号 ID |
| `data.records[].activityId` | `string` | 是 | 否 | 活动 ID |
| `data.records[].contactName` | `string` | 是 | 否 | 联系人姓名，最多 50 个字符 |
| `data.records[].contactPhone` | `string` | 是 | 否 | 联系电话，最多 20 个字符 |
| `data.records[].reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.records[].checkedInAt` | `string (date-time)` | 否 | 是 | 签到时间，未签到时为空，ISO 8601，含时区偏移 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 报名审核

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/registrations/{registrationId}/review`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 将待审报名标为通过或拒绝，已处理的报名不能重复审核。
- **访问权限** 管理员，需 `registration:manage`

### 2. 请求参数

请求模型 [`RegistrationReviewDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/RegistrationReviewDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `registrationId` | Path | `string` | 是 | 活动报名 ID |
| `reviewStatus` | Body | `integer` | 是 | 审核结果，1 通过，2 拒绝 |

请求体示例

```json
{
  "reviewStatus": 1
}
```

### 3. 返回参数

成功响应 `Result<ActivityRegistrationVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ActivityRegistrationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityRegistrationVO.java) | 是 | 否 | 活动报名记录 |
| `data.id` | `string` | 是 | 否 | 报名记录 ID |
| `data.userId` | `string` | 是 | 否 | 报名人账号 ID |
| `data.activityId` | `string` | 是 | 否 | 活动 ID |
| `data.contactName` | `string` | 是 | 否 | 联系人姓名，最多 50 个字符 |
| `data.contactPhone` | `string` | 是 | 否 | 联系电话，最多 20 个字符 |
| `data.reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.checkedInAt` | `string (date-time)` | 否 | 是 | 签到时间，未签到时为空，ISO 8601，含时区偏移 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 活动签到

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/registrations/{registrationId}/check-in`
- **Method 请求类型** `POST`
- **接口描述** 为进行中活动中已通过的报名签到。重复操作返回首次签到记录。
- **访问权限** 管理员，需 `registration:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `registrationId` | Path | `string` | 是 | 活动报名 ID |

### 3. 返回参数

成功响应 `Result<ActivityRegistrationVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ActivityRegistrationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityRegistrationVO.java) | 是 | 否 | 活动报名记录 |
| `data.id` | `string` | 是 | 否 | 报名记录 ID |
| `data.userId` | `string` | 是 | 否 | 报名人账号 ID |
| `data.activityId` | `string` | 是 | 否 | 活动 ID |
| `data.contactName` | `string` | 是 | 否 | 联系人姓名，最多 50 个字符 |
| `data.contactPhone` | `string` | 是 | 否 | 联系电话，最多 20 个字符 |
| `data.reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.checkedInAt` | `string (date-time)` | 否 | 是 | 签到时间，未签到时为空，ISO 8601，含时区偏移 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
