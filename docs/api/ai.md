# AI 会话与流式问答

[接口目录与通用约定](README.md) · [OpenAPI](openapi.yaml)

会话、用户提问和回答只对本人可见。同一会话同一时刻只接收一次生成请求，流式问答通过 POST 建立 SSE 连接。

| 接口 | Method | Path | 访问范围 |
| --- | --- | --- | --- |
| [会话分页](#会话分页) | GET | `/api/v1/app/conversations` | 登录用户（本人） |
| [新建会话](#新建会话) | POST | `/api/v1/app/conversations` | 登录用户（本人） |
| [消息历史](#消息历史) | GET | `/api/v1/app/conversations/{conversationId}/messages` | 登录用户（本人） |
| [发送消息并接收流式回答](#发送消息并接收流式回答) | POST | `/api/v1/app/conversations/{conversationId}/messages` | 登录用户（本人） |
| [永久删除会话](#永久删除会话) | DELETE | `/api/v1/app/conversations/{conversationId}` | 登录用户（本人） |

## 会话分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/conversations`
- **Method 请求类型** `GET`
- **接口描述** 按最近更新时间倒序列出本人会话。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`PageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/PageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`AiConversationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AiConversationVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`AiConversationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AiConversationVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 会话 ID |
| `data.records[].title` | `string` | 是 | 否 | 会话标题，最多 100 个字符 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 新建会话

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/conversations`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 新建本人会话。省略标题时使用“新对话”，此时请求体传空对象。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`ConversationCreateDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ConversationCreateDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `title` | Body | `string` | 否 | 会话标题，默认“新对话”，最多 100 个字符 |

请求体示例

```json
{
  "title": "青花瓷烧制工艺"
}
```

### 3. 返回参数

成功响应 `Result<AiConversationVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AiConversationVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AiConversationVO.java) | 是 | 否 | AI 会话 |
| `data.id` | `string` | 是 | 否 | 会话 ID |
| `data.title` | `string` | 是 | 否 | 会话标题，最多 100 个字符 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": {
    "id": "201",
    "title": "青花瓷烧制工艺",
    "createdAt": "2026-11-19T09:00:00+08:00",
    "updatedAt": "2026-11-19T09:00:00+08:00"
  }
}
```

## 消息历史

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/conversations/{conversationId}/messages`
- **Method 请求类型** `GET`
- **接口描述** 按消息 ID 查询本人指定会话的历史消息。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`PageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/PageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `conversationId` | Path | `string` | 是 | 会话 ID |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`AiMessageVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AiMessageVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`AiMessageVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AiMessageVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 消息 ID |
| `data.records[].conversationId` | `string` | 是 | 否 | 会话 ID |
| `data.records[].role` | `string` | 是 | 否 | 消息发送方，user 用户，assistant 智能助手 |
| `data.records[].content` | `string` | 是 | 否 | 消息正文 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 发送消息并接收流式回答

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/conversations/{conversationId}/messages`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 保存用户问题后流式发送回答，同会话只允许一次生成。保存完整回答后发送 done，生成失败发送 error。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`AiQuestionDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AiQuestionDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `conversationId` | Path | `string` | 是 | 会话 ID |
| `content` | Body | `string` | 是 | 本次用户提问，最多 4000 个字符 |

请求体示例

```json
{
  "content": "青花瓷的蓝色是怎样形成的？"
}
```

### 3. 返回参数

HTTP 200 返回 `text/event-stream`。每个事件的 `data` 行都是 JSON。连接建立前的失败使用普通 JSON 错误响应，流中的 error 事件使用 `Result<Void>`。

| 事件 | 参数名称 | 类型 | 是否必须 | 说明 |
| --- | --- | --- | --- | --- |
| delta | `content` | `string` | 是 | 新增文本，按到达顺序拼接。对应 [`AiDeltaVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AiDeltaVO.java) |
| done | `messageId` | `string` | 是 | 已保存的回答 ID。对应 [`AiDoneVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AiDoneVO.java) |
| error | `code` | `integer` | 是 | 失败值 0 |
| error | `msg` | `string` | 是 | 错误提示 |
| error | `data` | `null` | 是 | 固定为 null |

成功事件示例

```text
event: delta
data: {"content":"你好"}

event: done
data: {"messageId":"1001"}
```

失败事件示例

```text
event: error
data: {"code":0,"msg":"回答生成失败","data":null}
```

## 永久删除会话

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/conversations/{conversationId}`
- **Method 请求类型** `DELETE`
- **接口描述** 永久删除本人会话及消息，阻止未完成的生成任务再次写入。
- **访问权限** 登录用户（本人）

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `conversationId` | Path | `string` | 是 | 会话 ID |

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
