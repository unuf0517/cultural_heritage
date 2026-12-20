# 收货地址与购物车

[接口目录与通用约定](README.md) · [OpenAPI](openapi.yaml)

地址与购物车均从登录身份确定归属。购物车价格随商品变动，成交价按提交订单时的服务端校验结果确定。

| 接口 | Method | Path | 访问范围 |
| --- | --- | --- | --- |
| [本人地址](#本人地址) | GET | `/api/v1/app/addresses` | 登录用户（本人） |
| [新增地址](#新增地址) | POST | `/api/v1/app/addresses` | 登录用户（本人） |
| [地址详情](#地址详情) | GET | `/api/v1/app/addresses/{addressId}` | 登录用户（本人） |
| [修改地址](#修改地址) | PUT | `/api/v1/app/addresses/{addressId}` | 登录用户（本人） |
| [删除地址](#删除地址) | DELETE | `/api/v1/app/addresses/{addressId}` | 登录用户（本人） |
| [设为默认地址](#设为默认地址) | PUT | `/api/v1/app/addresses/{addressId}/default` | 登录用户（本人） |
| [购物车分页](#购物车分页) | GET | `/api/v1/app/cart-items` | 登录用户（本人） |
| [加入购物车](#加入购物车) | POST | `/api/v1/app/cart-items` | 登录用户（本人） |
| [修改购物车数量](#修改购物车数量) | PUT | `/api/v1/app/cart-items/{cartItemId}` | 登录用户（本人） |
| [删除购物车条目](#删除购物车条目) | DELETE | `/api/v1/app/cart-items/{cartItemId}` | 登录用户（本人） |
| [批量删除购物车条目](#批量删除购物车条目) | POST | `/api/v1/app/cart-items/batch-delete` | 登录用户（本人） |

## 本人地址

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/addresses`
- **Method 请求类型** `GET`
- **接口描述** 返回本人全部收货地址，默认地址优先。
- **访问权限** 登录用户（本人）

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |

### 3. 返回参数

成功响应 `Result<List<AddressVO>>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AddressVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AddressVO.java) 数组 | 是 | 否 | 收货地址列表 |
| `data[].id` | `string` | 是 | 否 | 地址 ID |
| `data[].recipient` | `string` | 是 | 否 | 收货人，最多 50 个字符 |
| `data[].phone` | `string` | 是 | 否 | 收货联系电话，最多 20 个字符 |
| `data[].province` | `string` | 是 | 否 | 省、自治区或直辖市，最多 50 个字符 |
| `data[].city` | `string` | 是 | 否 | 城市，最多 50 个字符 |
| `data[].district` | `string` | 是 | 否 | 区或县，最多 50 个字符 |
| `data[].detail` | `string` | 是 | 否 | 街道、门牌等详细地址，最多 255 个字符 |
| `data[].isDefault` | `boolean` | 是 | 否 | 是否为默认地址 |

## 新增地址

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/addresses`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 新增本人收货地址。首个地址自动设为默认，切换默认地址时同时取消旧默认。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`AddressSaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AddressSaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `recipient` | Body | `string` | 是 | 收货人，最多 50 个字符 |
| `phone` | Body | `string` | 是 | 收货联系电话，最多 20 个字符 |
| `province` | Body | `string` | 是 | 省、自治区或直辖市，最多 50 个字符 |
| `city` | Body | `string` | 是 | 城市，最多 50 个字符 |
| `district` | Body | `string` | 是 | 区或县，最多 50 个字符 |
| `detail` | Body | `string` | 是 | 街道、门牌等详细地址，最多 255 个字符 |
| `isDefault` | Body | `boolean` | 否 | 是否为默认地址 |

请求体示例

```json
{
  "recipient": "李文",
  "phone": "13800000000",
  "province": "江西省",
  "city": "景德镇市",
  "district": "珠山区",
  "detail": "示例路 8 号",
  "isDefault": true
}
```

### 3. 返回参数

成功响应 `Result<AddressVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AddressVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AddressVO.java) | 是 | 否 | 收货地址 |
| `data.id` | `string` | 是 | 否 | 地址 ID |
| `data.recipient` | `string` | 是 | 否 | 收货人，最多 50 个字符 |
| `data.phone` | `string` | 是 | 否 | 收货联系电话，最多 20 个字符 |
| `data.province` | `string` | 是 | 否 | 省、自治区或直辖市，最多 50 个字符 |
| `data.city` | `string` | 是 | 否 | 城市，最多 50 个字符 |
| `data.district` | `string` | 是 | 否 | 区或县，最多 50 个字符 |
| `data.detail` | `string` | 是 | 否 | 街道、门牌等详细地址，最多 255 个字符 |
| `data.isDefault` | `boolean` | 是 | 否 | 是否为默认地址 |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": {
    "id": "301",
    "recipient": "李文",
    "phone": "13800000000",
    "province": "江西省",
    "city": "景德镇市",
    "district": "珠山区",
    "detail": "示例路 8 号",
    "isDefault": true
  }
}
```

## 地址详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/addresses/{addressId}`
- **Method 请求类型** `GET`
- **接口描述** 读取本人指定的收货地址。
- **访问权限** 登录用户（本人）

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `addressId` | Path | `string` | 是 | 本人收货地址 ID |

### 3. 返回参数

成功响应 `Result<AddressVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AddressVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AddressVO.java) | 是 | 否 | 收货地址 |
| `data.id` | `string` | 是 | 否 | 地址 ID |
| `data.recipient` | `string` | 是 | 否 | 收货人，最多 50 个字符 |
| `data.phone` | `string` | 是 | 否 | 收货联系电话，最多 20 个字符 |
| `data.province` | `string` | 是 | 否 | 省、自治区或直辖市，最多 50 个字符 |
| `data.city` | `string` | 是 | 否 | 城市，最多 50 个字符 |
| `data.district` | `string` | 是 | 否 | 区或县，最多 50 个字符 |
| `data.detail` | `string` | 是 | 否 | 街道、门牌等详细地址，最多 255 个字符 |
| `data.isDefault` | `boolean` | 是 | 否 | 是否为默认地址 |

## 修改地址

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/addresses/{addressId}`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 更新本人收货地址。默认地址变更与其他地址状态在同一事务完成。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`AddressSaveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AddressSaveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `addressId` | Path | `string` | 是 | 本人收货地址 ID |
| `recipient` | Body | `string` | 是 | 收货人，最多 50 个字符 |
| `phone` | Body | `string` | 是 | 收货联系电话，最多 20 个字符 |
| `province` | Body | `string` | 是 | 省、自治区或直辖市，最多 50 个字符 |
| `city` | Body | `string` | 是 | 城市，最多 50 个字符 |
| `district` | Body | `string` | 是 | 区或县，最多 50 个字符 |
| `detail` | Body | `string` | 是 | 街道、门牌等详细地址，最多 255 个字符 |
| `isDefault` | Body | `boolean` | 否 | 是否为默认地址 |

请求体示例

```json
{
  "recipient": "李文",
  "phone": "13800000000",
  "province": "江西省",
  "city": "景德镇市",
  "district": "珠山区",
  "detail": "示例路 8 号",
  "isDefault": true
}
```

### 3. 返回参数

成功响应 `Result<AddressVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AddressVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AddressVO.java) | 是 | 否 | 收货地址 |
| `data.id` | `string` | 是 | 否 | 地址 ID |
| `data.recipient` | `string` | 是 | 否 | 收货人，最多 50 个字符 |
| `data.phone` | `string` | 是 | 否 | 收货联系电话，最多 20 个字符 |
| `data.province` | `string` | 是 | 否 | 省、自治区或直辖市，最多 50 个字符 |
| `data.city` | `string` | 是 | 否 | 城市，最多 50 个字符 |
| `data.district` | `string` | 是 | 否 | 区或县，最多 50 个字符 |
| `data.detail` | `string` | 是 | 否 | 街道、门牌等详细地址，最多 255 个字符 |
| `data.isDefault` | `boolean` | 是 | 否 | 是否为默认地址 |

## 删除地址

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/addresses/{addressId}`
- **Method 请求类型** `DELETE`
- **接口描述** 删除本人的地址，历史订单保留成交时的收货快照。
- **访问权限** 登录用户（本人）

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `addressId` | Path | `string` | 是 | 本人收货地址 ID |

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

## 设为默认地址

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/addresses/{addressId}/default`
- **Method 请求类型** `PUT`
- **接口描述** 把该地址设为本人唯一默认地址，重复设置返回当前结果。
- **访问权限** 登录用户（本人）

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `addressId` | Path | `string` | 是 | 本人收货地址 ID |

### 3. 返回参数

成功响应 `Result<AddressVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AddressVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AddressVO.java) | 是 | 否 | 收货地址 |
| `data.id` | `string` | 是 | 否 | 地址 ID |
| `data.recipient` | `string` | 是 | 否 | 收货人，最多 50 个字符 |
| `data.phone` | `string` | 是 | 否 | 收货联系电话，最多 20 个字符 |
| `data.province` | `string` | 是 | 否 | 省、自治区或直辖市，最多 50 个字符 |
| `data.city` | `string` | 是 | 否 | 城市，最多 50 个字符 |
| `data.district` | `string` | 是 | 否 | 区或县，最多 50 个字符 |
| `data.detail` | `string` | 是 | 否 | 街道、门牌等详细地址，最多 255 个字符 |
| `data.isDefault` | `boolean` | 是 | 否 | 是否为默认地址 |

## 购物车分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/cart-items`
- **Method 请求类型** `GET`
- **接口描述** 分页查看本人购物车，返回商品当前价格、数量及可购买状态。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`PageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/PageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`CartItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CartItemVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`CartItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CartItemVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 购物车条目 ID |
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
| `data.records[].quantity` | `integer` | 是 | 否 | 购买数量，≥ 1 |
| `data.records[].available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 加入购物车

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/cart-items`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 将可售商品加入本人购物车，相同商品累加数量并校验库存。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`CartItemAddDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/CartItemAddDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `productId` | Body | `string` | 是 | 商品 ID |
| `quantity` | Body | `integer` | 是 | 购买数量，≥ 1 |

请求体示例

```json
{
  "productId": "81",
  "quantity": 2
}
```

### 3. 返回参数

成功响应 `Result<CartItemVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`CartItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CartItemVO.java) | 是 | 否 | 购物车条目 |
| `data.id` | `string` | 是 | 否 | 购物车条目 ID |
| `data.product` | [`ProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductVO.java) | 是 | 否 | 商品信息 |
| `data.product.id` | `string` | 是 | 否 | 商品 ID |
| `data.product.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.product.categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.product.title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.product.subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.product.price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.product.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.product.images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.product.description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.product.stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.product.status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.product.auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.product.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.product.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.product.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.quantity` | `integer` | 是 | 否 | 购买数量，≥ 1 |
| `data.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 修改购物车数量

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/cart-items/{cartItemId}`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 将本人购物车条目的数量改为指定值，数量至少为 1 且不能超过库存。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`CartQuantityDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/CartQuantityDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `cartItemId` | Path | `string` | 是 | 购物车条目 ID |
| `quantity` | Body | `integer` | 是 | 购买数量，≥ 1 |

请求体示例

```json
{
  "quantity": 1
}
```

### 3. 返回参数

成功响应 `Result<CartItemVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`CartItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CartItemVO.java) | 是 | 否 | 购物车条目 |
| `data.id` | `string` | 是 | 否 | 购物车条目 ID |
| `data.product` | [`ProductVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/ProductVO.java) | 是 | 否 | 商品信息 |
| `data.product.id` | `string` | 是 | 否 | 商品 ID |
| `data.product.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.product.categoryId` | `string` | 是 | 否 | 商品分类 ID |
| `data.product.title` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.product.subtitle` | `string` | 否 | 是 | 商品副标题，最多 255 个字符 |
| `data.product.price` | `string` | 是 | 否 | 商品单价，须大于 0，元，整数部分最多 10 位，保留两位小数 |
| `data.product.coverUrl` | `string` | 否 | 是 | 封面地址，最多 512 个字符 |
| `data.product.images` | `string[]` | 否 | 是 | 有序商品图片地址列表，最多 10 项，每项最多 512 个字符 |
| `data.product.description` | `string` | 否 | 是 | 商品详情富文本 |
| `data.product.stock` | `integer` | 是 | 否 | 当前可售库存，≥ 0 |
| `data.product.status` | `integer` | 是 | 否 | 销售状态，0 下架，1 上架 |
| `data.product.auditStatus` | `integer` | 是 | 否 | 商品审核状态，0 待审，1 通过，2 拒绝 |
| `data.product.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.product.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.product.updatedAt` | `string (date-time)` | 是 | 否 | 最近更新时间，ISO 8601，含时区偏移 |
| `data.quantity` | `integer` | 是 | 否 | 购买数量，≥ 1 |
| `data.available` | `boolean` | 是 | 否 | 当前是否可购买 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 删除购物车条目

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/cart-items/{cartItemId}`
- **Method 请求类型** `DELETE`
- **接口描述** 删除本人的单个购物车条目。
- **访问权限** 登录用户（本人）

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `cartItemId` | Path | `string` | 是 | 购物车条目 ID |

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

## 批量删除购物车条目

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/cart-items/batch-delete`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 按条目 ID 批量删除，任一条目不属于本人则整批拒绝。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`CartBatchDeleteDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/CartBatchDeleteDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `cartItemIds` | Body | `string[]` | 是 | 所选购物车条目 ID 列表，去重且全部归本人，1 至 100 项 |

请求体示例

```json
{
  "cartItemIds": [
    "101",
    "102"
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
