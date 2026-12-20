# 首页、非遗作品与媒体

[接口目录与通用约定](README.md) · [OpenAPI](openapi.yaml)

用户端仅显示已发布、未删除的资源。作品媒体按 sortOrder 和 ID 排序。公开创作者资料仅包含账号 ID 与昵称。

| 接口 | Method | Path | 访问范围 |
| --- | --- | --- | --- |
| [首页精选](#首页精选) | GET | `/api/v1/app/home` | 公开 |
| [公开作品分页](#公开作品分页) | GET | `/api/v1/app/works` | 公开 |
| [公开作品详情](#公开作品详情) | GET | `/api/v1/app/works/{workId}` | 公开 |
| [作品分页](#作品分页) | GET | `/api/v1/admin/works` | 管理员 |
| [新增作品](#新增作品) | POST | `/api/v1/admin/works` | 管理员 |
| [作品详情](#作品详情) | GET | `/api/v1/admin/works/{workId}` | 管理员 |
| [修改作品](#修改作品) | PUT | `/api/v1/admin/works/{workId}` | 管理员 |
| [删除作品](#删除作品) | DELETE | `/api/v1/admin/works/{workId}` | 管理员 |
| [作品状态流转](#作品状态流转) | PUT | `/api/v1/admin/works/{workId}/status` | 管理员 |
| [添加作品媒体](#添加作品媒体) | POST | `/api/v1/admin/works/{workId}/media` | 管理员 |
| [修改媒体](#修改媒体) | PUT | `/api/v1/admin/works/{workId}/media/{mediaId}` | 管理员 |
| [移除媒体](#移除媒体) | DELETE | `/api/v1/admin/works/{workId}/media/{mediaId}` | 管理员 |

## 首页精选

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/home`
- **Method 请求类型** `GET`
- **接口描述** 返回近期发布的作品、活动、传承人和课程，首页各区块暂取最多 4 条。
- **访问权限** 公开

### 2. 请求参数

无请求参数。

### 3. 返回参数

成功响应 `Result<HomeVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`HomeVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HomeVO.java) | 是 | 否 | 用户端首页 |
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
| `data.activities` | [`ActivityVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ActivityVO.java) 数组 | 是 | 否 | 近期活动 |
| `data.activities[].id` | `string` | 是 | 否 | 活动 ID |
| `data.activities[].title` | `string` | 是 | 否 | 活动标题，最多 200 个字符 |
| `data.activities[].activityType` | `integer` | 是 | 否 | 活动类型，1 展演，2 展览，3 培训，4 比赛 |
| `data.activities[].startAt` | `string (date-time)` | 是 | 否 | 活动开始时间，ISO 8601，含时区偏移 |
| `data.activities[].endAt` | `string (date-time)` | 是 | 否 | 结束时间，须晚于开始时间，ISO 8601，含时区偏移 |
| `data.activities[].coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.activities[].location` | `string` | 否 | 是 | 活动地点，最多 255 个字符 |
| `data.activities[].description` | `string` | 否 | 是 | 活动介绍 |
| `data.activities[].status` | `integer` | 是 | 否 | 活动状态，0 草稿，1 报名中，2 进行中，3 已结束 |
| `data.activities[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.activities[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.inheritors` | [`InheritorVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/InheritorVO.java) 数组 | 是 | 否 | 传承人列表 |
| `data.inheritors[].id` | `string` | 是 | 否 | 传承人 ID |
| `data.inheritors[].name` | `string` | 是 | 否 | 传承人姓名，最多 50 个字符 |
| `data.inheritors[].title` | `string` | 否 | 是 | 传承人称号，最多 100 个字符 |
| `data.inheritors[].region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.inheritors[].avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.inheritors[].introduction` | `string` | 否 | 是 | 简介 |
| `data.inheritors[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.inheritors[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.courses` | [`CourseVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseVO.java) 数组 | 是 | 否 | 在线课程 |
| `data.courses[].id` | `string` | 是 | 否 | 课程 ID |
| `data.courses[].title` | `string` | 是 | 否 | 课程标题，最多 200 个字符 |
| `data.courses[].difficulty` | `integer` | 是 | 否 | 难度，1 入门，2 中级，3 高级 |
| `data.courses[].coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.courses[].introduction` | `string` | 否 | 是 | 简介 |
| `data.courses[].status` | `integer` | 是 | 否 | 发布状态，0 未发布，1 已发布 |
| `data.courses[].chapterCount` | `integer` | 是 | 否 | 有效章节数，≥ 0 |
| `data.courses[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.courses[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.courses[].createdBy` | `string` | 是 | 否 | 创建人账号 ID |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": {
    "works": [],
    "inheritors": [],
    "activities": [],
    "courses": []
  }
}
```

## 公开作品分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/works`
- **Method 请求类型** `GET`
- **接口描述** 检索已发布的非遗作品。关键词匹配标题、类别或地区，可再按类别和地区筛选。
- **访问权限** 公开

### 2. 请求参数

请求模型 [`WorkPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/WorkPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `keyword` | Query | `string` | 否 | 匹配作品标题、类别或地区，最多 200 个字符 |
| `category` | Query | `string` | 否 | 非遗类别，最多 50 个字符 |
| `region` | Query | `string` | 否 | 所属地区，最多 100 个字符 |
| `sort` | Query | `string` | 否 | 排序字段，publishedAt 按发布时间倒序，createdAt 按创建时间倒序，title 按标题升序 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`HeritageWorkVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageWorkVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`HeritageWorkVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageWorkVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 作品 ID |
| `data.records[].title` | `string` | 是 | 否 | 作品标题，最多 200 个字符 |
| `data.records[].category` | `string` | 是 | 否 | 非遗类别，最多 50 个字符 |
| `data.records[].region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.records[].summary` | `string` | 否 | 是 | 作品摘要，最多 500 个字符 |
| `data.records[].content` | `string` | 否 | 是 | 作品详细介绍 |
| `data.records[].coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.records[].createdBy` | `string` | 是 | 否 | 创建人账号 ID |
| `data.records[].status` | `integer` | 是 | 否 | 作品状态，0 草稿，1 待审，2 已发布，3 下架 |
| `data.records[].publishedAt` | `string (date-time)` | 否 | 是 | 最近发布时间，ISO 8601，含时区偏移 |

## 公开作品详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/works/{workId}`
- **Method 请求类型** `GET`
- **接口描述** 查看已发布作品、媒体、创作者、关联传承人及同类推荐。
- **访问权限** 公开

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `workId` | Path | `string` | 是 | 非遗作品 ID |

### 3. 返回参数

成功响应 `Result<HeritageWorkDetailVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`HeritageWorkDetailVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageWorkDetailVO.java) | 是 | 否 | 非遗作品详情 |
| `data.id` | `string` | 是 | 否 | 作品 ID |
| `data.title` | `string` | 是 | 否 | 作品标题，最多 200 个字符 |
| `data.category` | `string` | 是 | 否 | 非遗类别，最多 50 个字符 |
| `data.region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.summary` | `string` | 否 | 是 | 作品摘要，最多 500 个字符 |
| `data.content` | `string` | 否 | 是 | 作品详细介绍 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.createdBy` | `string` | 是 | 否 | 创建人账号 ID |
| `data.status` | `integer` | 是 | 否 | 作品状态，0 草稿，1 待审，2 已发布，3 下架 |
| `data.publishedAt` | `string (date-time)` | 否 | 是 | 最近发布时间，ISO 8601，含时区偏移 |
| `data.media` | [`HeritageMediaVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageMediaVO.java) 数组 | 是 | 否 | 按展示顺序排列的作品媒体 |
| `data.media[].id` | `string` | 是 | 否 | 媒体 ID |
| `data.media[].workId` | `string` | 是 | 否 | 非遗作品 ID |
| `data.media[].mediaType` | `integer` | 是 | 否 | 媒体类型，1 图片，2 视频，3 音频，4 文档 |
| `data.media[].fileUrl` | `string` | 是 | 否 | 文件访问地址，最多 512 个字符 |
| `data.media[].sortOrder` | `integer` | 是 | 否 | 展示顺序，数值小的在前，≥ 0 |
| `data.creator` | [`WorkCreatorVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/WorkCreatorVO.java) | 是 | 否 | 创作者公开资料 |
| `data.creator.id` | `string` | 是 | 否 | 创作者账号 ID |
| `data.creator.nickname` | `string` | 否 | 是 | 公开展示昵称，最多 50 个字符 |
| `data.inheritors` | [`InheritorVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/InheritorVO.java) 数组 | 是 | 否 | 传承人列表 |
| `data.inheritors[].id` | `string` | 是 | 否 | 传承人 ID |
| `data.inheritors[].name` | `string` | 是 | 否 | 传承人姓名，最多 50 个字符 |
| `data.inheritors[].title` | `string` | 否 | 是 | 传承人称号，最多 100 个字符 |
| `data.inheritors[].region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.inheritors[].avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.inheritors[].introduction` | `string` | 否 | 是 | 简介 |
| `data.inheritors[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.inheritors[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.relatedWorks` | [`HeritageWorkVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageWorkVO.java) 数组 | 是 | 否 | 同类作品推荐 |
| `data.relatedWorks[].id` | `string` | 是 | 否 | 作品 ID |
| `data.relatedWorks[].title` | `string` | 是 | 否 | 作品标题，最多 200 个字符 |
| `data.relatedWorks[].category` | `string` | 是 | 否 | 非遗类别，最多 50 个字符 |
| `data.relatedWorks[].region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.relatedWorks[].summary` | `string` | 否 | 是 | 作品摘要，最多 500 个字符 |
| `data.relatedWorks[].content` | `string` | 否 | 是 | 作品详细介绍 |
| `data.relatedWorks[].coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.relatedWorks[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.relatedWorks[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.relatedWorks[].createdBy` | `string` | 是 | 否 | 创建人账号 ID |
| `data.relatedWorks[].status` | `integer` | 是 | 否 | 作品状态，0 草稿，1 待审，2 已发布，3 下架 |
| `data.relatedWorks[].publishedAt` | `string (date-time)` | 否 | 是 | 最近发布时间，ISO 8601，含时区偏移 |

## 作品分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/works`
- **Method 请求类型** `GET`
- **接口描述** 按标题、类别、地区、状态及创建区间检索作品，含未发布内容。
- **访问权限** 管理员，需 `work:manage`

### 2. 请求参数

请求模型 [`AdminWorkPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AdminWorkPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `keyword` | Query | `string` | 否 | 匹配作品标题、类别或地区，最多 200 个字符 |
| `category` | Query | `string` | 否 | 非遗类别，最多 50 个字符 |
| `region` | Query | `string` | 否 | 所属地区，最多 100 个字符 |
| `status` | Query | `integer` | 否 | 作品状态，0 草稿，1 待审，2 已发布，3 下架 |
| `createdFrom` | Query | `string (date-time)` | 否 | 创建时间起点，含该时刻，ISO 8601，含时区偏移 |
| `createdTo` | Query | `string (date-time)` | 否 | 创建时间终点，不含该时刻，ISO 8601，含时区偏移 |
| `sort` | Query | `string` | 否 | 排序字段，publishedAt 按发布时间倒序，createdAt 按创建时间倒序，title 按标题升序 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`HeritageWorkVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageWorkVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`HeritageWorkVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageWorkVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 作品 ID |
| `data.records[].title` | `string` | 是 | 否 | 作品标题，最多 200 个字符 |
| `data.records[].category` | `string` | 是 | 否 | 非遗类别，最多 50 个字符 |
| `data.records[].region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.records[].summary` | `string` | 否 | 是 | 作品摘要，最多 500 个字符 |
| `data.records[].content` | `string` | 否 | 是 | 作品详细介绍 |
| `data.records[].coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.records[].createdBy` | `string` | 是 | 否 | 创建人账号 ID |
| `data.records[].status` | `integer` | 是 | 否 | 作品状态，0 草稿，1 待审，2 已发布，3 下架 |
| `data.records[].publishedAt` | `string (date-time)` | 否 | 是 | 最近发布时间，ISO 8601，含时区偏移 |

## 新增作品

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/works`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 创建非遗作品草稿，创建人取当前管理员。
- **访问权限** 管理员，需 `work:manage`

### 2. 请求参数

请求模型 [`HeritageWorkSaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/HeritageWorkSaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `title` | Body | `string` | 是 | 作品标题，最多 200 个字符 |
| `category` | Body | `string` | 是 | 非遗类别，最多 50 个字符 |
| `region` | Body | `string` | 否 | 所属地区，最多 100 个字符 |
| `summary` | Body | `string` | 否 | 作品摘要，最多 500 个字符 |
| `content` | Body | `string` | 否 | 作品详细介绍 |
| `coverUrl` | Body | `string` | 否 | 封面地址，最多 512 个字符 |

请求体示例

```json
{
  "title": "景德镇手工制瓷技艺",
  "category": "传统技艺",
  "region": "江西",
  "summary": "从拉坯到烧制",
  "coverUrl": "/media/work/21.jpg"
}
```

### 3. 返回参数

成功响应 `Result<HeritageWorkVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`HeritageWorkVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageWorkVO.java) | 是 | 否 | 非遗作品 |
| `data.id` | `string` | 是 | 否 | 作品 ID |
| `data.title` | `string` | 是 | 否 | 作品标题，最多 200 个字符 |
| `data.category` | `string` | 是 | 否 | 非遗类别，最多 50 个字符 |
| `data.region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.summary` | `string` | 否 | 是 | 作品摘要，最多 500 个字符 |
| `data.content` | `string` | 否 | 是 | 作品详细介绍 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.createdBy` | `string` | 是 | 否 | 创建人账号 ID |
| `data.status` | `integer` | 是 | 否 | 作品状态，0 草稿，1 待审，2 已发布，3 下架 |
| `data.publishedAt` | `string (date-time)` | 否 | 是 | 最近发布时间，ISO 8601，含时区偏移 |

## 作品详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/works/{workId}`
- **Method 请求类型** `GET`
- **接口描述** 查看后台作品详情及媒体、传承人和相关作品。
- **访问权限** 管理员，需 `work:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `workId` | Path | `string` | 是 | 非遗作品 ID |

### 3. 返回参数

成功响应 `Result<HeritageWorkDetailVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`HeritageWorkDetailVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageWorkDetailVO.java) | 是 | 否 | 非遗作品详情 |
| `data.id` | `string` | 是 | 否 | 作品 ID |
| `data.title` | `string` | 是 | 否 | 作品标题，最多 200 个字符 |
| `data.category` | `string` | 是 | 否 | 非遗类别，最多 50 个字符 |
| `data.region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.summary` | `string` | 否 | 是 | 作品摘要，最多 500 个字符 |
| `data.content` | `string` | 否 | 是 | 作品详细介绍 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.createdBy` | `string` | 是 | 否 | 创建人账号 ID |
| `data.status` | `integer` | 是 | 否 | 作品状态，0 草稿，1 待审，2 已发布，3 下架 |
| `data.publishedAt` | `string (date-time)` | 否 | 是 | 最近发布时间，ISO 8601，含时区偏移 |
| `data.media` | [`HeritageMediaVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageMediaVO.java) 数组 | 是 | 否 | 按展示顺序排列的作品媒体 |
| `data.media[].id` | `string` | 是 | 否 | 媒体 ID |
| `data.media[].workId` | `string` | 是 | 否 | 非遗作品 ID |
| `data.media[].mediaType` | `integer` | 是 | 否 | 媒体类型，1 图片，2 视频，3 音频，4 文档 |
| `data.media[].fileUrl` | `string` | 是 | 否 | 文件访问地址，最多 512 个字符 |
| `data.media[].sortOrder` | `integer` | 是 | 否 | 展示顺序，数值小的在前，≥ 0 |
| `data.creator` | [`WorkCreatorVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/WorkCreatorVO.java) | 是 | 否 | 创作者公开资料 |
| `data.creator.id` | `string` | 是 | 否 | 创作者账号 ID |
| `data.creator.nickname` | `string` | 否 | 是 | 公开展示昵称，最多 50 个字符 |
| `data.inheritors` | [`InheritorVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/InheritorVO.java) 数组 | 是 | 否 | 传承人列表 |
| `data.inheritors[].id` | `string` | 是 | 否 | 传承人 ID |
| `data.inheritors[].name` | `string` | 是 | 否 | 传承人姓名，最多 50 个字符 |
| `data.inheritors[].title` | `string` | 否 | 是 | 传承人称号，最多 100 个字符 |
| `data.inheritors[].region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.inheritors[].avatarUrl` | `string` | 否 | 是 | 头像地址，最多 512 个字符 |
| `data.inheritors[].introduction` | `string` | 否 | 是 | 简介 |
| `data.inheritors[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.inheritors[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.relatedWorks` | [`HeritageWorkVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageWorkVO.java) 数组 | 是 | 否 | 同类作品推荐 |
| `data.relatedWorks[].id` | `string` | 是 | 否 | 作品 ID |
| `data.relatedWorks[].title` | `string` | 是 | 否 | 作品标题，最多 200 个字符 |
| `data.relatedWorks[].category` | `string` | 是 | 否 | 非遗类别，最多 50 个字符 |
| `data.relatedWorks[].region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.relatedWorks[].summary` | `string` | 否 | 是 | 作品摘要，最多 500 个字符 |
| `data.relatedWorks[].content` | `string` | 否 | 是 | 作品详细介绍 |
| `data.relatedWorks[].coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.relatedWorks[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.relatedWorks[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.relatedWorks[].createdBy` | `string` | 是 | 否 | 创建人账号 ID |
| `data.relatedWorks[].status` | `integer` | 是 | 否 | 作品状态，0 草稿，1 待审，2 已发布，3 下架 |
| `data.relatedWorks[].publishedAt` | `string (date-time)` | 否 | 是 | 最近发布时间，ISO 8601，含时区偏移 |

## 修改作品

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/works/{workId}`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 更新作品信息，发布与下架通过独立状态接口执行。
- **访问权限** 管理员，需 `work:manage`

### 2. 请求参数

请求模型 [`HeritageWorkSaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/HeritageWorkSaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `workId` | Path | `string` | 是 | 非遗作品 ID |
| `title` | Body | `string` | 是 | 作品标题，最多 200 个字符 |
| `category` | Body | `string` | 是 | 非遗类别，最多 50 个字符 |
| `region` | Body | `string` | 否 | 所属地区，最多 100 个字符 |
| `summary` | Body | `string` | 否 | 作品摘要，最多 500 个字符 |
| `content` | Body | `string` | 否 | 作品详细介绍 |
| `coverUrl` | Body | `string` | 否 | 封面地址，最多 512 个字符 |

请求体示例

```json
{
  "title": "景德镇手工制瓷技艺",
  "category": "传统技艺",
  "region": "江西",
  "summary": "从拉坯到烧制",
  "coverUrl": "/media/work/21.jpg"
}
```

### 3. 返回参数

成功响应 `Result<HeritageWorkVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`HeritageWorkVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageWorkVO.java) | 是 | 否 | 非遗作品 |
| `data.id` | `string` | 是 | 否 | 作品 ID |
| `data.title` | `string` | 是 | 否 | 作品标题，最多 200 个字符 |
| `data.category` | `string` | 是 | 否 | 非遗类别，最多 50 个字符 |
| `data.region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.summary` | `string` | 否 | 是 | 作品摘要，最多 500 个字符 |
| `data.content` | `string` | 否 | 是 | 作品详细介绍 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.createdBy` | `string` | 是 | 否 | 创建人账号 ID |
| `data.status` | `integer` | 是 | 否 | 作品状态，0 草稿，1 待审，2 已发布，3 下架 |
| `data.publishedAt` | `string (date-time)` | 否 | 是 | 最近发布时间，ISO 8601，含时区偏移 |

## 删除作品

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/works/{workId}`
- **Method 请求类型** `DELETE`
- **接口描述** 仅允许对草稿或已下架作品执行软删除。
- **访问权限** 管理员，需 `work:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `workId` | Path | `string` | 是 | 非遗作品 ID |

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

## 作品状态流转

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/works/{workId}/status`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 草稿可提交待审，草稿或待审可发布，待审可退回草稿，已发布可下架。发布时记录发布时间。
- **访问权限** 管理员，需 `work:manage`

### 2. 请求参数

请求模型 [`WorkStatusDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/WorkStatusDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `workId` | Path | `string` | 是 | 非遗作品 ID |
| `status` | Body | `integer` | 是 | 作品状态，0 草稿，1 待审，2 已发布，3 下架 |

请求体示例

```json
{
  "status": 2
}
```

### 3. 返回参数

成功响应 `Result<HeritageWorkVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`HeritageWorkVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageWorkVO.java) | 是 | 否 | 非遗作品 |
| `data.id` | `string` | 是 | 否 | 作品 ID |
| `data.title` | `string` | 是 | 否 | 作品标题，最多 200 个字符 |
| `data.category` | `string` | 是 | 否 | 非遗类别，最多 50 个字符 |
| `data.region` | `string` | 否 | 是 | 所属地区，最多 100 个字符 |
| `data.summary` | `string` | 否 | 是 | 作品摘要，最多 500 个字符 |
| `data.content` | `string` | 否 | 是 | 作品详细介绍 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.createdBy` | `string` | 是 | 否 | 创建人账号 ID |
| `data.status` | `integer` | 是 | 否 | 作品状态，0 草稿，1 待审，2 已发布，3 下架 |
| `data.publishedAt` | `string (date-time)` | 否 | 是 | 最近发布时间，ISO 8601，含时区偏移 |

## 添加作品媒体

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/works/{workId}/media`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 为作品添加已上传的图片、视频、音频或文档，并设置展示顺序。
- **访问权限** 管理员，需 `work:manage`

### 2. 请求参数

请求模型 [`HeritageMediaSaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/HeritageMediaSaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `workId` | Path | `string` | 是 | 非遗作品 ID |
| `mediaType` | Body | `integer` | 是 | 媒体类型，1 图片，2 视频，3 音频，4 文档 |
| `fileUrl` | Body | `string` | 是 | 文件访问地址，最多 512 个字符 |
| `sortOrder` | Body | `integer` | 否 | 展示顺序，数值小的在前，≥ 0 |

请求体示例

```json
{
  "mediaType": 1,
  "fileUrl": "/media/work/21.jpg",
  "sortOrder": 1
}
```

### 3. 返回参数

成功响应 `Result<HeritageMediaVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`HeritageMediaVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageMediaVO.java) | 是 | 否 | 作品媒体 |
| `data.id` | `string` | 是 | 否 | 媒体 ID |
| `data.workId` | `string` | 是 | 否 | 非遗作品 ID |
| `data.mediaType` | `integer` | 是 | 否 | 媒体类型，1 图片，2 视频，3 音频，4 文档 |
| `data.fileUrl` | `string` | 是 | 否 | 文件访问地址，最多 512 个字符 |
| `data.sortOrder` | `integer` | 是 | 否 | 展示顺序，数值小的在前，≥ 0 |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": {
    "id": "48",
    "workId": "21",
    "mediaType": 1,
    "fileUrl": "/media/work/21.jpg",
    "sortOrder": 1
  }
}
```

## 修改媒体

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/works/{workId}/media/{mediaId}`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 修改指定作品的媒体信息，先校验媒体归属。
- **访问权限** 管理员，需 `work:manage`

### 2. 请求参数

请求模型 [`HeritageMediaSaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/HeritageMediaSaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `workId` | Path | `string` | 是 | 非遗作品 ID |
| `mediaId` | Path | `string` | 是 | 作品媒体 ID |
| `mediaType` | Body | `integer` | 是 | 媒体类型，1 图片，2 视频，3 音频，4 文档 |
| `fileUrl` | Body | `string` | 是 | 文件访问地址，最多 512 个字符 |
| `sortOrder` | Body | `integer` | 否 | 展示顺序，数值小的在前，≥ 0 |

请求体示例

```json
{
  "mediaType": 1,
  "fileUrl": "/media/work/22.jpg",
  "sortOrder": 2
}
```

### 3. 返回参数

成功响应 `Result<HeritageMediaVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`HeritageMediaVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/HeritageMediaVO.java) | 是 | 否 | 作品媒体 |
| `data.id` | `string` | 是 | 否 | 媒体 ID |
| `data.workId` | `string` | 是 | 否 | 非遗作品 ID |
| `data.mediaType` | `integer` | 是 | 否 | 媒体类型，1 图片，2 视频，3 音频，4 文档 |
| `data.fileUrl` | `string` | 是 | 否 | 文件访问地址，最多 512 个字符 |
| `data.sortOrder` | `integer` | 是 | 否 | 展示顺序，数值小的在前，≥ 0 |

## 移除媒体

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/works/{workId}/media/{mediaId}`
- **Method 请求类型** `DELETE`
- **接口描述** 移除该作品下的指定媒体记录，其他作品的媒体不受影响。
- **访问权限** 管理员，需 `work:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `workId` | Path | `string` | 是 | 非遗作品 ID |
| `mediaId` | Path | `string` | 是 | 作品媒体 ID |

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
