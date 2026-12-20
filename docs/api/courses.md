# 课程、章节与学习记录

[接口目录与通用约定](README.md) · [OpenAPI](openapi.yaml)

公开课程须处于已发布状态。章节隶属指定课程。每个账号每门课程保存一条续学记录，播放位置按秒计。

| 接口 | Method | Path | 访问范围 |
| --- | --- | --- | --- |
| [公开课程分页](#公开课程分页) | GET | `/api/v1/app/courses` | 公开 |
| [公开课程详情](#公开课程详情) | GET | `/api/v1/app/courses/{courseId}` | 公开 |
| [公开章节目录](#公开章节目录) | GET | `/api/v1/app/courses/{courseId}/chapters` | 公开 |
| [公开章节详情](#公开章节详情) | GET | `/api/v1/app/courses/{courseId}/chapters/{chapterId}` | 公开 |
| [本人学习记录](#本人学习记录) | GET | `/api/v1/app/courses/{courseId}/study-record` | 登录用户（本人） |
| [保存学习记录](#保存学习记录) | PUT | `/api/v1/app/courses/{courseId}/study-record` | 登录用户（本人） |
| [课程分页](#课程分页) | GET | `/api/v1/admin/courses` | 管理员 |
| [新增课程](#新增课程) | POST | `/api/v1/admin/courses` | 管理员 |
| [课程详情](#课程详情) | GET | `/api/v1/admin/courses/{courseId}` | 管理员 |
| [修改课程](#修改课程) | PUT | `/api/v1/admin/courses/{courseId}` | 管理员 |
| [删除课程](#删除课程) | DELETE | `/api/v1/admin/courses/{courseId}` | 管理员 |
| [切换课程状态](#切换课程状态) | PUT | `/api/v1/admin/courses/{courseId}/status` | 管理员 |
| [章节分页](#章节分页) | GET | `/api/v1/admin/courses/{courseId}/chapters` | 管理员 |
| [新增章节](#新增章节) | POST | `/api/v1/admin/courses/{courseId}/chapters` | 管理员 |
| [章节详情](#章节详情) | GET | `/api/v1/admin/courses/{courseId}/chapters/{chapterId}` | 管理员 |
| [修改章节](#修改章节) | PUT | `/api/v1/admin/courses/{courseId}/chapters/{chapterId}` | 管理员 |
| [删除章节](#删除章节) | DELETE | `/api/v1/admin/courses/{courseId}/chapters/{chapterId}` | 管理员 |

## 公开课程分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/courses`
- **Method 请求类型** `GET`
- **接口描述** 按标题和难度查询已发布课程。
- **访问权限** 公开

### 2. 请求参数

请求模型 [`CoursePageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/CoursePageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `keyword` | Query | `string` | 否 | 课程标题关键词，最多 200 个字符 |
| `difficulty` | Query | `integer` | 否 | 难度，1 入门，2 中级，3 高级 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`CourseVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`CourseVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 课程 ID |
| `data.records[].title` | `string` | 是 | 否 | 课程标题，最多 200 个字符 |
| `data.records[].difficulty` | `integer` | 是 | 否 | 难度，1 入门，2 中级，3 高级 |
| `data.records[].coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.records[].introduction` | `string` | 否 | 是 | 简介 |
| `data.records[].status` | `integer` | 是 | 否 | 发布状态，0 未发布，1 已发布 |
| `data.records[].chapterCount` | `integer` | 是 | 否 | 有效章节数，≥ 0 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.records[].createdBy` | `string` | 是 | 否 | 创建人账号 ID |

## 公开课程详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/courses/{courseId}`
- **Method 请求类型** `GET`
- **接口描述** 查看已发布课程的简介、章节数量和目录。
- **访问权限** 公开

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `courseId` | Path | `string` | 是 | 课程 ID |

### 3. 返回参数

成功响应 `Result<CourseDetailVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`CourseDetailVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseDetailVO.java) | 是 | 否 | 课程详情 |
| `data.id` | `string` | 是 | 否 | 课程 ID |
| `data.title` | `string` | 是 | 否 | 课程标题，最多 200 个字符 |
| `data.difficulty` | `integer` | 是 | 否 | 难度，1 入门，2 中级，3 高级 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.introduction` | `string` | 否 | 是 | 简介 |
| `data.status` | `integer` | 是 | 否 | 发布状态，0 未发布，1 已发布 |
| `data.chapterCount` | `integer` | 是 | 否 | 有效章节数，≥ 0 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.chapters` | [`CourseChapterSummaryVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseChapterSummaryVO.java) 数组 | 是 | 否 | 课程章节目录 |
| `data.chapters[].id` | `string` | 是 | 否 | 章节 ID |
| `data.chapters[].courseId` | `string` | 是 | 否 | 课程 ID |
| `data.chapters[].title` | `string` | 是 | 否 | 章节标题，最多 200 个字符 |
| `data.chapters[].sortOrder` | `integer` | 是 | 否 | 展示顺序，数值小的在前，≥ 0 |
| `data.createdBy` | `string` | 是 | 否 | 创建人账号 ID |

## 公开章节目录

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/courses/{courseId}/chapters`
- **Method 请求类型** `GET`
- **接口描述** 按展示顺序和章节 ID 返回已发布课程下的有效章节。
- **访问权限** 公开

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `courseId` | Path | `string` | 是 | 课程 ID |

### 3. 返回参数

成功响应 `Result<List<CourseChapterSummaryVO>>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`CourseChapterSummaryVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseChapterSummaryVO.java) 数组 | 是 | 否 | 章节目录项列表 |
| `data[].id` | `string` | 是 | 否 | 章节 ID |
| `data[].courseId` | `string` | 是 | 否 | 课程 ID |
| `data[].title` | `string` | 是 | 否 | 章节标题，最多 200 个字符 |
| `data[].sortOrder` | `integer` | 是 | 否 | 展示顺序，数值小的在前，≥ 0 |

## 公开章节详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/courses/{courseId}/chapters/{chapterId}`
- **Method 请求类型** `GET`
- **接口描述** 在指定课程内读取章节图文与教学视频，校验章节所属课程和可见性。
- **访问权限** 公开

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `courseId` | Path | `string` | 是 | 课程 ID |
| `chapterId` | Path | `string` | 是 | 章节 ID |

### 3. 返回参数

成功响应 `Result<CourseChapterVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`CourseChapterVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseChapterVO.java) | 是 | 否 | 课程章节 |
| `data.id` | `string` | 是 | 否 | 章节 ID |
| `data.courseId` | `string` | 是 | 否 | 课程 ID |
| `data.title` | `string` | 是 | 否 | 章节标题，最多 200 个字符 |
| `data.sortOrder` | `integer` | 是 | 否 | 展示顺序，数值小的在前，≥ 0 |
| `data.content` | `string` | 否 | 是 | 章节图文 |
| `data.videoUrl` | `string` | 否 | 是 | 教学视频地址，最多 512 个字符 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 本人学习记录

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/courses/{courseId}/study-record`
- **Method 请求类型** `GET`
- **接口描述** 读取本人在该课程的续学位置，首次学习尚无记录时返回 404。
- **访问权限** 登录用户（本人）

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `courseId` | Path | `string` | 是 | 课程 ID |

### 3. 返回参数

成功响应 `Result<StudyRecordVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`StudyRecordVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/StudyRecordVO.java) | 是 | 否 | 课程续学记录 |
| `data.id` | `string` | 是 | 否 | 学习记录 ID |
| `data.courseId` | `string` | 是 | 否 | 课程 ID |
| `data.lastChapterId` | `string` | 是 | 否 | 最后学习的章节 ID |
| `data.positionSeconds` | `integer` | 是 | 否 | 视频续播位置，单位为秒，≥ 0 |
| `data.progress` | `integer` | 是 | 否 | 学习进度百分比，0 至 100 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最后学习时间，ISO 8601，含时区偏移 |

## 保存学习记录

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/courses/{courseId}/study-record`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 按本人账号和课程保存或更新一条续学记录，校验章节归属、进度和播放位置。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`StudyRecordSaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/StudyRecordSaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `courseId` | Path | `string` | 是 | 课程 ID |
| `lastChapterId` | Body | `string` | 是 | 最后学习的章节 ID |
| `positionSeconds` | Body | `integer` | 是 | 视频续播位置，单位为秒，≥ 0 |
| `progress` | Body | `integer` | 是 | 学习进度百分比，0 至 100 |

请求体示例

```json
{
  "lastChapterId": "63",
  "positionSeconds": 145,
  "progress": 35
}
```

### 3. 返回参数

成功响应 `Result<StudyRecordVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`StudyRecordVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/StudyRecordVO.java) | 是 | 否 | 课程续学记录 |
| `data.id` | `string` | 是 | 否 | 学习记录 ID |
| `data.courseId` | `string` | 是 | 否 | 课程 ID |
| `data.lastChapterId` | `string` | 是 | 否 | 最后学习的章节 ID |
| `data.positionSeconds` | `integer` | 是 | 否 | 视频续播位置，单位为秒，≥ 0 |
| `data.progress` | `integer` | 是 | 否 | 学习进度百分比，0 至 100 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最后学习时间，ISO 8601，含时区偏移 |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": {
    "id": "67",
    "courseId": "31",
    "lastChapterId": "63",
    "positionSeconds": 145,
    "progress": 35,
    "updatedAt": "2026-11-19T09:00:00+08:00"
  }
}
```

## 课程分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/courses`
- **Method 请求类型** `GET`
- **接口描述** 按标题、难度和发布状态查询课程及有效章节数。
- **访问权限** 管理员，需 `course:manage`

### 2. 请求参数

请求模型 [`AdminCoursePageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AdminCoursePageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `keyword` | Query | `string` | 否 | 课程标题关键词，最多 200 个字符 |
| `difficulty` | Query | `integer` | 否 | 难度，1 入门，2 中级，3 高级 |
| `status` | Query | `integer` | 否 | 发布状态，0 未发布，1 已发布 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`CourseVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`CourseVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 课程 ID |
| `data.records[].title` | `string` | 是 | 否 | 课程标题，最多 200 个字符 |
| `data.records[].difficulty` | `integer` | 是 | 否 | 难度，1 入门，2 中级，3 高级 |
| `data.records[].coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.records[].introduction` | `string` | 否 | 是 | 简介 |
| `data.records[].status` | `integer` | 是 | 否 | 发布状态，0 未发布，1 已发布 |
| `data.records[].chapterCount` | `integer` | 是 | 否 | 有效章节数，≥ 0 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.records[].createdBy` | `string` | 是 | 否 | 创建人账号 ID |

## 新增课程

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/courses`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 创建未发布课程，记录当前管理员为创建人。
- **访问权限** 管理员，需 `course:manage`

### 2. 请求参数

请求模型 [`CourseSaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/CourseSaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `title` | Body | `string` | 是 | 课程标题，最多 200 个字符 |
| `difficulty` | Body | `integer` | 是 | 难度，1 入门，2 中级，3 高级 |
| `coverUrl` | Body | `string` | 否 | 封面地址，最多 512 个字符 |
| `introduction` | Body | `string` | 否 | 简介 |

请求体示例

```json
{
  "title": "陶瓷拉坯入门",
  "difficulty": 1,
  "introduction": "学习定中心与提拉。"
}
```

### 3. 返回参数

成功响应 `Result<CourseVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`CourseVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseVO.java) | 是 | 否 | 在线课程 |
| `data.id` | `string` | 是 | 否 | 课程 ID |
| `data.title` | `string` | 是 | 否 | 课程标题，最多 200 个字符 |
| `data.difficulty` | `integer` | 是 | 否 | 难度，1 入门，2 中级，3 高级 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.introduction` | `string` | 否 | 是 | 简介 |
| `data.status` | `integer` | 是 | 否 | 发布状态，0 未发布，1 已发布 |
| `data.chapterCount` | `integer` | 是 | 否 | 有效章节数，≥ 0 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.createdBy` | `string` | 是 | 否 | 创建人账号 ID |

## 课程详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/courses/{courseId}`
- **Method 请求类型** `GET`
- **接口描述** 查看课程与按顺序排列的章节目录。
- **访问权限** 管理员，需 `course:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `courseId` | Path | `string` | 是 | 课程 ID |

### 3. 返回参数

成功响应 `Result<CourseDetailVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`CourseDetailVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseDetailVO.java) | 是 | 否 | 课程详情 |
| `data.id` | `string` | 是 | 否 | 课程 ID |
| `data.title` | `string` | 是 | 否 | 课程标题，最多 200 个字符 |
| `data.difficulty` | `integer` | 是 | 否 | 难度，1 入门，2 中级，3 高级 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.introduction` | `string` | 否 | 是 | 简介 |
| `data.status` | `integer` | 是 | 否 | 发布状态，0 未发布，1 已发布 |
| `data.chapterCount` | `integer` | 是 | 否 | 有效章节数，≥ 0 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.chapters` | [`CourseChapterSummaryVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseChapterSummaryVO.java) 数组 | 是 | 否 | 课程章节目录 |
| `data.chapters[].id` | `string` | 是 | 否 | 章节 ID |
| `data.chapters[].courseId` | `string` | 是 | 否 | 课程 ID |
| `data.chapters[].title` | `string` | 是 | 否 | 章节标题，最多 200 个字符 |
| `data.chapters[].sortOrder` | `integer` | 是 | 否 | 展示顺序，数值小的在前，≥ 0 |
| `data.createdBy` | `string` | 是 | 否 | 创建人账号 ID |

## 修改课程

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/courses/{courseId}`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 修改课程资料，发布状态单独维护。
- **访问权限** 管理员，需 `course:manage`

### 2. 请求参数

请求模型 [`CourseSaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/CourseSaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `courseId` | Path | `string` | 是 | 课程 ID |
| `title` | Body | `string` | 是 | 课程标题，最多 200 个字符 |
| `difficulty` | Body | `integer` | 是 | 难度，1 入门，2 中级，3 高级 |
| `coverUrl` | Body | `string` | 否 | 封面地址，最多 512 个字符 |
| `introduction` | Body | `string` | 否 | 简介 |

请求体示例

```json
{
  "title": "陶瓷拉坯入门",
  "difficulty": 1,
  "introduction": "学习定中心与提拉。"
}
```

### 3. 返回参数

成功响应 `Result<CourseVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`CourseVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseVO.java) | 是 | 否 | 在线课程 |
| `data.id` | `string` | 是 | 否 | 课程 ID |
| `data.title` | `string` | 是 | 否 | 课程标题，最多 200 个字符 |
| `data.difficulty` | `integer` | 是 | 否 | 难度，1 入门，2 中级，3 高级 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.introduction` | `string` | 否 | 是 | 简介 |
| `data.status` | `integer` | 是 | 否 | 发布状态，0 未发布，1 已发布 |
| `data.chapterCount` | `integer` | 是 | 否 | 有效章节数，≥ 0 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.createdBy` | `string` | 是 | 否 | 创建人账号 ID |

## 删除课程

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/courses/{courseId}`
- **Method 请求类型** `DELETE`
- **接口描述** 软删除课程并隐藏公开入口，保留关联学习记录。
- **访问权限** 管理员，需 `course:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `courseId` | Path | `string` | 是 | 课程 ID |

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

## 切换课程状态

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/courses/{courseId}/status`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 发布课程或撤回发布。撤回后在公开列表和章节中隐藏。
- **访问权限** 管理员，需 `course:manage`

### 2. 请求参数

请求模型 [`CourseStatusDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/CourseStatusDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `courseId` | Path | `string` | 是 | 课程 ID |
| `status` | Body | `integer` | 是 | 发布状态，0 未发布，1 已发布 |

请求体示例

```json
{
  "status": 1
}
```

### 3. 返回参数

成功响应 `Result<CourseVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`CourseVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseVO.java) | 是 | 否 | 在线课程 |
| `data.id` | `string` | 是 | 否 | 课程 ID |
| `data.title` | `string` | 是 | 否 | 课程标题，最多 200 个字符 |
| `data.difficulty` | `integer` | 是 | 否 | 难度，1 入门，2 中级，3 高级 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.introduction` | `string` | 否 | 是 | 简介 |
| `data.status` | `integer` | 是 | 否 | 发布状态，0 未发布，1 已发布 |
| `data.chapterCount` | `integer` | 是 | 否 | 有效章节数，≥ 0 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.createdBy` | `string` | 是 | 否 | 创建人账号 ID |

## 章节分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/courses/{courseId}/chapters`
- **Method 请求类型** `GET`
- **接口描述** 分页查询该课程下的有效章节。
- **访问权限** 管理员，需 `chapter:manage`

### 2. 请求参数

请求模型 [`PageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/PageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `courseId` | Path | `string` | 是 | 课程 ID |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`CourseChapterVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseChapterVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`CourseChapterVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseChapterVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 章节 ID |
| `data.records[].courseId` | `string` | 是 | 否 | 课程 ID |
| `data.records[].title` | `string` | 是 | 否 | 章节标题，最多 200 个字符 |
| `data.records[].sortOrder` | `integer` | 是 | 否 | 展示顺序，数值小的在前，≥ 0 |
| `data.records[].content` | `string` | 否 | 是 | 章节图文 |
| `data.records[].videoUrl` | `string` | 否 | 是 | 教学视频地址，最多 512 个字符 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 新增章节

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/courses/{courseId}/chapters`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 在指定课程下创建图文章节或视频章节，至少提供一种内容。
- **访问权限** 管理员，需 `chapter:manage`

### 2. 请求参数

请求模型 [`CourseChapterSaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/CourseChapterSaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `courseId` | Path | `string` | 是 | 课程 ID |
| `title` | Body | `string` | 是 | 章节标题，最多 200 个字符 |
| `sortOrder` | Body | `integer` | 否 | 展示顺序，数值小的在前，≥ 0 |
| `content` | Body | `string` | 条件必填 | 章节图文，与 videoUrl 至少提供一项 |
| `videoUrl` | Body | `string` | 条件必填 | 教学视频地址，与 content 至少提供一项，最多 512 个字符 |

请求体示例

```json
{
  "title": "定中心",
  "sortOrder": 1,
  "videoUrl": "/media/course/63.mp4"
}
```

### 3. 返回参数

成功响应 `Result<CourseChapterVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`CourseChapterVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseChapterVO.java) | 是 | 否 | 课程章节 |
| `data.id` | `string` | 是 | 否 | 章节 ID |
| `data.courseId` | `string` | 是 | 否 | 课程 ID |
| `data.title` | `string` | 是 | 否 | 章节标题，最多 200 个字符 |
| `data.sortOrder` | `integer` | 是 | 否 | 展示顺序，数值小的在前，≥ 0 |
| `data.content` | `string` | 否 | 是 | 章节图文 |
| `data.videoUrl` | `string` | 否 | 是 | 教学视频地址，最多 512 个字符 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 章节详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/courses/{courseId}/chapters/{chapterId}`
- **Method 请求类型** `GET`
- **接口描述** 查看归属该课程的章节正文和教学视频。
- **访问权限** 管理员，需 `chapter:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `courseId` | Path | `string` | 是 | 课程 ID |
| `chapterId` | Path | `string` | 是 | 章节 ID |

### 3. 返回参数

成功响应 `Result<CourseChapterVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`CourseChapterVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseChapterVO.java) | 是 | 否 | 课程章节 |
| `data.id` | `string` | 是 | 否 | 章节 ID |
| `data.courseId` | `string` | 是 | 否 | 课程 ID |
| `data.title` | `string` | 是 | 否 | 章节标题，最多 200 个字符 |
| `data.sortOrder` | `integer` | 是 | 否 | 展示顺序，数值小的在前，≥ 0 |
| `data.content` | `string` | 否 | 是 | 章节图文 |
| `data.videoUrl` | `string` | 否 | 是 | 教学视频地址，最多 512 个字符 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 修改章节

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/courses/{courseId}/chapters/{chapterId}`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 校验章节归属并修改章节内容或排序，至少提供图文或视频之一。
- **访问权限** 管理员，需 `chapter:manage`

### 2. 请求参数

请求模型 [`CourseChapterSaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/CourseChapterSaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `courseId` | Path | `string` | 是 | 课程 ID |
| `chapterId` | Path | `string` | 是 | 章节 ID |
| `title` | Body | `string` | 是 | 章节标题，最多 200 个字符 |
| `sortOrder` | Body | `integer` | 否 | 展示顺序，数值小的在前，≥ 0 |
| `content` | Body | `string` | 条件必填 | 章节图文，与 videoUrl 至少提供一项 |
| `videoUrl` | Body | `string` | 条件必填 | 教学视频地址，与 content 至少提供一项，最多 512 个字符 |

请求体示例

```json
{
  "title": "定中心",
  "sortOrder": 1,
  "videoUrl": "/media/course/63.mp4"
}
```

### 3. 返回参数

成功响应 `Result<CourseChapterVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`CourseChapterVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CourseChapterVO.java) | 是 | 否 | 课程章节 |
| `data.id` | `string` | 是 | 否 | 章节 ID |
| `data.courseId` | `string` | 是 | 否 | 课程 ID |
| `data.title` | `string` | 是 | 否 | 章节标题，最多 200 个字符 |
| `data.sortOrder` | `integer` | 是 | 否 | 展示顺序，数值小的在前，≥ 0 |
| `data.content` | `string` | 否 | 是 | 章节图文 |
| `data.videoUrl` | `string` | 否 | 是 | 教学视频地址，最多 512 个字符 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 删除章节

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/courses/{courseId}/chapters/{chapterId}`
- **Method 请求类型** `DELETE`
- **接口描述** 软删除指定课程下的章节。续学时若该章节已不可用，定位至可用章节。
- **访问权限** 管理员，需 `chapter:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `courseId` | Path | `string` | 是 | 课程 ID |
| `chapterId` | Path | `string` | 是 | 章节 ID |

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
