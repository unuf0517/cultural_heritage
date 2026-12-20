# 商品、分类与收藏

[接口目录与通用约定](README.md) · [OpenAPI](openapi.yaml)

商家管理自己的商品，管理员负责分类、商品审核和平台商品管理。库存通过独立接口增减。审核通过后才允许上架。

| 接口 | Method | Path | 访问范围 |
| --- | --- | --- | --- |
| [可用商品分类](#可用商品分类) | GET | `/api/v1/app/product-categories` | 公开 |
| [在售商品分页](#在售商品分页) | GET | `/api/v1/app/products` | 公开 |
| [在售商品详情](#在售商品详情) | GET | `/api/v1/app/products/{productId}` | 公开 |
| [收藏列表](#收藏列表) | GET | `/api/v1/app/favorites` | 登录用户（本人） |
| [收藏](#收藏) | PUT | `/api/v1/app/favorites/{productId}` | 登录用户（本人） |
| [取消收藏](#取消收藏) | DELETE | `/api/v1/app/favorites/{productId}` | 登录用户（本人） |
| [商品分类分页](#商品分类分页) | GET | `/api/v1/admin/product-categories` | 管理员 |
| [新增商品分类](#新增商品分类) | POST | `/api/v1/admin/product-categories` | 管理员 |
| [商品分类详情](#商品分类详情) | GET | `/api/v1/admin/product-categories/{categoryId}` | 管理员 |
| [修改商品分类](#修改商品分类) | PUT | `/api/v1/admin/product-categories/{categoryId}` | 管理员 |
| [删除商品分类](#删除商品分类) | DELETE | `/api/v1/admin/product-categories/{categoryId}` | 管理员 |
| [切换分类状态](#切换分类状态) | PUT | `/api/v1/admin/product-categories/{categoryId}/status` | 管理员 |
| [商品分页](#商品分页) | GET | `/api/v1/admin/products` | 管理员 |
| [商家商品分页](#商家商品分页) | GET | `/api/v1/merchant/products` | 商家 |
| [新增商品](#新增商品) | POST | `/api/v1/admin/products` | 管理员 |
| [商家新增商品](#商家新增商品) | POST | `/api/v1/merchant/products` | 商家 |
| [商品详情](#商品详情) | GET | `/api/v1/admin/products/{productId}` | 管理员 |
| [商家商品详情](#商家商品详情) | GET | `/api/v1/merchant/products/{productId}` | 商家 |
| [修改商品](#修改商品) | PUT | `/api/v1/admin/products/{productId}` | 管理员 |
| [商家修改商品](#商家修改商品) | PUT | `/api/v1/merchant/products/{productId}` | 商家 |
| [删除商品](#删除商品) | DELETE | `/api/v1/admin/products/{productId}` | 管理员 |
| [商家删除商品](#商家删除商品) | DELETE | `/api/v1/merchant/products/{productId}` | 商家 |
| [商品上下架](#商品上下架) | PUT | `/api/v1/admin/products/{productId}/status` | 管理员 |
| [商家商品上下架](#商家商品上下架) | PUT | `/api/v1/merchant/products/{productId}/status` | 商家 |
| [审核商品](#审核商品) | PUT | `/api/v1/admin/products/{productId}/audit` | 管理员 |
| [库存调整](#库存调整) | POST | `/api/v1/admin/products/{productId}/stock-adjustments` | 管理员 |
| [商家库存调整](#商家库存调整) | POST | `/api/v1/merchant/products/{productId}/stock-adjustments` | 商家 |

## 可用商品分类

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/product-categories`
- **Method 请求类型** `GET`
- **接口描述** 返回已启用且有效的商品分类。
- **访问权限** 公开

### 2. 请求参数

无请求参数。

### 3. 返回参数

成功响应 `Result<List<ProductCategoryVO>>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ProductCategoryVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductCategoryVO.java) 数组 | 是 | 否 | 商品分类列表 |
| `data[].id` | `string` | 是 | 否 | 商品分类 ID |
| `data[].name` | `string` | 是 | 否 | 商品分类名称，最多 50 个字符 |
| `data[].status` | `integer` | 是 | 否 | 启用状态，0 停用，1 启用 |
| `data[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": [
    {
      "id": "51",
      "name": "陶瓷器具",
      "status": 1,
      "createdAt": "2026-11-19T09:00:00+08:00",
      "updatedAt": "2026-11-19T09:00:00+08:00"
    }
  ]
}
```

## 在售商品分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/products`
- **Method 请求类型** `GET`
- **接口描述** 按关键词、分类及价格区间检索商品。仅返回已上架、审核通过且分类和经营账号有效的商品。
- **访问权限** 公开

### 2. 请求参数

请求模型 [`ProductPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ProductPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `keyword` | Query | `string` | 否 | 商品标题关键词，最多 200 个字符 |
| `categoryId` | Query | `string` | 否 | 商品分类 ID |
| `minPrice` | Query | `string` | 否 | 最低单价，含边界，元，整数部分最多 10 位，保留两位小数 |
| `maxPrice` | Query | `string` | 否 | 最高单价，含边界，元，整数部分最多 10 位，保留两位小数 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`ProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`ProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 商品 ID |
| `data.records[].merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.records[].categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.records[].title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.records[].subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.records[].price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.records[].coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.records[].images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.records[].description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.records[].stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.records[].status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.records[].auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.records[].available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 在售商品详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/products/{productId}`
- **Method 请求类型** `GET`
- **接口描述** 查看在售商品的价格、库存、详情和有序图片。
- **访问权限** 公开

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `productId` | Path | `string` | 是 | 商品 ID |

### 3. 返回参数

成功响应 `Result<ProductVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductVO.java) | 是 | 否 | 商品信息 |
| `data.id` | `string` | 是 | 否 | 商品 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 收藏列表

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/favorites`
- **Method 请求类型** `GET`
- **接口描述** 分页查看本人收藏，标记当前是否可购买。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`PageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/PageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`FavoriteVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/FavoriteVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`FavoriteVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/FavoriteVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].product` | [`ProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductVO.java) | 是 | 否 | 商品信息 |
| `data.records[].product.id` | `string` | 是 | 否 | 商品 ID |
| `data.records[].product.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.records[].product.categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.records[].product.title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.records[].product.subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.records[].product.price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.records[].product.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.records[].product.images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.records[].product.description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.records[].product.stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.records[].product.status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.records[].product.auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.records[].product.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.records[].product.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].product.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].available` | `boolean` | 是 | 否 | 当前是否可购买 |

## 收藏

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/favorites/{productId}`
- **Method 请求类型** `PUT`
- **接口描述** 收藏指定商品，重复操作视为成功。
- **访问权限** 登录用户（本人）

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `productId` | Path | `string` | 是 | 商品 ID |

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

## 取消收藏

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/favorites/{productId}`
- **Method 请求类型** `DELETE`
- **接口描述** 取消本人收藏，已取消时同样成功。
- **访问权限** 登录用户（本人）

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `productId` | Path | `string` | 是 | 商品 ID |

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

## 商品分类分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/product-categories`
- **Method 请求类型** `GET`
- **接口描述** 按名称和启用状态查找商品分类。
- **访问权限** 管理员，需 `category:manage`

### 2. 请求参数

请求模型 [`ProductCategoryPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ProductCategoryPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `name` | Query | `string` | 否 | 商品分类名称，最多 50 个字符 |
| `status` | Query | `integer` | 否 | 启用状态，0 停用，1 启用 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`ProductCategoryVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductCategoryVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`ProductCategoryVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductCategoryVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 商品分类 ID |
| `data.records[].name` | `string` | 是 | 否 | 商品分类名称，最多 50 个字符 |
| `data.records[].status` | `integer` | 是 | 否 | 启用状态，0 停用，1 启用 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 新增商品分类

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/product-categories`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 创建商品分类，名称需唯一。
- **访问权限** 管理员，需 `category:manage`

### 2. 请求参数

请求模型 [`ProductCategorySaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ProductCategorySaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `name` | Body | `string` | 是 | 商品分类名称，最多 50 个字符 |
| `status` | Body | `integer` | 否 | 启用状态，0 停用，1 启用 |

请求体示例

```json
{
  "name": "陶瓷器具",
  "status": 1
}
```

### 3. 返回参数

成功响应 `Result<ProductCategoryVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ProductCategoryVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductCategoryVO.java) | 是 | 否 | 商品分类 |
| `data.id` | `string` | 是 | 否 | 商品分类 ID |
| `data.name` | `string` | 是 | 否 | 商品分类名称，最多 50 个字符 |
| `data.status` | `integer` | 是 | 否 | 启用状态，0 停用，1 启用 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 商品分类详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/product-categories/{categoryId}`
- **Method 请求类型** `GET`
- **接口描述** 查看指定商品分类。
- **访问权限** 管理员，需 `category:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `categoryId` | Path | `string` | 是 | 商品分类 ID |

### 3. 返回参数

成功响应 `Result<ProductCategoryVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ProductCategoryVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductCategoryVO.java) | 是 | 否 | 商品分类 |
| `data.id` | `string` | 是 | 否 | 商品分类 ID |
| `data.name` | `string` | 是 | 否 | 商品分类名称，最多 50 个字符 |
| `data.status` | `integer` | 是 | 否 | 启用状态，0 停用，1 启用 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 修改商品分类

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/product-categories/{categoryId}`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 更新商品分类的名称和状态，分类名称须唯一。
- **访问权限** 管理员，需 `category:manage`

### 2. 请求参数

请求模型 [`ProductCategorySaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ProductCategorySaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `categoryId` | Path | `string` | 是 | 商品分类 ID |
| `name` | Body | `string` | 是 | 商品分类名称，最多 50 个字符 |
| `status` | Body | `integer` | 否 | 启用状态，0 停用，1 启用 |

请求体示例

```json
{
  "name": "陶瓷器具",
  "status": 1
}
```

### 3. 返回参数

成功响应 `Result<ProductCategoryVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ProductCategoryVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductCategoryVO.java) | 是 | 否 | 商品分类 |
| `data.id` | `string` | 是 | 否 | 商品分类 ID |
| `data.name` | `string` | 是 | 否 | 商品分类名称，最多 50 个字符 |
| `data.status` | `integer` | 是 | 否 | 启用状态，0 停用，1 启用 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 删除商品分类

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/product-categories/{categoryId}`
- **Method 请求类型** `DELETE`
- **接口描述** 软删除商品分类，隐藏该分类下的商品并禁止结算。
- **访问权限** 管理员，需 `category:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `categoryId` | Path | `string` | 是 | 商品分类 ID |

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

## 切换分类状态

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/product-categories/{categoryId}/status`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 切换分类启用状态。停用后该分类的商品不可公开购买。
- **访问权限** 管理员，需 `category:manage`

### 2. 请求参数

请求模型 [`CategoryStatusDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/CategoryStatusDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `categoryId` | Path | `string` | 是 | 商品分类 ID |
| `status` | Body | `integer` | 是 | 启用状态，0 停用，1 启用 |

请求体示例

```json
{
  "status": 0
}
```

### 3. 返回参数

成功响应 `Result<ProductCategoryVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`ProductCategoryVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductCategoryVO.java) | 是 | 否 | 商品分类 |
| `data.id` | `string` | 是 | 否 | 商品分类 ID |
| `data.name` | `string` | 是 | 否 | 商品分类名称，最多 50 个字符 |
| `data.status` | `integer` | 是 | 否 | 启用状态，0 停用，1 启用 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |

## 商品分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/products`
- **Method 请求类型** `GET`
- **接口描述** 按标题、分类、上下架状态、审核结果和库存区间查询平台商品。
- **访问权限** 管理员，需 `product:manage`

### 2. 请求参数

请求模型 [`AdminProductPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AdminProductPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `keyword` | Query | `string` | 否 | 商品标题关键词，最多 200 个字符 |
| `categoryId` | Query | `string` | 否 | 商品分类 ID |
| `status` | Query | `integer` | 否 | 销售状态，0 下架，1 上架 |
| `auditStatus` | Query | `integer` | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `minStock` | Query | `integer` | 否 | 库存下限，含边界，≥ 0 |
| `maxStock` | Query | `integer` | 否 | 库存上限，含边界，≥ 0 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`AdminProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AdminProductVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`AdminProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AdminProductVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 商品 ID |
| `data.records[].merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.records[].categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.records[].title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.records[].subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.records[].price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.records[].coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.records[].images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.records[].description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.records[].stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.records[].status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.records[].auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.records[].available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.records[].auditRemark` | `string` | 条件必填 | 是 | auditStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

## 商家商品分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/products`
- **Method 请求类型** `GET`
- **接口描述** 按标题、分类、上下架状态、审核结果和库存区间查询当前商家的商品。
- **访问权限** 商家，需 `product:manage`

### 2. 请求参数

请求模型 [`AdminProductPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AdminProductPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `keyword` | Query | `string` | 否 | 商品标题关键词，最多 200 个字符 |
| `categoryId` | Query | `string` | 否 | 商品分类 ID |
| `status` | Query | `integer` | 否 | 销售状态，0 下架，1 上架 |
| `auditStatus` | Query | `integer` | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `minStock` | Query | `integer` | 否 | 库存下限，含边界，≥ 0 |
| `maxStock` | Query | `integer` | 否 | 库存上限，含边界，≥ 0 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`AdminProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AdminProductVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`AdminProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AdminProductVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 商品 ID |
| `data.records[].merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.records[].categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.records[].title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.records[].subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.records[].price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.records[].coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.records[].images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.records[].description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.records[].stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.records[].status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.records[].auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.records[].available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.records[].auditRemark` | `string` | 条件必填 | 是 | auditStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

## 新增商品

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/products`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 登记平台自营商品和初始库存。所有者取当前平台自营账号，初始下架且待审。
- **访问权限** 管理员，需 `product:manage`

### 2. 请求参数

请求模型 [`ProductCreateDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ProductCreateDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `categoryId` | Body | `string` | 是 | 商品分类 ID |
| `title` | Body | `string` | 是 | 商品名称，最多 200 个字符 |
| `subtitle` | Body | `string` | 否 | 商品副标题，最多 255 个字符 |
| `price` | Body | `string` | 是 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `coverUrl` | Body | `string` | 否 | 封面地址，最多 512 个字符 |
| `images` | Body | `string[]` | 否 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `description` | Body | `string` | 否 | 商品详情富文本 |
| `stock` | Body | `integer` | 是 | 初始可售库存，≥ 0 |

请求体示例

```json
{
  "categoryId": "51",
  "title": "手绘青花茶杯",
  "price": "69.00",
  "stock": 40,
  "coverUrl": "/media/product/81.jpg",
  "images": [
    "/media/product/81-detail.jpg"
  ]
}
```

### 3. 返回参数

成功响应 `Result<AdminProductVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AdminProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AdminProductVO.java) | 是 | 否 | 后台商品及审核信息 |
| `data.id` | `string` | 是 | 否 | 商品 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.auditRemark` | `string` | 条件必填 | 是 | auditStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

## 商家新增商品

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/products`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 登记当前商家的商品和初始库存。所有者由当前登录账号确定，初始下架且待审。
- **访问权限** 商家，需 `product:manage`

### 2. 请求参数

请求模型 [`ProductCreateDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ProductCreateDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `categoryId` | Body | `string` | 是 | 商品分类 ID |
| `title` | Body | `string` | 是 | 商品名称，最多 200 个字符 |
| `subtitle` | Body | `string` | 否 | 商品副标题，最多 255 个字符 |
| `price` | Body | `string` | 是 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `coverUrl` | Body | `string` | 否 | 封面地址，最多 512 个字符 |
| `images` | Body | `string[]` | 否 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `description` | Body | `string` | 否 | 商品详情富文本 |
| `stock` | Body | `integer` | 是 | 初始可售库存，≥ 0 |

请求体示例

```json
{
  "categoryId": "51",
  "title": "手绘青花茶杯",
  "price": "69.00",
  "stock": 40,
  "coverUrl": "/media/product/81.jpg",
  "images": [
    "/media/product/81-detail.jpg"
  ]
}
```

### 3. 返回参数

成功响应 `Result<AdminProductVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AdminProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AdminProductVO.java) | 是 | 否 | 后台商品及审核信息 |
| `data.id` | `string` | 是 | 否 | 商品 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.auditRemark` | `string` | 条件必填 | 是 | auditStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

## 商品详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/products/{productId}`
- **Method 请求类型** `GET`
- **接口描述** 查看授权商品的经营资料、库存及审核意见。
- **访问权限** 管理员，需 `product:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `productId` | Path | `string` | 是 | 商品 ID |

### 3. 返回参数

成功响应 `Result<AdminProductVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AdminProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AdminProductVO.java) | 是 | 否 | 后台商品及审核信息 |
| `data.id` | `string` | 是 | 否 | 商品 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.auditRemark` | `string` | 条件必填 | 是 | auditStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

## 商家商品详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/products/{productId}`
- **Method 请求类型** `GET`
- **接口描述** 查看授权商品的经营资料、库存及审核意见。 商品必须归当前商家。
- **访问权限** 商家，需 `product:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `productId` | Path | `string` | 是 | 商品 ID |

### 3. 返回参数

成功响应 `Result<AdminProductVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AdminProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AdminProductVO.java) | 是 | 否 | 后台商品及审核信息 |
| `data.id` | `string` | 是 | 否 | 商品 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.auditRemark` | `string` | 条件必填 | 是 | auditStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

## 修改商品

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/products/{productId}`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 修改商品资料。关键展示信息或价格变化时重新下架待审，库存走独立调整接口。
- **访问权限** 管理员，需 `product:manage`

### 2. 请求参数

请求模型 [`ProductUpdateDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ProductUpdateDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `productId` | Path | `string` | 是 | 商品 ID |
| `categoryId` | Body | `string` | 是 | 商品分类 ID |
| `title` | Body | `string` | 是 | 商品名称，最多 200 个字符 |
| `subtitle` | Body | `string` | 否 | 商品副标题，最多 255 个字符 |
| `price` | Body | `string` | 是 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `coverUrl` | Body | `string` | 否 | 封面地址，最多 512 个字符 |
| `images` | Body | `string[]` | 否 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `description` | Body | `string` | 否 | 商品详情富文本 |

请求体示例

```json
{
  "categoryId": "51",
  "title": "手绘青花茶杯",
  "price": "68.00",
  "coverUrl": "/media/product/81.jpg",
  "images": [
    "/media/product/81-detail.jpg"
  ]
}
```

### 3. 返回参数

成功响应 `Result<AdminProductVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AdminProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AdminProductVO.java) | 是 | 否 | 后台商品及审核信息 |
| `data.id` | `string` | 是 | 否 | 商品 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.auditRemark` | `string` | 条件必填 | 是 | auditStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

## 商家修改商品

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/products/{productId}`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 修改商品资料。关键展示信息或价格变化时重新下架待审，库存走独立调整接口。 商品必须归当前商家。
- **访问权限** 商家，需 `product:manage`

### 2. 请求参数

请求模型 [`ProductUpdateDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ProductUpdateDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `productId` | Path | `string` | 是 | 商品 ID |
| `categoryId` | Body | `string` | 是 | 商品分类 ID |
| `title` | Body | `string` | 是 | 商品名称，最多 200 个字符 |
| `subtitle` | Body | `string` | 否 | 商品副标题，最多 255 个字符 |
| `price` | Body | `string` | 是 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `coverUrl` | Body | `string` | 否 | 封面地址，最多 512 个字符 |
| `images` | Body | `string[]` | 否 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `description` | Body | `string` | 否 | 商品详情富文本 |

请求体示例

```json
{
  "categoryId": "51",
  "title": "手绘青花茶杯",
  "price": "68.00",
  "coverUrl": "/media/product/81.jpg",
  "images": [
    "/media/product/81-detail.jpg"
  ]
}
```

### 3. 返回参数

成功响应 `Result<AdminProductVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AdminProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AdminProductVO.java) | 是 | 否 | 后台商品及审核信息 |
| `data.id` | `string` | 是 | 否 | 商品 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.auditRemark` | `string` | 条件必填 | 是 | auditStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

## 删除商品

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/products/{productId}`
- **Method 请求类型** `DELETE`
- **接口描述** 软删除商品并同步下架，历史订单保留商品快照。
- **访问权限** 管理员，需 `product:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `productId` | Path | `string` | 是 | 商品 ID |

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

## 商家删除商品

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/products/{productId}`
- **Method 请求类型** `DELETE`
- **接口描述** 软删除商品并同步下架，历史订单保留商品快照。 商品必须归当前商家。
- **访问权限** 商家，需 `product:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `productId` | Path | `string` | 是 | 商品 ID |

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

## 商品上下架

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/products/{productId}/status`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 切换商品上下架。上架要求商品审核通过、所属分类有效且商品未删除。
- **访问权限** 管理员，需 `product:manage`

### 2. 请求参数

请求模型 [`ProductStatusDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ProductStatusDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `productId` | Path | `string` | 是 | 商品 ID |
| `status` | Body | `integer` | 是 | 销售状态，0 下架，1 上架 |

请求体示例

```json
{
  "status": 1
}
```

### 3. 返回参数

成功响应 `Result<AdminProductVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AdminProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AdminProductVO.java) | 是 | 否 | 后台商品及审核信息 |
| `data.id` | `string` | 是 | 否 | 商品 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.auditRemark` | `string` | 条件必填 | 是 | auditStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

## 商家商品上下架

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/products/{productId}/status`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 切换商品上下架。上架要求商品审核通过、所属分类有效且商品未删除。 商品必须归当前商家。
- **访问权限** 商家，需 `product:manage`

### 2. 请求参数

请求模型 [`ProductStatusDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ProductStatusDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `productId` | Path | `string` | 是 | 商品 ID |
| `status` | Body | `integer` | 是 | 销售状态，0 下架，1 上架 |

请求体示例

```json
{
  "status": 1
}
```

### 3. 返回参数

成功响应 `Result<AdminProductVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AdminProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AdminProductVO.java) | 是 | 否 | 后台商品及审核信息 |
| `data.id` | `string` | 是 | 否 | 商品 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.auditRemark` | `string` | 条件必填 | 是 | auditStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

## 审核商品

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/products/{productId}/audit`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 对待审商品作出通过或拒绝决定，审批与上架分开执行。
- **访问权限** 管理员，需 `product:audit`

### 2. 请求参数

请求模型 [`ProductAuditDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/ProductAuditDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `productId` | Path | `string` | 是 | 商品 ID |
| `auditStatus` | Body | `integer` | 是 | 审核结果，1 通过，2 拒绝 |
| `auditRemark` | Body | `string` | 条件必填 | 拒绝时必填，须包含非空白字符，最多 500 个字符 |

请求体示例

```json
{
  "auditStatus": 2,
  "auditRemark": "请补充清晰的商品封面"
}
```

### 3. 返回参数

成功响应 `Result<AdminProductVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AdminProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AdminProductVO.java) | 是 | 否 | 后台商品及审核信息 |
| `data.id` | `string` | 是 | 否 | 商品 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.auditRemark` | `string` | 条件必填 | 是 | auditStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

## 库存调整

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/products/{productId}/stock-adjustments`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 按非零增量调整库存，扣减后库存须大于等于零，库存不足返回冲突。
- **访问权限** 管理员，需 `product:manage`

### 2. 请求参数

请求模型 [`StockAdjustmentDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/StockAdjustmentDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `productId` | Path | `string` | 是 | 商品 ID |
| `delta` | Body | `integer` | 是 | 库存变化量，正数入库，负数出库，不能为 0 |

请求体示例

```json
{
  "delta": -2
}
```

### 3. 返回参数

成功响应 `Result<AdminProductVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AdminProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AdminProductVO.java) | 是 | 否 | 后台商品及审核信息 |
| `data.id` | `string` | 是 | 否 | 商品 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.auditRemark` | `string` | 条件必填 | 是 | auditStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |

## 商家库存调整

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/products/{productId}/stock-adjustments`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 按非零增量调整库存，扣减后库存须大于等于零，库存不足返回冲突。 商品必须归当前商家。
- **访问权限** 商家，需 `product:manage`

### 2. 请求参数

请求模型 [`StockAdjustmentDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/StockAdjustmentDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `productId` | Path | `string` | 是 | 商品 ID |
| `delta` | Body | `integer` | 是 | 库存变化量，正数入库，负数出库，不能为 0 |

请求体示例

```json
{
  "delta": -2
}
```

### 3. 返回参数

成功响应 `Result<AdminProductVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AdminProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AdminProductVO.java) | 是 | 否 | 后台商品及审核信息 |
| `data.id` | `string` | 是 | 否 | 商品 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.auditRemark` | `string` | 条件必填 | 是 | auditStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
