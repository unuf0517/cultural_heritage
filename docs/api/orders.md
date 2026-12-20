# 结算、订单与售后

[接口目录与通用约定](README.md) · [OpenAPI](openapi.yaml)

结算时先预览，再把预览合计作为 expectedTotal 提交。服务端重算并按商家拆单，单笔订单只对应一家商家。支付和退款按模拟整单流程设计。

| 基础状态 status | 可执行的主要操作 |
| --- | --- |
| 0 待支付 | 支付、取消 |
| 1 已支付 | 发货、退款后取消 |
| 2 已发货 | 确认收货 |
| 3 已完成 | 评价、申请售后 |
| 4 已关闭 | 查看 |

列表的 status 参数按 displayStatus 过滤。展示时优先取最近一次售后状态（退款 5、6、7，换货 8、9、10，依次为申请、通过、拒绝）。无售后且全部明细已评价时显示 11，其他情况取订单基础状态。服务端按真实订单和售后状态决定可执行的操作。

| 接口 | Method | Path | 访问范围 |
| --- | --- | --- | --- |
| [结算预览](#结算预览) | POST | `/api/v1/app/orders/preview` | 登录用户（本人） |
| [创建订单并按商家拆单](#创建订单并按商家拆单) | POST | `/api/v1/app/orders` | 登录用户（本人） |
| [我的订单分页](#我的订单分页) | GET | `/api/v1/app/orders` | 登录用户（本人） |
| [本人订单详情](#本人订单详情) | GET | `/api/v1/app/orders/{orderId}` | 登录用户（本人） |
| [模拟支付](#模拟支付) | POST | `/api/v1/app/orders/{orderId}/pay` | 登录用户（本人） |
| [取消订单](#取消订单) | POST | `/api/v1/app/orders/{orderId}/cancel` | 登录用户（本人） |
| [确认收货](#确认收货) | POST | `/api/v1/app/orders/{orderId}/confirm` | 登录用户（本人） |
| [整单售后申请](#整单售后申请) | POST | `/api/v1/app/orders/{orderId}/after-sales` | 登录用户（本人） |
| [本人售后历史](#本人售后历史) | GET | `/api/v1/app/orders/{orderId}/after-sales` | 登录用户（本人） |
| [后台订单分页](#后台订单分页) | GET | `/api/v1/admin/orders` | 管理员 |
| [商家订单分页](#商家订单分页) | GET | `/api/v1/merchant/orders` | 商家 |
| [后台订单详情](#后台订单详情) | GET | `/api/v1/admin/orders/{orderId}` | 管理员 |
| [商家订单详情](#商家订单详情) | GET | `/api/v1/merchant/orders/{orderId}` | 商家 |
| [发货](#发货) | POST | `/api/v1/admin/orders/{orderId}/ship` | 管理员 |
| [商家发货](#商家发货) | POST | `/api/v1/merchant/orders/{orderId}/ship` | 商家 |
| [后台售后历史](#后台售后历史) | GET | `/api/v1/admin/orders/{orderId}/after-sales` | 管理员 |
| [商家售后历史](#商家售后历史) | GET | `/api/v1/merchant/orders/{orderId}/after-sales` | 商家 |
| [售后审核](#售后审核) | PUT | `/api/v1/admin/after-sales/{afterSaleId}/review` | 管理员 |
| [商家售后审核](#商家售后审核) | PUT | `/api/v1/merchant/after-sales/{afterSaleId}/review` | 商家 |
| [售后办结](#售后办结) | POST | `/api/v1/admin/after-sales/{afterSaleId}/resolve` | 管理员 |
| [商家售后办结](#商家售后办结) | POST | `/api/v1/merchant/after-sales/{afterSaleId}/resolve` | 商家 |

## 结算预览

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/orders/preview`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 核对本人地址、购物车条目和可售库存，按商家分组计算小计与合计，预览不扣库存。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`CheckoutPreviewDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/CheckoutPreviewDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `cartItemIds` | Body | `string[]` | 是 | 所选购物车条目 ID 列表，去重且全部归本人，1 至 100 项 |
| `addressId` | Body | `string` | 是 | 本人收货地址 ID |

请求体示例

```json
{
  "cartItemIds": [
    "101",
    "102"
  ],
  "addressId": "301"
}
```

### 3. 返回参数

成功响应 `Result<CheckoutPreviewVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`CheckoutPreviewVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CheckoutPreviewVO.java) | 是 | 否 | 结算预览结果 |
| `data.groups` | [`CheckoutGroupVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CheckoutGroupVO.java) 数组 | 是 | 否 | 按商家拆分的结算分组 |
| `data.groups[].merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.groups[].items` | [`CheckoutItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/CheckoutItemVO.java) 数组 | 是 | 否 | 商品明细 |
| `data.groups[].items[].productId` | `string` | 是 | 否 | 商品 ID |
| `data.groups[].items[].productTitle` | `string` | 是 | 否 | 商品名称，最多 200 个字符 |
| `data.groups[].items[].unitPrice` | `string` | 是 | 否 | 当前商品单价，元，整数部分最多 10 位，保留两位小数 |
| `data.groups[].items[].quantity` | `integer` | 是 | 否 | 购买数量，≥ 1 |
| `data.groups[].items[].subtotal` | `string` | 是 | 否 | 明细小计，单价乘数量，元，保留两位小数 |
| `data.groups[].totalAmount` | `string` | 是 | 否 | 本商家商品合计，元，保留两位小数 |
| `data.totalAmount` | `string` | 是 | 否 | 商品合计金额，元，保留两位小数 |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": {
    "groups": [
      {
        "merchantId": "19",
        "items": [
          {
            "productId": "81",
            "productTitle": "手绘青花茶杯",
            "unitPrice": "69.00",
            "quantity": 2,
            "subtotal": "138.00"
          }
        ],
        "totalAmount": "138.00"
      },
      {
        "merchantId": "23",
        "items": [
          {
            "productId": "93",
            "productTitle": "竹编杯垫套装",
            "unitPrice": "60.00",
            "quantity": 1,
            "subtotal": "60.00"
          }
        ],
        "totalAmount": "60.00"
      }
    ],
    "totalAmount": "198.00"
  }
}
```

## 创建订单并按商家拆单

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/orders`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 重新计价并核对预览合计，按商家分别建单。锁定库存、扣减、保存商品和地址快照、清理所选条目在同一事务完成。价格或库存变化返回 409。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`OrderCreateDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/OrderCreateDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `cartItemIds` | Body | `string[]` | 是 | 所选购物车条目 ID 列表，去重且全部归本人，1 至 100 项 |
| `addressId` | Body | `string` | 是 | 本人收货地址 ID |
| `expectedTotal` | Body | `string` | 是 | 预览时的合计金额，仅用于比价，服务端重新计价，元，保留两位小数 |
| `remark` | Body | `string` | 否 | 买家备注，最多 500 个字符 |

请求体示例

```json
{
  "cartItemIds": [
    "101",
    "102"
  ],
  "addressId": "301",
  "expectedTotal": "198.00",
  "remark": "请加固包装"
}
```

### 3. 返回参数

成功响应 `Result<List<OrderVO>>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`OrderVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderVO.java) 数组 | 是 | 否 | 订单摘要列表 |
| `data[].id` | `string` | 是 | 否 | 订单 ID |
| `data[].orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data[].buyerId` | `string` | 是 | 否 | 买家账号 ID |
| `data[].merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data[].status` | `integer` | 是 | 否 | 订单基础状态，0 待支付，1 已支付，2 已发货，3 已完成，4 已关闭 |
| `data[].displayStatus` | `integer` | 是 | 否 | 展示状态，0 至 4 为基础状态，5 至 7 为退款申请、通过、拒绝，8 至 10 为换货申请、通过、拒绝，11 已评价 |
| `data[].totalAmount` | `string` | 是 | 否 | 商品合计金额，元，保留两位小数 |
| `data[].paidAmount` | `string` | 是 | 否 | 实际支付金额，元，保留两位小数 |
| `data[].refundedAmount` | `string` | 是 | 否 | 已退款金额，元，保留两位小数 |
| `data[].paidAt` | `string (date-time)` | 否 | 是 | 支付成功时间，ISO 8601，含时区偏移 |
| `data[].shippedAt` | `string (date-time)` | 否 | 是 | 发货时间，ISO 8601，含时区偏移 |
| `data[].completedAt` | `string (date-time)` | 否 | 是 | 订单完成时间，ISO 8601，含时区偏移 |
| `data[].closedAt` | `string (date-time)` | 否 | 是 | 订单关闭时间，ISO 8601，含时区偏移 |
| `data[].refundedAt` | `string (date-time)` | 否 | 是 | 整单退款完成时间，ISO 8601，含时区偏移 |
| `data[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data[].items` | [`OrderItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderItemVO.java) 数组 | 是 | 否 | 商品明细 |
| `data[].items[].id` | `string` | 是 | 否 | 订单明细 ID |
| `data[].items[].productId` | `string` | 是 | 否 | 商品 ID |
| `data[].items[].productTitle` | `string` | 是 | 否 | 成交时的商品名称，最多 200 个字符 |
| `data[].items[].productCover` | `string` | 否 | 是 | 成交时商品封面，最多 512 个字符 |
| `data[].items[].unitPrice` | `string` | 是 | 否 | 成交单价，元，整数部分最多 10 位，保留两位小数 |
| `data[].items[].quantity` | `integer` | 是 | 否 | 购买数量，≥ 1 |
| `data[].items[].subtotal` | `string` | 是 | 否 | 明细小计，单价乘数量，元，保留两位小数 |
| `data[].items[].reviewed` | `boolean` | 是 | 否 | 该明细是否已评价 |

## 我的订单分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/orders`
- **Method 请求类型** `GET`
- **接口描述** 按订单号与展示状态筛选本人订单，按下单时间倒序返回。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`OrderPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/OrderPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `orderNo` | Query | `string` | 否 | 业务订单号，精确匹配，最多 40 个字符 |
| `status` | Query | `integer` | 否 | 按 displayStatus 筛选，含基础状态、售后状态及已评价 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`OrderVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`OrderVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 订单 ID |
| `data.records[].orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data.records[].buyerId` | `string` | 是 | 否 | 买家账号 ID |
| `data.records[].merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.records[].status` | `integer` | 是 | 否 | 订单基础状态，0 待支付，1 已支付，2 已发货，3 已完成，4 已关闭 |
| `data.records[].displayStatus` | `integer` | 是 | 否 | 展示状态，0 至 4 为基础状态，5 至 7 为退款申请、通过、拒绝，8 至 10 为换货申请、通过、拒绝，11 已评价 |
| `data.records[].totalAmount` | `string` | 是 | 否 | 商品合计金额，元，保留两位小数 |
| `data.records[].paidAmount` | `string` | 是 | 否 | 实际支付金额，元，保留两位小数 |
| `data.records[].refundedAmount` | `string` | 是 | 否 | 已退款金额，元，保留两位小数 |
| `data.records[].paidAt` | `string (date-time)` | 否 | 是 | 支付成功时间，ISO 8601，含时区偏移 |
| `data.records[].shippedAt` | `string (date-time)` | 否 | 是 | 发货时间，ISO 8601，含时区偏移 |
| `data.records[].completedAt` | `string (date-time)` | 否 | 是 | 订单完成时间，ISO 8601，含时区偏移 |
| `data.records[].closedAt` | `string (date-time)` | 否 | 是 | 订单关闭时间，ISO 8601，含时区偏移 |
| `data.records[].refundedAt` | `string (date-time)` | 否 | 是 | 整单退款完成时间，ISO 8601，含时区偏移 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].items` | [`OrderItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderItemVO.java) 数组 | 是 | 否 | 商品明细 |
| `data.records[].items[].id` | `string` | 是 | 否 | 订单明细 ID |
| `data.records[].items[].productId` | `string` | 是 | 否 | 商品 ID |
| `data.records[].items[].productTitle` | `string` | 是 | 否 | 成交时的商品名称，最多 200 个字符 |
| `data.records[].items[].productCover` | `string` | 否 | 是 | 成交时商品封面，最多 512 个字符 |
| `data.records[].items[].unitPrice` | `string` | 是 | 否 | 成交单价，元，整数部分最多 10 位，保留两位小数 |
| `data.records[].items[].quantity` | `integer` | 是 | 否 | 购买数量，≥ 1 |
| `data.records[].items[].subtotal` | `string` | 是 | 否 | 明细小计，单价乘数量，元，保留两位小数 |
| `data.records[].items[].reviewed` | `boolean` | 是 | 否 | 该明细是否已评价 |

## 本人订单详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/orders/{orderId}`
- **Method 请求类型** `GET`
- **接口描述** 返回本人订单的成交明细、收货快照、支付、物流和售后记录。
- **访问权限** 登录用户（本人）

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `orderId` | Path | `string` | 是 | 订单 ID |

### 3. 返回参数

成功响应 `Result<OrderDetailVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`OrderDetailVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderDetailVO.java) | 是 | 否 | 订单详情 |
| `data.id` | `string` | 是 | 否 | 订单 ID |
| `data.orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data.buyerId` | `string` | 是 | 否 | 买家账号 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.status` | `integer` | 是 | 否 | 订单基础状态，0 待支付，1 已支付，2 已发货，3 已完成，4 已关闭 |
| `data.displayStatus` | `integer` | 是 | 否 | 展示状态，0 至 4 为基础状态，5 至 7 为退款申请、通过、拒绝，8 至 10 为换货申请、通过、拒绝，11 已评价 |
| `data.totalAmount` | `string` | 是 | 否 | 商品合计金额，元，保留两位小数 |
| `data.paidAmount` | `string` | 是 | 否 | 实际支付金额，元，保留两位小数 |
| `data.refundedAmount` | `string` | 是 | 否 | 已退款金额，元，保留两位小数 |
| `data.paidAt` | `string (date-time)` | 否 | 是 | 支付成功时间，ISO 8601，含时区偏移 |
| `data.shippedAt` | `string (date-time)` | 否 | 是 | 发货时间，ISO 8601，含时区偏移 |
| `data.completedAt` | `string (date-time)` | 否 | 是 | 订单完成时间，ISO 8601，含时区偏移 |
| `data.closedAt` | `string (date-time)` | 否 | 是 | 订单关闭时间，ISO 8601，含时区偏移 |
| `data.refundedAt` | `string (date-time)` | 否 | 是 | 整单退款完成时间，ISO 8601，含时区偏移 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.items` | [`OrderItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderItemVO.java) 数组 | 是 | 否 | 商品明细 |
| `data.items[].id` | `string` | 是 | 否 | 订单明细 ID |
| `data.items[].productId` | `string` | 是 | 否 | 商品 ID |
| `data.items[].productTitle` | `string` | 是 | 否 | 成交时的商品名称，最多 200 个字符 |
| `data.items[].productCover` | `string` | 否 | 是 | 成交时商品封面，最多 512 个字符 |
| `data.items[].unitPrice` | `string` | 是 | 否 | 成交单价，元，整数部分最多 10 位，保留两位小数 |
| `data.items[].quantity` | `integer` | 是 | 否 | 购买数量，≥ 1 |
| `data.items[].subtotal` | `string` | 是 | 否 | 明细小计，单价乘数量，元，保留两位小数 |
| `data.items[].reviewed` | `boolean` | 是 | 否 | 该明细是否已评价 |
| `data.recipient` | `string` | 是 | 否 | 收货人，最多 50 个字符 |
| `data.recipientPhone` | `string` | 是 | 否 | 下单时的收货电话，最多 20 个字符 |
| `data.recipientAddress` | `string` | 是 | 否 | 下单时保存的完整收货地址，最多 512 个字符 |
| `data.remark` | `string` | 否 | 是 | 买家备注，最多 500 个字符 |
| `data.logisticsNo` | `string` | 否 | 是 | 发货物流单号，最多 100 个字符 |
| `data.paymentMethod` | `string` | 否 | 是 | 支付方式，最多 32 个字符 |
| `data.afterSales` | [`AfterSaleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AfterSaleVO.java) 数组 | 是 | 否 | 售后历史 |
| `data.afterSales[].id` | `string` | 是 | 否 | 售后申请 ID |
| `data.afterSales[].orderId` | `string` | 是 | 否 | 订单 ID |
| `data.afterSales[].serviceType` | `integer` | 是 | 否 | 售后类型，1 退款，2 换货 |
| `data.afterSales[].reason` | `string` | 是 | 否 | 售后申请说明，最多 1000 个字符 |
| `data.afterSales[].evidenceUrls` | `string[]` | 是 | 否 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |
| `data.afterSales[].reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.afterSales[].reviewerId` | `string` | 否 | 是 | 审核人账号 ID |
| `data.afterSales[].reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.afterSales[].rejectReason` | `string` | 条件必填 | 是 | reviewStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
| `data.afterSales[].rejectEvidenceUrls` | `string[]` | 否 | 是 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |
| `data.afterSales[].exchangeLogisticsNo` | `string` | 否 | 是 | 换货补发后返回物流单号，最多 100 个字符 |
| `data.afterSales[].resolvedAt` | `string (date-time)` | 否 | 是 | 退款或换货办结时间，ISO 8601，含时区偏移 |
| `data.afterSales[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 模拟支付

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/orders/{orderId}/pay`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 模拟支付本人待支付订单，金额由服务端根据订单确定。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`OrderPaymentDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/OrderPaymentDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `orderId` | Path | `string` | 是 | 订单 ID |
| `paymentMethod` | Body | `string` | 是 | 支付方式，仅支持 mock |

请求体示例

```json
{
  "paymentMethod": "mock"
}
```

### 3. 返回参数

成功响应 `Result<OrderDetailVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`OrderDetailVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderDetailVO.java) | 是 | 否 | 订单详情 |
| `data.id` | `string` | 是 | 否 | 订单 ID |
| `data.orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data.buyerId` | `string` | 是 | 否 | 买家账号 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.status` | `integer` | 是 | 否 | 订单基础状态，0 待支付，1 已支付，2 已发货，3 已完成，4 已关闭 |
| `data.displayStatus` | `integer` | 是 | 否 | 展示状态，0 至 4 为基础状态，5 至 7 为退款申请、通过、拒绝，8 至 10 为换货申请、通过、拒绝，11 已评价 |
| `data.totalAmount` | `string` | 是 | 否 | 商品合计金额，元，保留两位小数 |
| `data.paidAmount` | `string` | 是 | 否 | 实际支付金额，元，保留两位小数 |
| `data.refundedAmount` | `string` | 是 | 否 | 已退款金额，元，保留两位小数 |
| `data.paidAt` | `string (date-time)` | 否 | 是 | 支付成功时间，ISO 8601，含时区偏移 |
| `data.shippedAt` | `string (date-time)` | 否 | 是 | 发货时间，ISO 8601，含时区偏移 |
| `data.completedAt` | `string (date-time)` | 否 | 是 | 订单完成时间，ISO 8601，含时区偏移 |
| `data.closedAt` | `string (date-time)` | 否 | 是 | 订单关闭时间，ISO 8601，含时区偏移 |
| `data.refundedAt` | `string (date-time)` | 否 | 是 | 整单退款完成时间，ISO 8601，含时区偏移 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.items` | [`OrderItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderItemVO.java) 数组 | 是 | 否 | 商品明细 |
| `data.items[].id` | `string` | 是 | 否 | 订单明细 ID |
| `data.items[].productId` | `string` | 是 | 否 | 商品 ID |
| `data.items[].productTitle` | `string` | 是 | 否 | 成交时的商品名称，最多 200 个字符 |
| `data.items[].productCover` | `string` | 否 | 是 | 成交时商品封面，最多 512 个字符 |
| `data.items[].unitPrice` | `string` | 是 | 否 | 成交单价，元，整数部分最多 10 位，保留两位小数 |
| `data.items[].quantity` | `integer` | 是 | 否 | 购买数量，≥ 1 |
| `data.items[].subtotal` | `string` | 是 | 否 | 明细小计，单价乘数量，元，保留两位小数 |
| `data.items[].reviewed` | `boolean` | 是 | 否 | 该明细是否已评价 |
| `data.recipient` | `string` | 是 | 否 | 收货人，最多 50 个字符 |
| `data.recipientPhone` | `string` | 是 | 否 | 下单时的收货电话，最多 20 个字符 |
| `data.recipientAddress` | `string` | 是 | 否 | 下单时保存的完整收货地址，最多 512 个字符 |
| `data.remark` | `string` | 否 | 是 | 买家备注，最多 500 个字符 |
| `data.logisticsNo` | `string` | 否 | 是 | 发货物流单号，最多 100 个字符 |
| `data.paymentMethod` | `string` | 否 | 是 | 支付方式，最多 32 个字符 |
| `data.afterSales` | [`AfterSaleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AfterSaleVO.java) 数组 | 是 | 否 | 售后历史 |
| `data.afterSales[].id` | `string` | 是 | 否 | 售后申请 ID |
| `data.afterSales[].orderId` | `string` | 是 | 否 | 订单 ID |
| `data.afterSales[].serviceType` | `integer` | 是 | 否 | 售后类型，1 退款，2 换货 |
| `data.afterSales[].reason` | `string` | 是 | 否 | 售后申请说明，最多 1000 个字符 |
| `data.afterSales[].evidenceUrls` | `string[]` | 是 | 否 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |
| `data.afterSales[].reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.afterSales[].reviewerId` | `string` | 否 | 是 | 审核人账号 ID |
| `data.afterSales[].reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.afterSales[].rejectReason` | `string` | 条件必填 | 是 | reviewStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
| `data.afterSales[].rejectEvidenceUrls` | `string[]` | 否 | 是 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |
| `data.afterSales[].exchangeLogisticsNo` | `string` | 否 | 是 | 换货补发后返回物流单号，最多 100 个字符 |
| `data.afterSales[].resolvedAt` | `string (date-time)` | 否 | 是 | 退款或换货办结时间，ISO 8601，含时区偏移 |
| `data.afterSales[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 取消订单

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/orders/{orderId}/cancel`
- **Method 请求类型** `POST`
- **接口描述** 关闭本人待支付或已支付未发货订单。已支付订单先全额退款，库存只回补一次。
- **访问权限** 登录用户（本人）

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `orderId` | Path | `string` | 是 | 订单 ID |

### 3. 返回参数

成功响应 `Result<OrderDetailVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`OrderDetailVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderDetailVO.java) | 是 | 否 | 订单详情 |
| `data.id` | `string` | 是 | 否 | 订单 ID |
| `data.orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data.buyerId` | `string` | 是 | 否 | 买家账号 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.status` | `integer` | 是 | 否 | 订单基础状态，0 待支付，1 已支付，2 已发货，3 已完成，4 已关闭 |
| `data.displayStatus` | `integer` | 是 | 否 | 展示状态，0 至 4 为基础状态，5 至 7 为退款申请、通过、拒绝，8 至 10 为换货申请、通过、拒绝，11 已评价 |
| `data.totalAmount` | `string` | 是 | 否 | 商品合计金额，元，保留两位小数 |
| `data.paidAmount` | `string` | 是 | 否 | 实际支付金额，元，保留两位小数 |
| `data.refundedAmount` | `string` | 是 | 否 | 已退款金额，元，保留两位小数 |
| `data.paidAt` | `string (date-time)` | 否 | 是 | 支付成功时间，ISO 8601，含时区偏移 |
| `data.shippedAt` | `string (date-time)` | 否 | 是 | 发货时间，ISO 8601，含时区偏移 |
| `data.completedAt` | `string (date-time)` | 否 | 是 | 订单完成时间，ISO 8601，含时区偏移 |
| `data.closedAt` | `string (date-time)` | 否 | 是 | 订单关闭时间，ISO 8601，含时区偏移 |
| `data.refundedAt` | `string (date-time)` | 否 | 是 | 整单退款完成时间，ISO 8601，含时区偏移 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.items` | [`OrderItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderItemVO.java) 数组 | 是 | 否 | 商品明细 |
| `data.items[].id` | `string` | 是 | 否 | 订单明细 ID |
| `data.items[].productId` | `string` | 是 | 否 | 商品 ID |
| `data.items[].productTitle` | `string` | 是 | 否 | 成交时的商品名称，最多 200 个字符 |
| `data.items[].productCover` | `string` | 否 | 是 | 成交时商品封面，最多 512 个字符 |
| `data.items[].unitPrice` | `string` | 是 | 否 | 成交单价，元，整数部分最多 10 位，保留两位小数 |
| `data.items[].quantity` | `integer` | 是 | 否 | 购买数量，≥ 1 |
| `data.items[].subtotal` | `string` | 是 | 否 | 明细小计，单价乘数量，元，保留两位小数 |
| `data.items[].reviewed` | `boolean` | 是 | 否 | 该明细是否已评价 |
| `data.recipient` | `string` | 是 | 否 | 收货人，最多 50 个字符 |
| `data.recipientPhone` | `string` | 是 | 否 | 下单时的收货电话，最多 20 个字符 |
| `data.recipientAddress` | `string` | 是 | 否 | 下单时保存的完整收货地址，最多 512 个字符 |
| `data.remark` | `string` | 否 | 是 | 买家备注，最多 500 个字符 |
| `data.logisticsNo` | `string` | 否 | 是 | 发货物流单号，最多 100 个字符 |
| `data.paymentMethod` | `string` | 否 | 是 | 支付方式，最多 32 个字符 |
| `data.afterSales` | [`AfterSaleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AfterSaleVO.java) 数组 | 是 | 否 | 售后历史 |
| `data.afterSales[].id` | `string` | 是 | 否 | 售后申请 ID |
| `data.afterSales[].orderId` | `string` | 是 | 否 | 订单 ID |
| `data.afterSales[].serviceType` | `integer` | 是 | 否 | 售后类型，1 退款，2 换货 |
| `data.afterSales[].reason` | `string` | 是 | 否 | 售后申请说明，最多 1000 个字符 |
| `data.afterSales[].evidenceUrls` | `string[]` | 是 | 否 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |
| `data.afterSales[].reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.afterSales[].reviewerId` | `string` | 否 | 是 | 审核人账号 ID |
| `data.afterSales[].reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.afterSales[].rejectReason` | `string` | 条件必填 | 是 | reviewStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
| `data.afterSales[].rejectEvidenceUrls` | `string[]` | 否 | 是 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |
| `data.afterSales[].exchangeLogisticsNo` | `string` | 否 | 是 | 换货补发后返回物流单号，最多 100 个字符 |
| `data.afterSales[].resolvedAt` | `string (date-time)` | 否 | 是 | 退款或换货办结时间，ISO 8601，含时区偏移 |
| `data.afterSales[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 确认收货

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/orders/{orderId}/confirm`
- **Method 请求类型** `POST`
- **接口描述** 买家确认已发货订单，记录完成时间。
- **访问权限** 登录用户（本人）

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `orderId` | Path | `string` | 是 | 订单 ID |

### 3. 返回参数

成功响应 `Result<OrderDetailVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`OrderDetailVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderDetailVO.java) | 是 | 否 | 订单详情 |
| `data.id` | `string` | 是 | 否 | 订单 ID |
| `data.orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data.buyerId` | `string` | 是 | 否 | 买家账号 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.status` | `integer` | 是 | 否 | 订单基础状态，0 待支付，1 已支付，2 已发货，3 已完成，4 已关闭 |
| `data.displayStatus` | `integer` | 是 | 否 | 展示状态，0 至 4 为基础状态，5 至 7 为退款申请、通过、拒绝，8 至 10 为换货申请、通过、拒绝，11 已评价 |
| `data.totalAmount` | `string` | 是 | 否 | 商品合计金额，元，保留两位小数 |
| `data.paidAmount` | `string` | 是 | 否 | 实际支付金额，元，保留两位小数 |
| `data.refundedAmount` | `string` | 是 | 否 | 已退款金额，元，保留两位小数 |
| `data.paidAt` | `string (date-time)` | 否 | 是 | 支付成功时间，ISO 8601，含时区偏移 |
| `data.shippedAt` | `string (date-time)` | 否 | 是 | 发货时间，ISO 8601，含时区偏移 |
| `data.completedAt` | `string (date-time)` | 否 | 是 | 订单完成时间，ISO 8601，含时区偏移 |
| `data.closedAt` | `string (date-time)` | 否 | 是 | 订单关闭时间，ISO 8601，含时区偏移 |
| `data.refundedAt` | `string (date-time)` | 否 | 是 | 整单退款完成时间，ISO 8601，含时区偏移 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.items` | [`OrderItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderItemVO.java) 数组 | 是 | 否 | 商品明细 |
| `data.items[].id` | `string` | 是 | 否 | 订单明细 ID |
| `data.items[].productId` | `string` | 是 | 否 | 商品 ID |
| `data.items[].productTitle` | `string` | 是 | 否 | 成交时的商品名称，最多 200 个字符 |
| `data.items[].productCover` | `string` | 否 | 是 | 成交时商品封面，最多 512 个字符 |
| `data.items[].unitPrice` | `string` | 是 | 否 | 成交单价，元，整数部分最多 10 位，保留两位小数 |
| `data.items[].quantity` | `integer` | 是 | 否 | 购买数量，≥ 1 |
| `data.items[].subtotal` | `string` | 是 | 否 | 明细小计，单价乘数量，元，保留两位小数 |
| `data.items[].reviewed` | `boolean` | 是 | 否 | 该明细是否已评价 |
| `data.recipient` | `string` | 是 | 否 | 收货人，最多 50 个字符 |
| `data.recipientPhone` | `string` | 是 | 否 | 下单时的收货电话，最多 20 个字符 |
| `data.recipientAddress` | `string` | 是 | 否 | 下单时保存的完整收货地址，最多 512 个字符 |
| `data.remark` | `string` | 否 | 是 | 买家备注，最多 500 个字符 |
| `data.logisticsNo` | `string` | 否 | 是 | 发货物流单号，最多 100 个字符 |
| `data.paymentMethod` | `string` | 否 | 是 | 支付方式，最多 32 个字符 |
| `data.afterSales` | [`AfterSaleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AfterSaleVO.java) 数组 | 是 | 否 | 售后历史 |
| `data.afterSales[].id` | `string` | 是 | 否 | 售后申请 ID |
| `data.afterSales[].orderId` | `string` | 是 | 否 | 订单 ID |
| `data.afterSales[].serviceType` | `integer` | 是 | 否 | 售后类型，1 退款，2 换货 |
| `data.afterSales[].reason` | `string` | 是 | 否 | 售后申请说明，最多 1000 个字符 |
| `data.afterSales[].evidenceUrls` | `string[]` | 是 | 否 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |
| `data.afterSales[].reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.afterSales[].reviewerId` | `string` | 否 | 是 | 审核人账号 ID |
| `data.afterSales[].reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.afterSales[].rejectReason` | `string` | 条件必填 | 是 | reviewStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
| `data.afterSales[].rejectEvidenceUrls` | `string[]` | 否 | 是 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |
| `data.afterSales[].exchangeLogisticsNo` | `string` | 否 | 是 | 换货补发后返回物流单号，最多 100 个字符 |
| `data.afterSales[].resolvedAt` | `string (date-time)` | 否 | 是 | 退款或换货办结时间，ISO 8601，含时区偏移 |
| `data.afterSales[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 整单售后申请

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/orders/{orderId}/after-sales`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 为本人已完成订单申请整单退款或换货。存在未办结申请或已全额退款时拒绝重复申请。
- **访问权限** 登录用户（本人）

### 2. 请求参数

请求模型 [`AfterSaleDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AfterSaleDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `orderId` | Path | `string` | 是 | 订单 ID |
| `serviceType` | Body | `integer` | 是 | 售后类型，1 退款，2 换货 |
| `reason` | Body | `string` | 是 | 售后申请说明，最多 1000 个字符 |
| `evidenceUrls` | Body | `string[]` | 是 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |

请求体示例

```json
{
  "serviceType": 2,
  "reason": "收到的杯子有缺口",
  "evidenceUrls": [
    "/api/v1/files/7202"
  ]
}
```

### 3. 返回参数

成功响应 `Result<AfterSaleVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AfterSaleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AfterSaleVO.java) | 是 | 否 | 售后记录 |
| `data.id` | `string` | 是 | 否 | 售后申请 ID |
| `data.orderId` | `string` | 是 | 否 | 订单 ID |
| `data.serviceType` | `integer` | 是 | 否 | 售后类型，1 退款，2 换货 |
| `data.reason` | `string` | 是 | 否 | 售后申请说明，最多 1000 个字符 |
| `data.evidenceUrls` | `string[]` | 是 | 否 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |
| `data.reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.reviewerId` | `string` | 否 | 是 | 审核人账号 ID |
| `data.reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.rejectReason` | `string` | 条件必填 | 是 | reviewStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
| `data.rejectEvidenceUrls` | `string[]` | 否 | 是 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |
| `data.exchangeLogisticsNo` | `string` | 否 | 是 | 换货补发后返回物流单号，最多 100 个字符 |
| `data.resolvedAt` | `string (date-time)` | 否 | 是 | 退款或换货办结时间，ISO 8601，含时区偏移 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 本人售后历史

### 1. 基本信息

- **Path 请求地址** `/api/v1/app/orders/{orderId}/after-sales`
- **Method 请求类型** `GET`
- **接口描述** 按申请时间倒序返回本人该订单的历次售后和处理进度。
- **访问权限** 登录用户（本人）

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `orderId` | Path | `string` | 是 | 订单 ID |

### 3. 返回参数

成功响应 `Result<List<AfterSaleVO>>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AfterSaleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AfterSaleVO.java) 数组 | 是 | 否 | 售后记录列表 |
| `data[].id` | `string` | 是 | 否 | 售后申请 ID |
| `data[].orderId` | `string` | 是 | 否 | 订单 ID |
| `data[].serviceType` | `integer` | 是 | 否 | 售后类型，1 退款，2 换货 |
| `data[].reason` | `string` | 是 | 否 | 售后申请说明，最多 1000 个字符 |
| `data[].evidenceUrls` | `string[]` | 是 | 否 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |
| `data[].reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data[].reviewerId` | `string` | 否 | 是 | 审核人账号 ID |
| `data[].reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data[].rejectReason` | `string` | 条件必填 | 是 | reviewStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
| `data[].rejectEvidenceUrls` | `string[]` | 否 | 是 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |
| `data[].exchangeLogisticsNo` | `string` | 否 | 是 | 换货补发后返回物流单号，最多 100 个字符 |
| `data[].resolvedAt` | `string (date-time)` | 否 | 是 | 退款或换货办结时间，ISO 8601，含时区偏移 |
| `data[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 后台订单分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/orders`
- **Method 请求类型** `GET`
- **接口描述** 按订单号及展示状态查询平台订单。
- **访问权限** 管理员，需 `order:manage`

### 2. 请求参数

请求模型 [`OrderPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/OrderPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `orderNo` | Query | `string` | 否 | 业务订单号，精确匹配，最多 40 个字符 |
| `status` | Query | `integer` | 否 | 按 displayStatus 筛选，含基础状态、售后状态及已评价 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`OrderVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`OrderVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 订单 ID |
| `data.records[].orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data.records[].buyerId` | `string` | 是 | 否 | 买家账号 ID |
| `data.records[].merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.records[].status` | `integer` | 是 | 否 | 订单基础状态，0 待支付，1 已支付，2 已发货，3 已完成，4 已关闭 |
| `data.records[].displayStatus` | `integer` | 是 | 否 | 展示状态，0 至 4 为基础状态，5 至 7 为退款申请、通过、拒绝，8 至 10 为换货申请、通过、拒绝，11 已评价 |
| `data.records[].totalAmount` | `string` | 是 | 否 | 商品合计金额，元，保留两位小数 |
| `data.records[].paidAmount` | `string` | 是 | 否 | 实际支付金额，元，保留两位小数 |
| `data.records[].refundedAmount` | `string` | 是 | 否 | 已退款金额，元，保留两位小数 |
| `data.records[].paidAt` | `string (date-time)` | 否 | 是 | 支付成功时间，ISO 8601，含时区偏移 |
| `data.records[].shippedAt` | `string (date-time)` | 否 | 是 | 发货时间，ISO 8601，含时区偏移 |
| `data.records[].completedAt` | `string (date-time)` | 否 | 是 | 订单完成时间，ISO 8601，含时区偏移 |
| `data.records[].closedAt` | `string (date-time)` | 否 | 是 | 订单关闭时间，ISO 8601，含时区偏移 |
| `data.records[].refundedAt` | `string (date-time)` | 否 | 是 | 整单退款完成时间，ISO 8601，含时区偏移 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].items` | [`OrderItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderItemVO.java) 数组 | 是 | 否 | 商品明细 |
| `data.records[].items[].id` | `string` | 是 | 否 | 订单明细 ID |
| `data.records[].items[].productId` | `string` | 是 | 否 | 商品 ID |
| `data.records[].items[].productTitle` | `string` | 是 | 否 | 成交时的商品名称，最多 200 个字符 |
| `data.records[].items[].productCover` | `string` | 否 | 是 | 成交时商品封面，最多 512 个字符 |
| `data.records[].items[].unitPrice` | `string` | 是 | 否 | 成交单价，元，整数部分最多 10 位，保留两位小数 |
| `data.records[].items[].quantity` | `integer` | 是 | 否 | 购买数量，≥ 1 |
| `data.records[].items[].subtotal` | `string` | 是 | 否 | 明细小计，单价乘数量，元，保留两位小数 |
| `data.records[].items[].reviewed` | `boolean` | 是 | 否 | 该明细是否已评价 |

## 商家订单分页

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/orders`
- **Method 请求类型** `GET`
- **接口描述** 按订单号及展示状态分页查看自家收到的订单。
- **访问权限** 商家，需 `order:manage`

### 2. 请求参数

请求模型 [`OrderPageQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/OrderPageQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `page` | Query | `integer` | 否 | 页码，从 1 开始，≥ 1，默认 1 |
| `pageSize` | Query | `integer` | 否 | 每页条数，1 至 100，默认 10 |
| `orderNo` | Query | `string` | 否 | 业务订单号，精确匹配，最多 40 个字符 |
| `status` | Query | `integer` | 否 | 按 displayStatus 筛选，含基础状态、售后状态及已评价 |

### 3. 返回参数

成功响应 `Result<PageResult>`，`records` 元素为 [`OrderVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderVO.java)。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | `PageResult` | 是 | 否 | 分页结果 |
| `data.total` | `integer (int64)` | 是 | 否 | 符合筛选和权限条件的记录总数 |
| `data.records` | [`OrderVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderVO.java) 数组 | 是 | 否 | 当前页记录，空页返回 [] |
| `data.records[].id` | `string` | 是 | 否 | 订单 ID |
| `data.records[].orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data.records[].buyerId` | `string` | 是 | 否 | 买家账号 ID |
| `data.records[].merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.records[].status` | `integer` | 是 | 否 | 订单基础状态，0 待支付，1 已支付，2 已发货，3 已完成，4 已关闭 |
| `data.records[].displayStatus` | `integer` | 是 | 否 | 展示状态，0 至 4 为基础状态，5 至 7 为退款申请、通过、拒绝，8 至 10 为换货申请、通过、拒绝，11 已评价 |
| `data.records[].totalAmount` | `string` | 是 | 否 | 商品合计金额，元，保留两位小数 |
| `data.records[].paidAmount` | `string` | 是 | 否 | 实际支付金额，元，保留两位小数 |
| `data.records[].refundedAmount` | `string` | 是 | 否 | 已退款金额，元，保留两位小数 |
| `data.records[].paidAt` | `string (date-time)` | 否 | 是 | 支付成功时间，ISO 8601，含时区偏移 |
| `data.records[].shippedAt` | `string (date-time)` | 否 | 是 | 发货时间，ISO 8601，含时区偏移 |
| `data.records[].completedAt` | `string (date-time)` | 否 | 是 | 订单完成时间，ISO 8601，含时区偏移 |
| `data.records[].closedAt` | `string (date-time)` | 否 | 是 | 订单关闭时间，ISO 8601，含时区偏移 |
| `data.records[].refundedAt` | `string (date-time)` | 否 | 是 | 整单退款完成时间，ISO 8601，含时区偏移 |
| `data.records[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.records[].items` | [`OrderItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderItemVO.java) 数组 | 是 | 否 | 商品明细 |
| `data.records[].items[].id` | `string` | 是 | 否 | 订单明细 ID |
| `data.records[].items[].productId` | `string` | 是 | 否 | 商品 ID |
| `data.records[].items[].productTitle` | `string` | 是 | 否 | 成交时的商品名称，最多 200 个字符 |
| `data.records[].items[].productCover` | `string` | 否 | 是 | 成交时商品封面，最多 512 个字符 |
| `data.records[].items[].unitPrice` | `string` | 是 | 否 | 成交单价，元，整数部分最多 10 位，保留两位小数 |
| `data.records[].items[].quantity` | `integer` | 是 | 否 | 购买数量，≥ 1 |
| `data.records[].items[].subtotal` | `string` | 是 | 否 | 明细小计，单价乘数量，元，保留两位小数 |
| `data.records[].items[].reviewed` | `boolean` | 是 | 否 | 该明细是否已评价 |

## 后台订单详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/orders/{orderId}`
- **Method 请求类型** `GET`
- **接口描述** 在授权范围内查看订单明细、收货资料、物流、付款和售后记录。
- **访问权限** 管理员，需 `order:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `orderId` | Path | `string` | 是 | 订单 ID |

### 3. 返回参数

成功响应 `Result<OrderDetailVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`OrderDetailVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderDetailVO.java) | 是 | 否 | 订单详情 |
| `data.id` | `string` | 是 | 否 | 订单 ID |
| `data.orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data.buyerId` | `string` | 是 | 否 | 买家账号 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.status` | `integer` | 是 | 否 | 订单基础状态，0 待支付，1 已支付，2 已发货，3 已完成，4 已关闭 |
| `data.displayStatus` | `integer` | 是 | 否 | 展示状态，0 至 4 为基础状态，5 至 7 为退款申请、通过、拒绝，8 至 10 为换货申请、通过、拒绝，11 已评价 |
| `data.totalAmount` | `string` | 是 | 否 | 商品合计金额，元，保留两位小数 |
| `data.paidAmount` | `string` | 是 | 否 | 实际支付金额，元，保留两位小数 |
| `data.refundedAmount` | `string` | 是 | 否 | 已退款金额，元，保留两位小数 |
| `data.paidAt` | `string (date-time)` | 否 | 是 | 支付成功时间，ISO 8601，含时区偏移 |
| `data.shippedAt` | `string (date-time)` | 否 | 是 | 发货时间，ISO 8601，含时区偏移 |
| `data.completedAt` | `string (date-time)` | 否 | 是 | 订单完成时间，ISO 8601，含时区偏移 |
| `data.closedAt` | `string (date-time)` | 否 | 是 | 订单关闭时间，ISO 8601，含时区偏移 |
| `data.refundedAt` | `string (date-time)` | 否 | 是 | 整单退款完成时间，ISO 8601，含时区偏移 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.items` | [`OrderItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderItemVO.java) 数组 | 是 | 否 | 商品明细 |
| `data.items[].id` | `string` | 是 | 否 | 订单明细 ID |
| `data.items[].productId` | `string` | 是 | 否 | 商品 ID |
| `data.items[].productTitle` | `string` | 是 | 否 | 成交时的商品名称，最多 200 个字符 |
| `data.items[].productCover` | `string` | 否 | 是 | 成交时商品封面，最多 512 个字符 |
| `data.items[].unitPrice` | `string` | 是 | 否 | 成交单价，元，整数部分最多 10 位，保留两位小数 |
| `data.items[].quantity` | `integer` | 是 | 否 | 购买数量，≥ 1 |
| `data.items[].subtotal` | `string` | 是 | 否 | 明细小计，单价乘数量，元，保留两位小数 |
| `data.items[].reviewed` | `boolean` | 是 | 否 | 该明细是否已评价 |
| `data.recipient` | `string` | 是 | 否 | 收货人，最多 50 个字符 |
| `data.recipientPhone` | `string` | 是 | 否 | 下单时的收货电话，最多 20 个字符 |
| `data.recipientAddress` | `string` | 是 | 否 | 下单时保存的完整收货地址，最多 512 个字符 |
| `data.remark` | `string` | 否 | 是 | 买家备注，最多 500 个字符 |
| `data.logisticsNo` | `string` | 否 | 是 | 发货物流单号，最多 100 个字符 |
| `data.paymentMethod` | `string` | 否 | 是 | 支付方式，最多 32 个字符 |
| `data.afterSales` | [`AfterSaleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AfterSaleVO.java) 数组 | 是 | 否 | 售后历史 |
| `data.afterSales[].id` | `string` | 是 | 否 | 售后申请 ID |
| `data.afterSales[].orderId` | `string` | 是 | 否 | 订单 ID |
| `data.afterSales[].serviceType` | `integer` | 是 | 否 | 售后类型，1 退款，2 换货 |
| `data.afterSales[].reason` | `string` | 是 | 否 | 售后申请说明，最多 1000 个字符 |
| `data.afterSales[].evidenceUrls` | `string[]` | 是 | 否 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |
| `data.afterSales[].reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.afterSales[].reviewerId` | `string` | 否 | 是 | 审核人账号 ID |
| `data.afterSales[].reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.afterSales[].rejectReason` | `string` | 条件必填 | 是 | reviewStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
| `data.afterSales[].rejectEvidenceUrls` | `string[]` | 否 | 是 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |
| `data.afterSales[].exchangeLogisticsNo` | `string` | 否 | 是 | 换货补发后返回物流单号，最多 100 个字符 |
| `data.afterSales[].resolvedAt` | `string (date-time)` | 否 | 是 | 退款或换货办结时间，ISO 8601，含时区偏移 |
| `data.afterSales[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 商家订单详情

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/orders/{orderId}`
- **Method 请求类型** `GET`
- **接口描述** 在授权范围内查看订单明细、收货资料、物流、付款和售后记录。 所关联订单必须归当前商家。
- **访问权限** 商家，需 `order:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `orderId` | Path | `string` | 是 | 订单 ID |

### 3. 返回参数

成功响应 `Result<OrderDetailVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`OrderDetailVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderDetailVO.java) | 是 | 否 | 订单详情 |
| `data.id` | `string` | 是 | 否 | 订单 ID |
| `data.orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data.buyerId` | `string` | 是 | 否 | 买家账号 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.status` | `integer` | 是 | 否 | 订单基础状态，0 待支付，1 已支付，2 已发货，3 已完成，4 已关闭 |
| `data.displayStatus` | `integer` | 是 | 否 | 展示状态，0 至 4 为基础状态，5 至 7 为退款申请、通过、拒绝，8 至 10 为换货申请、通过、拒绝，11 已评价 |
| `data.totalAmount` | `string` | 是 | 否 | 商品合计金额，元，保留两位小数 |
| `data.paidAmount` | `string` | 是 | 否 | 实际支付金额，元，保留两位小数 |
| `data.refundedAmount` | `string` | 是 | 否 | 已退款金额，元，保留两位小数 |
| `data.paidAt` | `string (date-time)` | 否 | 是 | 支付成功时间，ISO 8601，含时区偏移 |
| `data.shippedAt` | `string (date-time)` | 否 | 是 | 发货时间，ISO 8601，含时区偏移 |
| `data.completedAt` | `string (date-time)` | 否 | 是 | 订单完成时间，ISO 8601，含时区偏移 |
| `data.closedAt` | `string (date-time)` | 否 | 是 | 订单关闭时间，ISO 8601，含时区偏移 |
| `data.refundedAt` | `string (date-time)` | 否 | 是 | 整单退款完成时间，ISO 8601，含时区偏移 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.items` | [`OrderItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderItemVO.java) 数组 | 是 | 否 | 商品明细 |
| `data.items[].id` | `string` | 是 | 否 | 订单明细 ID |
| `data.items[].productId` | `string` | 是 | 否 | 商品 ID |
| `data.items[].productTitle` | `string` | 是 | 否 | 成交时的商品名称，最多 200 个字符 |
| `data.items[].productCover` | `string` | 否 | 是 | 成交时商品封面，最多 512 个字符 |
| `data.items[].unitPrice` | `string` | 是 | 否 | 成交单价，元，整数部分最多 10 位，保留两位小数 |
| `data.items[].quantity` | `integer` | 是 | 否 | 购买数量，≥ 1 |
| `data.items[].subtotal` | `string` | 是 | 否 | 明细小计，单价乘数量，元，保留两位小数 |
| `data.items[].reviewed` | `boolean` | 是 | 否 | 该明细是否已评价 |
| `data.recipient` | `string` | 是 | 否 | 收货人，最多 50 个字符 |
| `data.recipientPhone` | `string` | 是 | 否 | 下单时的收货电话，最多 20 个字符 |
| `data.recipientAddress` | `string` | 是 | 否 | 下单时保存的完整收货地址，最多 512 个字符 |
| `data.remark` | `string` | 否 | 是 | 买家备注，最多 500 个字符 |
| `data.logisticsNo` | `string` | 否 | 是 | 发货物流单号，最多 100 个字符 |
| `data.paymentMethod` | `string` | 否 | 是 | 支付方式，最多 32 个字符 |
| `data.afterSales` | [`AfterSaleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AfterSaleVO.java) 数组 | 是 | 否 | 售后历史 |
| `data.afterSales[].id` | `string` | 是 | 否 | 售后申请 ID |
| `data.afterSales[].orderId` | `string` | 是 | 否 | 订单 ID |
| `data.afterSales[].serviceType` | `integer` | 是 | 否 | 售后类型，1 退款，2 换货 |
| `data.afterSales[].reason` | `string` | 是 | 否 | 售后申请说明，最多 1000 个字符 |
| `data.afterSales[].evidenceUrls` | `string[]` | 是 | 否 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |
| `data.afterSales[].reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.afterSales[].reviewerId` | `string` | 否 | 是 | 审核人账号 ID |
| `data.afterSales[].reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.afterSales[].rejectReason` | `string` | 条件必填 | 是 | reviewStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
| `data.afterSales[].rejectEvidenceUrls` | `string[]` | 否 | 是 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |
| `data.afterSales[].exchangeLogisticsNo` | `string` | 否 | 是 | 换货补发后返回物流单号，最多 100 个字符 |
| `data.afterSales[].resolvedAt` | `string (date-time)` | 否 | 是 | 退款或换货办结时间，ISO 8601，含时区偏移 |
| `data.afterSales[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 发货

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/orders/{orderId}/ship`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 为已支付且尚未发货的授权订单填写物流单号，记录发货时间。
- **访问权限** 管理员，需 `order:ship`

### 2. 请求参数

请求模型 [`OrderShipDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/OrderShipDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `orderId` | Path | `string` | 是 | 订单 ID |
| `logisticsNo` | Body | `string` | 是 | 发货物流单号，最多 100 个字符 |

请求体示例

```json
{
  "logisticsNo": "DEMO000123"
}
```

### 3. 返回参数

成功响应 `Result<OrderDetailVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`OrderDetailVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderDetailVO.java) | 是 | 否 | 订单详情 |
| `data.id` | `string` | 是 | 否 | 订单 ID |
| `data.orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data.buyerId` | `string` | 是 | 否 | 买家账号 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.status` | `integer` | 是 | 否 | 订单基础状态，0 待支付，1 已支付，2 已发货，3 已完成，4 已关闭 |
| `data.displayStatus` | `integer` | 是 | 否 | 展示状态，0 至 4 为基础状态，5 至 7 为退款申请、通过、拒绝，8 至 10 为换货申请、通过、拒绝，11 已评价 |
| `data.totalAmount` | `string` | 是 | 否 | 商品合计金额，元，保留两位小数 |
| `data.paidAmount` | `string` | 是 | 否 | 实际支付金额，元，保留两位小数 |
| `data.refundedAmount` | `string` | 是 | 否 | 已退款金额，元，保留两位小数 |
| `data.paidAt` | `string (date-time)` | 否 | 是 | 支付成功时间，ISO 8601，含时区偏移 |
| `data.shippedAt` | `string (date-time)` | 否 | 是 | 发货时间，ISO 8601，含时区偏移 |
| `data.completedAt` | `string (date-time)` | 否 | 是 | 订单完成时间，ISO 8601，含时区偏移 |
| `data.closedAt` | `string (date-time)` | 否 | 是 | 订单关闭时间，ISO 8601，含时区偏移 |
| `data.refundedAt` | `string (date-time)` | 否 | 是 | 整单退款完成时间，ISO 8601，含时区偏移 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.items` | [`OrderItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderItemVO.java) 数组 | 是 | 否 | 商品明细 |
| `data.items[].id` | `string` | 是 | 否 | 订单明细 ID |
| `data.items[].productId` | `string` | 是 | 否 | 商品 ID |
| `data.items[].productTitle` | `string` | 是 | 否 | 成交时的商品名称，最多 200 个字符 |
| `data.items[].productCover` | `string` | 否 | 是 | 成交时商品封面，最多 512 个字符 |
| `data.items[].unitPrice` | `string` | 是 | 否 | 成交单价，元，整数部分最多 10 位，保留两位小数 |
| `data.items[].quantity` | `integer` | 是 | 否 | 购买数量，≥ 1 |
| `data.items[].subtotal` | `string` | 是 | 否 | 明细小计，单价乘数量，元，保留两位小数 |
| `data.items[].reviewed` | `boolean` | 是 | 否 | 该明细是否已评价 |
| `data.recipient` | `string` | 是 | 否 | 收货人，最多 50 个字符 |
| `data.recipientPhone` | `string` | 是 | 否 | 下单时的收货电话，最多 20 个字符 |
| `data.recipientAddress` | `string` | 是 | 否 | 下单时保存的完整收货地址，最多 512 个字符 |
| `data.remark` | `string` | 否 | 是 | 买家备注，最多 500 个字符 |
| `data.logisticsNo` | `string` | 否 | 是 | 发货物流单号，最多 100 个字符 |
| `data.paymentMethod` | `string` | 否 | 是 | 支付方式，最多 32 个字符 |
| `data.afterSales` | [`AfterSaleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AfterSaleVO.java) 数组 | 是 | 否 | 售后历史 |
| `data.afterSales[].id` | `string` | 是 | 否 | 售后申请 ID |
| `data.afterSales[].orderId` | `string` | 是 | 否 | 订单 ID |
| `data.afterSales[].serviceType` | `integer` | 是 | 否 | 售后类型，1 退款，2 换货 |
| `data.afterSales[].reason` | `string` | 是 | 否 | 售后申请说明，最多 1000 个字符 |
| `data.afterSales[].evidenceUrls` | `string[]` | 是 | 否 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |
| `data.afterSales[].reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.afterSales[].reviewerId` | `string` | 否 | 是 | 审核人账号 ID |
| `data.afterSales[].reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.afterSales[].rejectReason` | `string` | 条件必填 | 是 | reviewStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
| `data.afterSales[].rejectEvidenceUrls` | `string[]` | 否 | 是 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |
| `data.afterSales[].exchangeLogisticsNo` | `string` | 否 | 是 | 换货补发后返回物流单号，最多 100 个字符 |
| `data.afterSales[].resolvedAt` | `string (date-time)` | 否 | 是 | 退款或换货办结时间，ISO 8601，含时区偏移 |
| `data.afterSales[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 商家发货

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/orders/{orderId}/ship`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 为已支付且尚未发货的授权订单填写物流单号，记录发货时间。 所关联订单必须归当前商家。
- **访问权限** 商家，需 `order:ship`

### 2. 请求参数

请求模型 [`OrderShipDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/OrderShipDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `orderId` | Path | `string` | 是 | 订单 ID |
| `logisticsNo` | Body | `string` | 是 | 发货物流单号，最多 100 个字符 |

请求体示例

```json
{
  "logisticsNo": "DEMO000123"
}
```

### 3. 返回参数

成功响应 `Result<OrderDetailVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`OrderDetailVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderDetailVO.java) | 是 | 否 | 订单详情 |
| `data.id` | `string` | 是 | 否 | 订单 ID |
| `data.orderNo` | `string` | 是 | 否 | 业务订单号，最多 40 个字符 |
| `data.buyerId` | `string` | 是 | 否 | 买家账号 ID |
| `data.merchantId` | `string` | 是 | 否 | 商家账号 ID |
| `data.status` | `integer` | 是 | 否 | 订单基础状态，0 待支付，1 已支付，2 已发货，3 已完成，4 已关闭 |
| `data.displayStatus` | `integer` | 是 | 否 | 展示状态，0 至 4 为基础状态，5 至 7 为退款申请、通过、拒绝，8 至 10 为换货申请、通过、拒绝，11 已评价 |
| `data.totalAmount` | `string` | 是 | 否 | 商品合计金额，元，保留两位小数 |
| `data.paidAmount` | `string` | 是 | 否 | 实际支付金额，元，保留两位小数 |
| `data.refundedAmount` | `string` | 是 | 否 | 已退款金额，元，保留两位小数 |
| `data.paidAt` | `string (date-time)` | 否 | 是 | 支付成功时间，ISO 8601，含时区偏移 |
| `data.shippedAt` | `string (date-time)` | 否 | 是 | 发货时间，ISO 8601，含时区偏移 |
| `data.completedAt` | `string (date-time)` | 否 | 是 | 订单完成时间，ISO 8601，含时区偏移 |
| `data.closedAt` | `string (date-time)` | 否 | 是 | 订单关闭时间，ISO 8601，含时区偏移 |
| `data.refundedAt` | `string (date-time)` | 否 | 是 | 整单退款完成时间，ISO 8601，含时区偏移 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
| `data.items` | [`OrderItemVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/OrderItemVO.java) 数组 | 是 | 否 | 商品明细 |
| `data.items[].id` | `string` | 是 | 否 | 订单明细 ID |
| `data.items[].productId` | `string` | 是 | 否 | 商品 ID |
| `data.items[].productTitle` | `string` | 是 | 否 | 成交时的商品名称，最多 200 个字符 |
| `data.items[].productCover` | `string` | 否 | 是 | 成交时商品封面，最多 512 个字符 |
| `data.items[].unitPrice` | `string` | 是 | 否 | 成交单价，元，整数部分最多 10 位，保留两位小数 |
| `data.items[].quantity` | `integer` | 是 | 否 | 购买数量，≥ 1 |
| `data.items[].subtotal` | `string` | 是 | 否 | 明细小计，单价乘数量，元，保留两位小数 |
| `data.items[].reviewed` | `boolean` | 是 | 否 | 该明细是否已评价 |
| `data.recipient` | `string` | 是 | 否 | 收货人，最多 50 个字符 |
| `data.recipientPhone` | `string` | 是 | 否 | 下单时的收货电话，最多 20 个字符 |
| `data.recipientAddress` | `string` | 是 | 否 | 下单时保存的完整收货地址，最多 512 个字符 |
| `data.remark` | `string` | 否 | 是 | 买家备注，最多 500 个字符 |
| `data.logisticsNo` | `string` | 否 | 是 | 发货物流单号，最多 100 个字符 |
| `data.paymentMethod` | `string` | 否 | 是 | 支付方式，最多 32 个字符 |
| `data.afterSales` | [`AfterSaleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AfterSaleVO.java) 数组 | 是 | 否 | 售后历史 |
| `data.afterSales[].id` | `string` | 是 | 否 | 售后申请 ID |
| `data.afterSales[].orderId` | `string` | 是 | 否 | 订单 ID |
| `data.afterSales[].serviceType` | `integer` | 是 | 否 | 售后类型，1 退款，2 换货 |
| `data.afterSales[].reason` | `string` | 是 | 否 | 售后申请说明，最多 1000 个字符 |
| `data.afterSales[].evidenceUrls` | `string[]` | 是 | 否 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |
| `data.afterSales[].reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.afterSales[].reviewerId` | `string` | 否 | 是 | 审核人账号 ID |
| `data.afterSales[].reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.afterSales[].rejectReason` | `string` | 条件必填 | 是 | reviewStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
| `data.afterSales[].rejectEvidenceUrls` | `string[]` | 否 | 是 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |
| `data.afterSales[].exchangeLogisticsNo` | `string` | 否 | 是 | 换货补发后返回物流单号，最多 100 个字符 |
| `data.afterSales[].resolvedAt` | `string (date-time)` | 否 | 是 | 退款或换货办结时间，ISO 8601，含时区偏移 |
| `data.afterSales[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 后台售后历史

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/orders/{orderId}/after-sales`
- **Method 请求类型** `GET`
- **接口描述** 查询授权订单下的售后申请、审核信息及办结情况。
- **访问权限** 管理员，需 `order:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `orderId` | Path | `string` | 是 | 订单 ID |

### 3. 返回参数

成功响应 `Result<List<AfterSaleVO>>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AfterSaleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AfterSaleVO.java) 数组 | 是 | 否 | 售后记录列表 |
| `data[].id` | `string` | 是 | 否 | 售后申请 ID |
| `data[].orderId` | `string` | 是 | 否 | 订单 ID |
| `data[].serviceType` | `integer` | 是 | 否 | 售后类型，1 退款，2 换货 |
| `data[].reason` | `string` | 是 | 否 | 售后申请说明，最多 1000 个字符 |
| `data[].evidenceUrls` | `string[]` | 是 | 否 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |
| `data[].reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data[].reviewerId` | `string` | 否 | 是 | 审核人账号 ID |
| `data[].reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data[].rejectReason` | `string` | 条件必填 | 是 | reviewStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
| `data[].rejectEvidenceUrls` | `string[]` | 否 | 是 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |
| `data[].exchangeLogisticsNo` | `string` | 否 | 是 | 换货补发后返回物流单号，最多 100 个字符 |
| `data[].resolvedAt` | `string (date-time)` | 否 | 是 | 退款或换货办结时间，ISO 8601，含时区偏移 |
| `data[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 商家售后历史

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/orders/{orderId}/after-sales`
- **Method 请求类型** `GET`
- **接口描述** 查询授权订单下的售后申请、审核信息及办结情况。 所关联订单必须归当前商家。
- **访问权限** 商家，需 `order:manage`

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `orderId` | Path | `string` | 是 | 订单 ID |

### 3. 返回参数

成功响应 `Result<List<AfterSaleVO>>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AfterSaleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AfterSaleVO.java) 数组 | 是 | 否 | 售后记录列表 |
| `data[].id` | `string` | 是 | 否 | 售后申请 ID |
| `data[].orderId` | `string` | 是 | 否 | 订单 ID |
| `data[].serviceType` | `integer` | 是 | 否 | 售后类型，1 退款，2 换货 |
| `data[].reason` | `string` | 是 | 否 | 售后申请说明，最多 1000 个字符 |
| `data[].evidenceUrls` | `string[]` | 是 | 否 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |
| `data[].reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data[].reviewerId` | `string` | 否 | 是 | 审核人账号 ID |
| `data[].reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data[].rejectReason` | `string` | 条件必填 | 是 | reviewStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
| `data[].rejectEvidenceUrls` | `string[]` | 否 | 是 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |
| `data[].exchangeLogisticsNo` | `string` | 否 | 是 | 换货补发后返回物流单号，最多 100 个字符 |
| `data[].resolvedAt` | `string (date-time)` | 否 | 是 | 退款或换货办结时间，ISO 8601，含时区偏移 |
| `data[].createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 售后审核

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/after-sales/{afterSaleId}/review`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 审核待处理的整单退款或换货申请，记录当前审核人和时间。拒绝时提交原因，可附凭证。
- **访问权限** 管理员，需 `after-sale:review`

### 2. 请求参数

请求模型 [`AfterSaleReviewDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AfterSaleReviewDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `afterSaleId` | Path | `string` | 是 | 售后申请 ID |
| `reviewStatus` | Body | `integer` | 是 | 审核结果，1 通过，2 拒绝 |
| `rejectReason` | Body | `string` | 条件必填 | 拒绝时必填，须包含非空白字符，最多 500 个字符 |
| `rejectEvidenceUrls` | Body | `string[]` | 否 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |

请求体示例

```json
{
  "reviewStatus": 2,
  "rejectReason": "凭证未显示破损位置，请补充近照",
  "rejectEvidenceUrls": [
    "/api/v1/files/7203"
  ]
}
```

### 3. 返回参数

成功响应 `Result<AfterSaleVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AfterSaleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AfterSaleVO.java) | 是 | 否 | 售后记录 |
| `data.id` | `string` | 是 | 否 | 售后申请 ID |
| `data.orderId` | `string` | 是 | 否 | 订单 ID |
| `data.serviceType` | `integer` | 是 | 否 | 售后类型，1 退款，2 换货 |
| `data.reason` | `string` | 是 | 否 | 售后申请说明，最多 1000 个字符 |
| `data.evidenceUrls` | `string[]` | 是 | 否 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |
| `data.reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.reviewerId` | `string` | 否 | 是 | 审核人账号 ID |
| `data.reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.rejectReason` | `string` | 条件必填 | 是 | reviewStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
| `data.rejectEvidenceUrls` | `string[]` | 否 | 是 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |
| `data.exchangeLogisticsNo` | `string` | 否 | 是 | 换货补发后返回物流单号，最多 100 个字符 |
| `data.resolvedAt` | `string (date-time)` | 否 | 是 | 退款或换货办结时间，ISO 8601，含时区偏移 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 商家售后审核

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/after-sales/{afterSaleId}/review`
- **Method 请求类型** `PUT` · `application/json`
- **接口描述** 审核待处理的整单退款或换货申请，记录当前审核人和时间。拒绝时提交原因，可附凭证。 所关联订单必须归当前商家。
- **访问权限** 商家，需 `after-sale:review`

### 2. 请求参数

请求模型 [`AfterSaleReviewDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AfterSaleReviewDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `afterSaleId` | Path | `string` | 是 | 售后申请 ID |
| `reviewStatus` | Body | `integer` | 是 | 审核结果，1 通过，2 拒绝 |
| `rejectReason` | Body | `string` | 条件必填 | 拒绝时必填，须包含非空白字符，最多 500 个字符 |
| `rejectEvidenceUrls` | Body | `string[]` | 否 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |

请求体示例

```json
{
  "reviewStatus": 2,
  "rejectReason": "凭证未显示破损位置，请补充近照",
  "rejectEvidenceUrls": [
    "/api/v1/files/7203"
  ]
}
```

### 3. 返回参数

成功响应 `Result<AfterSaleVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AfterSaleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AfterSaleVO.java) | 是 | 否 | 售后记录 |
| `data.id` | `string` | 是 | 否 | 售后申请 ID |
| `data.orderId` | `string` | 是 | 否 | 订单 ID |
| `data.serviceType` | `integer` | 是 | 否 | 售后类型，1 退款，2 换货 |
| `data.reason` | `string` | 是 | 否 | 售后申请说明，最多 1000 个字符 |
| `data.evidenceUrls` | `string[]` | 是 | 否 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |
| `data.reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.reviewerId` | `string` | 否 | 是 | 审核人账号 ID |
| `data.reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.rejectReason` | `string` | 条件必填 | 是 | reviewStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
| `data.rejectEvidenceUrls` | `string[]` | 否 | 是 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |
| `data.exchangeLogisticsNo` | `string` | 否 | 是 | 换货补发后返回物流单号，最多 100 个字符 |
| `data.resolvedAt` | `string (date-time)` | 否 | 是 | 退款或换货办结时间，ISO 8601，含时区偏移 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 售后办结

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/after-sales/{afterSaleId}/resolve`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 仅办结已通过的申请。退款记录整单退款金额及时间，换货记录补发单号。相同申请重复提交不得重复退款。
- **访问权限** 管理员，需 `after-sale:review`

### 2. 请求参数

请求模型 [`AfterSaleResolveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AfterSaleResolveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `afterSaleId` | Path | `string` | 是 | 售后申请 ID |
| `exchangeLogisticsNo` | Body | `string` | 条件必填 | 换货办结时必填，退款时省略，最多 100 个字符 |

请求体示例

```json
{
  "exchangeLogisticsNo": "DEMO000456"
}
```

### 3. 返回参数

成功响应 `Result<AfterSaleVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AfterSaleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AfterSaleVO.java) | 是 | 否 | 售后记录 |
| `data.id` | `string` | 是 | 否 | 售后申请 ID |
| `data.orderId` | `string` | 是 | 否 | 订单 ID |
| `data.serviceType` | `integer` | 是 | 否 | 售后类型，1 退款，2 换货 |
| `data.reason` | `string` | 是 | 否 | 售后申请说明，最多 1000 个字符 |
| `data.evidenceUrls` | `string[]` | 是 | 否 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |
| `data.reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.reviewerId` | `string` | 否 | 是 | 审核人账号 ID |
| `data.reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.rejectReason` | `string` | 条件必填 | 是 | reviewStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
| `data.rejectEvidenceUrls` | `string[]` | 否 | 是 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |
| `data.exchangeLogisticsNo` | `string` | 否 | 是 | 换货补发后返回物流单号，最多 100 个字符 |
| `data.resolvedAt` | `string (date-time)` | 否 | 是 | 退款或换货办结时间，ISO 8601，含时区偏移 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |

## 商家售后办结

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/after-sales/{afterSaleId}/resolve`
- **Method 请求类型** `POST` · `application/json`
- **接口描述** 仅办结已通过的申请。退款记录整单退款金额及时间，换货记录补发单号。相同申请重复提交不得重复退款。 所关联订单必须归当前商家。
- **访问权限** 商家，需 `after-sale:review`

### 2. 请求参数

请求模型 [`AfterSaleResolveDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/AfterSaleResolveDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `afterSaleId` | Path | `string` | 是 | 售后申请 ID |
| `exchangeLogisticsNo` | Body | `string` | 条件必填 | 换货办结时必填，退款时省略，最多 100 个字符 |

请求体示例

```json
{
  "exchangeLogisticsNo": "DEMO000456"
}
```

### 3. 返回参数

成功响应 `Result<AfterSaleVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`AfterSaleVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/AfterSaleVO.java) | 是 | 否 | 售后记录 |
| `data.id` | `string` | 是 | 否 | 售后申请 ID |
| `data.orderId` | `string` | 是 | 否 | 订单 ID |
| `data.serviceType` | `integer` | 是 | 否 | 售后类型，1 退款，2 换货 |
| `data.reason` | `string` | 是 | 否 | 售后申请说明，最多 1000 个字符 |
| `data.evidenceUrls` | `string[]` | 是 | 否 | 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符 |
| `data.reviewStatus` | `integer` | 是 | 否 | 审核状态，0 待审，1 通过，2 拒绝 |
| `data.reviewerId` | `string` | 否 | 是 | 审核人账号 ID |
| `data.reviewedAt` | `string (date-time)` | 否 | 是 | 审核时间，ISO 8601，含时区偏移 |
| `data.rejectReason` | `string` | 条件必填 | 是 | reviewStatus 为 2 时必须返回非空白拒绝原因，最多 500 个字符 |
| `data.rejectEvidenceUrls` | `string[]` | 否 | 是 | 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符 |
| `data.exchangeLogisticsNo` | `string` | 否 | 是 | 换货补发后返回物流单号，最多 100 个字符 |
| `data.resolvedAt` | `string (date-time)` | 否 | 是 | 退款或换货办结时间，ISO 8601，含时区偏移 |
| `data.createdAt` | `string (date-time)` | 是 | 否 | 创建时间，ISO 8601，含时区偏移 |
