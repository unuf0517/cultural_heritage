# 商品评价

[接口目录与通用约定](README.md) · [OpenAPI](openapi.yaml)

每条订单明细限评价一次。公开查询返回评分、评价内容、评价 ID 和时间。后台按权限查看关联订单，商家只访问本店评价。

| 接口 | Method | Path | 访问范围 |
| --- | --- | --- | --- |
| [公开商品评价](#公开商品评价) | GET | `/api/v1/app/products/{productId}/reviews` | 公开 |
| [提交评价](#提交评价) | POST | `/api/v1/app/order-items/{orderItemId}/reviews` | 登录用户（本人） |
| [评价分页](#评价分页) | GET | `/api/v1/admin/reviews` | 管理员 |
| [商家评价分页](#商家评价分页) | GET | `/api/v1/merchant/reviews` | 商家 |
| [评价详情](#评价详情) | GET | `/api/v1/admin/reviews/{reviewId}` | 管理员 |
| [商家评价详情](#商家评价详情) | GET | `/api/v1/merchant/reviews/{reviewId}` | 商家 |
| [软删除评价](#软删除评价) | DELETE | `/api/v1/admin/reviews/{reviewId}` | 管理员 |

## 公开商品评价

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/products/{productId}/reviews`
- **Method 请求类型** `GET`
- **接口描述** 分页展示可见商品的公开评价，隐藏买家联系方式、订单号和私有信息。
- **访问权限** 公开

### 2. 请求参数

请求模型 [`PageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/PageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `productId` | Path | `string` | 是 | 商品 ID |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`PublicReviewVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/PublicReviewVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`PublicReviewVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/PublicReviewVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 评价 ID |
| `data.records[].rating` | `integer` | 是 | 否 | 星级评分，1 至 5 星 |
| `data.records[].content` | `string` | 是 | 否 | 评价内容，支持富文本 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": {
    "total": 1,
    "records": [
      {
        "id": "91",
        "rating": 5,
        "content": "釉色温润，包装完好。",
        "createdAt": "2026-11-19T09:00:00+08:00"
      }
    ]
  }
}
```

## 提交评价

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/order-items/{orderItemId}/reviews`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 本人已完成订单的每条明细限评价一次，校验评分并过滤富文本。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`ProductReviewDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ProductReviewDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `orderItemId` | Path | `string` | 是 | 成交订单明细 ID |
| `rating` | Body | `integer` | 是 | 星级评分，1 至 5 星 |
| `content` | Body | `string` | 是 | 评价内容，支持富文本 |

请求体示例

```json
{
  "rating": 5,
  "content": "釉色温润，包装完好。"
}
```

### 3. 返回参数

成功响应 `Result<ProductReviewVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ProductReviewVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductReviewVO.java) | 是 | 否 | 订单明细评价 |
| `data.id` | `string` | 是 | 否 | 评价 ID |
| `data.orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data.productId` | `string` | 是 | 否 | 商品 ID |
| `data.rating` | `integer` | 是 | 否 | 星级评分，1 至 5 星 |
| `data.content` | `string` | 是 | 否 | 评价内容，支持富文本 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.orderItemId` | `string` | 是 | 否 | 成交订单明细 ID |

## 评价分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/reviews`
- **Method 请求类型** `GET`
- **接口描述** 按订单号和评分查询平台商品评价。
- **访问权限** 管理员，需 `review:read`

### 2. 请求参数

请求模型 [`ReviewPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ReviewPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `orderNo` | Query | `string` | 否 | 业务订单号，精确匹配，最多 40 个字符 |
| `rating` | Query | `integer` | 否 | 星级评分，1 至 5 星 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`ProductReviewVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductReviewVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`ProductReviewVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductReviewVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 评价 ID |
| `data.records[].orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data.records[].productId` | `string` | 是 | 否 | 商品 ID |
| `data.records[].rating` | `integer` | 是 | 否 | 星级评分，1 至 5 星 |
| `data.records[].content` | `string` | 是 | 否 | 评价内容，支持富文本 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].orderItemId` | `string` | 是 | 否 | 成交订单明细 ID |

## 商家评价分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/reviews`
- **Method 请求类型** `GET`
- **接口描述** 按订单号和评分查询自家订单产生的评价。
- **访问权限** 商家，需 `review:read`

### 2. 请求参数

请求模型 [`ReviewPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ReviewPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `orderNo` | Query | `string` | 否 | 业务订单号，精确匹配，最多 40 个字符 |
| `rating` | Query | `integer` | 否 | 星级评分，1 至 5 星 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`ProductReviewVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductReviewVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`ProductReviewVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductReviewVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 评价 ID |
| `data.records[].orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data.records[].productId` | `string` | 是 | 否 | 商品 ID |
| `data.records[].rating` | `integer` | 是 | 否 | 星级评分，1 至 5 星 |
| `data.records[].content` | `string` | 是 | 否 | 评价内容，支持富文本 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].orderItemId` | `string` | 是 | 否 | 成交订单明细 ID |

## 评价详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/reviews/{reviewId}`
- **Method 请求类型** `GET`
- **接口描述** 在订单归属范围内查看商品评价和对应订单明细标识。
- **访问权限** 管理员，需 `review:read`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `reviewId` | Path | `string` | 是 | 评价 ID |

### 3. 返回参数

成功响应 `Result<ProductReviewVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ProductReviewVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductReviewVO.java) | 是 | 否 | 订单明细评价 |
| `data.id` | `string` | 是 | 否 | 评价 ID |
| `data.orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data.productId` | `string` | 是 | 否 | 商品 ID |
| `data.rating` | `integer` | 是 | 否 | 星级评分，1 至 5 星 |
| `data.content` | `string` | 是 | 否 | 评价内容，支持富文本 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.orderItemId` | `string` | 是 | 否 | 成交订单明细 ID |

## 商家评价详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/reviews/{reviewId}`
- **Method 请求类型** `GET`
- **接口描述** 在订单归属范围内查看商品评价和对应订单明细标识。 所关联订单必须归当前商家。
- **访问权限** 商家，需 `review:read`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `reviewId` | Path | `string` | 是 | 评价 ID |

### 3. 返回参数

成功响应 `Result<ProductReviewVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ProductReviewVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductReviewVO.java) | 是 | 否 | 订单明细评价 |
| `data.id` | `string` | 是 | 否 | 评价 ID |
| `data.orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data.productId` | `string` | 是 | 否 | 商品 ID |
| `data.rating` | `integer` | 是 | 否 | 星级评分，1 至 5 星 |
| `data.content` | `string` | 是 | 否 | 评价内容，支持富文本 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.orderItemId` | `string` | 是 | 否 | 成交订单明细 ID |

## 软删除评价

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/reviews/{reviewId}`
- **Method 请求类型** `DELETE`
- **接口描述** 管理员隐藏违规评价，保留原始记录和一次评价限制。
- **访问权限** 管理员，需 `review:delete`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `reviewId` | Path | `string` | 是 | 评价 ID |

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
