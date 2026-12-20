# 传承人与作品关联

[接口目录与通用约定](README.md) · [OpenAPI](openapi.yaml)

传承人与作品是多对多关系。关联编辑使用完整作品 ID 集合，用户端仅能看到已发布的关联作品。

| 接口 | Method | Path | 访问范围 |
| --- | --- | --- | --- |
| [公开传承人分页](#公开传承人分页) | GET | `/api/v1/app/inheritors` | 公开 |
| [公开传承人详情](#公开传承人详情) | GET | `/api/v1/app/inheritors/{inheritorId}` | 公开 |
| [传承人分页](#传承人分页) | GET | `/api/v1/admin/inheritors` | 管理员 |
| [新增传承人](#新增传承人) | POST | `/api/v1/admin/inheritors` | 管理员 |
| [传承人详情](#传承人详情) | GET | `/api/v1/admin/inheritors/{inheritorId}` | 管理员 |
| [修改传承人](#修改传承人) | PUT | `/api/v1/admin/inheritors/{inheritorId}` | 管理员 |
| [删除传承人](#删除传承人) | DELETE | `/api/v1/admin/inheritors/{inheritorId}` | 管理员 |
| [设置关联作品](#设置关联作品) | PUT | `/api/v1/admin/inheritors/{inheritorId}/works` | 管理员 |

## 公开传承人分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/inheritors`
- **Method 请求类型** `GET`
- **接口描述** 按姓名、称号或地区查找可展示的传承人。
- **访问权限** 公开

### 2. 请求参数

请求模型 [`InheritorPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/InheritorPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `name` | Query | `string` | 否 | 传承人姓名，最多 50 个字符 |
| `title` | Query | `string` | 否 | 传承人称号，最多 100 个字符 |
| `region` | Query | `string` | 否 | 所属地区，最多 100 个字符 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`InheritorVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/InheritorVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`InheritorVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/InheritorVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 传承人 ID |
| `data.records[].name` | `string` | 是 | 否 | 传承人姓名，最多 50 个字符 |
| `data.records[].title` | `string` | 否 | 是 | 传承人称号，最多 100 个字符 |
| `data.records[].region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.records[].avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.records[].introduction` | `string` | 否 | 是 | 简介 |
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
        "id": "52",
        "name": "陈一",
        "title": "陶瓷技艺传承人",
        "region": "江西",
        "introduction": "擅长手绘青花。",
        "createdAt": "2026-11-19T09:00:00+08:00",
        "updatedAt": "2026-11-19T09:00:00+08:00"
      }
    ]
  }
}
```

## 公开传承人详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/inheritors/{inheritorId}`
- **Method 请求类型** `GET`
- **接口描述** 展示传承人经历和技艺，关联作品只返回已发布内容。
- **访问权限** 公开

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `inheritorId` | Path | `string` | 是 | 传承人 ID |

### 3. 返回参数

成功响应 `Result<InheritorDetailVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`InheritorDetailVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/InheritorDetailVO.java) | 是 | 否 | 传承人及关联作品 |
| `data.id` | `string` | 是 | 否 | 传承人 ID |
| `data.name` | `string` | 是 | 否 | 传承人姓名，最多 50 个字符 |
| `data.title` | `string` | 否 | 是 | 传承人称号，最多 100 个字符 |
| `data.region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.introduction` | `string` | 否 | 是 | 简介 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.works` | [`HeritageWorkVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageWorkVO.java) 数组 | 是 | 否 | 非遗作品列表 |
| `data.works[].id` | `string` | 是 | 否 | 作品 ID |
| `data.works[].title` | `string` | 是 | 否 | 作品标题，最多 200 个字符 |
| `data.works[].category` | `string` | 是 | 否 | 非遗类别，最多 50 个字符 |
| `data.works[].region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.works[].summary` | `string` | 否 | 是 | 作品摘要，最多 500 个字符 |
| `data.works[].content` | `string` | 否 | 是 | 作品详细介绍 |
| `data.works[].coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.works[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.works[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.works[].createdBy` | `string` | 是 | 否 | 创建人账号 ID |
| `data.works[].status` | `integer` | 是 | 否 | 作品状态，0 草稿，1 待审，2 已发布，3 下架 |
| `data.works[].publishedAt` | `string (date-time)` | 否 | 是 | 最近发布时间，ISO 8601，含时区偏移 |

## 传承人分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/inheritors`
- **Method 请求类型** `GET`
- **接口描述** 按姓名、称号和地区查询传承人资料。
- **访问权限** 管理员，需 `inheritor:manage`

### 2. 请求参数

请求模型 [`InheritorPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/InheritorPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `name` | Query | `string` | 否 | 传承人姓名，最多 50 个字符 |
| `title` | Query | `string` | 否 | 传承人称号，最多 100 个字符 |
| `region` | Query | `string` | 否 | 所属地区，最多 100 个字符 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`InheritorVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/InheritorVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`InheritorVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/InheritorVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 传承人 ID |
| `data.records[].name` | `string` | 是 | 否 | 传承人姓名，最多 50 个字符 |
| `data.records[].title` | `string` | 否 | 是 | 传承人称号，最多 100 个字符 |
| `data.records[].region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.records[].avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.records[].introduction` | `string` | 否 | 是 | 简介 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 新增传承人

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/inheritors`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 录入传承人的基本信息和传承经历。
- **访问权限** 管理员，需 `inheritor:manage`

### 2. 请求参数

请求模型 [`InheritorSaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/InheritorSaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `name` | Body | `string` | 是 | 传承人姓名，最多 50 个字符 |
| `title` | Body | `string` | 否 | 传承人称号，最多 100 个字符 |
| `region` | Body | `string` | 否 | 所属地区，最多 100 个字符 |
| `avatarUrl` | Body | `string` | 否 | 头像地址，最多 512 个字符 |
| `introduction` | Body | `string` | 否 | 传承经历和技艺介绍 |

请求体示例

```json
{
  "name": "陈一",
  "title": "陶瓷技艺传承人",
  "region": "江西",
  "introduction": "擅长手绘青花。"
}
```

### 3. 返回参数

成功响应 `Result<InheritorVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`InheritorVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/InheritorVO.java) | 是 | 否 | 传承人资料 |
| `data.id` | `string` | 是 | 否 | 传承人 ID |
| `data.name` | `string` | 是 | 否 | 传承人姓名，最多 50 个字符 |
| `data.title` | `string` | 否 | 是 | 传承人称号，最多 100 个字符 |
| `data.region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.introduction` | `string` | 否 | 是 | 简介 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 传承人详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/inheritors/{inheritorId}`
- **Method 请求类型** `GET`
- **接口描述** 查看传承人资料与已关联的作品。
- **访问权限** 管理员，需 `inheritor:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `inheritorId` | Path | `string` | 是 | 传承人 ID |

### 3. 返回参数

成功响应 `Result<InheritorDetailVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`InheritorDetailVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/InheritorDetailVO.java) | 是 | 否 | 传承人及关联作品 |
| `data.id` | `string` | 是 | 否 | 传承人 ID |
| `data.name` | `string` | 是 | 否 | 传承人姓名，最多 50 个字符 |
| `data.title` | `string` | 否 | 是 | 传承人称号，最多 100 个字符 |
| `data.region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.introduction` | `string` | 否 | 是 | 简介 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.works` | [`HeritageWorkVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageWorkVO.java) 数组 | 是 | 否 | 非遗作品列表 |
| `data.works[].id` | `string` | 是 | 否 | 作品 ID |
| `data.works[].title` | `string` | 是 | 否 | 作品标题，最多 200 个字符 |
| `data.works[].category` | `string` | 是 | 否 | 非遗类别，最多 50 个字符 |
| `data.works[].region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.works[].summary` | `string` | 否 | 是 | 作品摘要，最多 500 个字符 |
| `data.works[].content` | `string` | 否 | 是 | 作品详细介绍 |
| `data.works[].coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.works[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.works[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.works[].createdBy` | `string` | 是 | 否 | 创建人账号 ID |
| `data.works[].status` | `integer` | 是 | 否 | 作品状态，0 草稿，1 待审，2 已发布，3 下架 |
| `data.works[].publishedAt` | `string (date-time)` | 否 | 是 | 最近发布时间，ISO 8601，含时区偏移 |

## 修改传承人

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/inheritors/{inheritorId}`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 更新传承人资料，作品关联使用独立接口维护。
- **访问权限** 管理员，需 `inheritor:manage`

### 2. 请求参数

请求模型 [`InheritorSaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/InheritorSaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `inheritorId` | Path | `string` | 是 | 传承人 ID |
| `name` | Body | `string` | 是 | 传承人姓名，最多 50 个字符 |
| `title` | Body | `string` | 否 | 传承人称号，最多 100 个字符 |
| `region` | Body | `string` | 否 | 所属地区，最多 100 个字符 |
| `avatarUrl` | Body | `string` | 否 | 头像地址，最多 512 个字符 |
| `introduction` | Body | `string` | 否 | 传承经历和技艺介绍 |

请求体示例

```json
{
  "name": "陈一",
  "title": "陶瓷技艺传承人",
  "region": "江西",
  "introduction": "擅长手绘青花。"
}
```

### 3. 返回参数

成功响应 `Result<InheritorVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`InheritorVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/InheritorVO.java) | 是 | 否 | 传承人资料 |
| `data.id` | `string` | 是 | 否 | 传承人 ID |
| `data.name` | `string` | 是 | 否 | 传承人姓名，最多 50 个字符 |
| `data.title` | `string` | 否 | 是 | 传承人称号，最多 100 个字符 |
| `data.region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.introduction` | `string` | 否 | 是 | 简介 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 删除传承人

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/inheritors/{inheritorId}`
- **Method 请求类型** `DELETE`
- **接口描述** 软删除传承人，公开列表和作品详情不再展示该传承人。
- **访问权限** 管理员，需 `inheritor:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `inheritorId` | Path | `string` | 是 | 传承人 ID |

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

## 设置关联作品

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/inheritors/{inheritorId}/works`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 整体替换该传承人的作品关联，所有作品须有效。传空数组表示解除全部关联。
- **访问权限** 管理员，需 `inheritor:manage`

### 2. 请求参数

请求模型 [`InheritorWorksUpdateDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/InheritorWorksUpdateDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `inheritorId` | Path | `string` | 是 | 传承人 ID |
| `workIds` | Body | `string[]` | 是 | 完整关联作品 ID 集合，传空数组解除全部关联，最多 100 项 |

请求体示例

```json
{
  "workIds": [
    "21",
    "22"
  ]
}
```

### 3. 返回参数

成功响应 `Result<InheritorDetailVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`InheritorDetailVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/InheritorDetailVO.java) | 是 | 否 | 传承人及关联作品 |
| `data.id` | `string` | 是 | 否 | 传承人 ID |
| `data.name` | `string` | 是 | 否 | 传承人姓名，最多 50 个字符 |
| `data.title` | `string` | 否 | 是 | 传承人称号，最多 100 个字符 |
| `data.region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.introduction` | `string` | 否 | 是 | 简介 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.works` | [`HeritageWorkVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageWorkVO.java) 数组 | 是 | 否 | 非遗作品列表 |
| `data.works[].id` | `string` | 是 | 否 | 作品 ID |
| `data.works[].title` | `string` | 是 | 否 | 作品标题，最多 200 个字符 |
| `data.works[].category` | `string` | 是 | 否 | 非遗类别，最多 50 个字符 |
| `data.works[].region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.works[].summary` | `string` | 否 | 是 | 作品摘要，最多 500 个字符 |
| `data.works[].content` | `string` | 否 | 是 | 作品详细介绍 |
| `data.works[].coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.works[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.works[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.works[].createdBy` | `string` | 是 | 否 | 创建人账号 ID |
| `data.works[].status` | `integer` | 是 | 否 | 作品状态，0 草稿，1 待审，2 已发布，3 下架 |
| `data.works[].publishedAt` | `string (date-time)` | 否 | 是 | 最近发布时间，ISO 8601，含时区偏移 |
