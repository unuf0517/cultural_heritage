# 数据看板

[接口目录与通用约定](README.md) · [OpenAPI](openapi.yaml)

商家仅统计本人商品和订单。平台管理员具备 dashboard:overview 后可查看全站汇总。按付款日计收入，按实际退款日计退款，每笔订单只计一次。

| 接口 | Method | Path | 访问范围 |
| --- | --- | --- | --- |
| [经营汇总及每日趋势](#经营汇总及每日趋势) | GET | `/api/v1/admin/dashboard` | 管理员 |
| [商家经营汇总及每日趋势](#商家经营汇总及每日趋势) | GET | `/api/v1/merchant/dashboard` | 商家 |

## 经营汇总及每日趋势

### 1. 基本信息

- **Path 请求地址** `/api/v1/admin/dashboard`
- **Method 请求类型** `GET`
- **接口描述** 按上海时区逐日汇总全站数据，另需 dashboard:overview。默认含今天的近 7 天，最多 366 天，空日期补零。
- **访问权限** 管理员，需 `dashboard:read`

### 2. 请求参数

请求模型 [`DashboardQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/DashboardQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `from` | Query | `string (date)` | 否 | 开始日期，含当天，YYYY-MM-DD |
| `to` | Query | `string (date)` | 否 | 结束日期，含当天，YYYY-MM-DD |

查询示例 `GET /api/v1/admin/dashboard?from=2026-11-19&to=2026-11-19`。

### 3. 返回参数

成功响应 `Result<DashboardVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`DashboardVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/DashboardVO.java) | 是 | 否 | 经营汇总与趋势 |
| `data.userCount` | `integer (int64)` | 否 | 是 | 平台用户数，≥ 0 |
| `data.orderCount` | `integer (int64)` | 是 | 否 | 订单数，按订单计数，≥ 0 |
| `data.productCount` | `integer (int64)` | 是 | 否 | 商品数，≥ 0 |
| `data.paidAmount` | `string` | 是 | 否 | 实际支付金额，元，保留两位小数 |
| `data.refundedAmount` | `string` | 是 | 否 | 已退款金额，元，保留两位小数 |
| `data.netSales` | `string` | 是 | 否 | 净销售额，支付金额减退款金额，可为负数，元，保留两位小数 |
| `data.trend` | [`DailyTrendVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/DailyTrendVO.java) 数组 | 是 | 否 | 每日统计，按日期升序，空缺日期补零 |
| `data.trend[].date` | `string (date)` | 是 | 否 | 统计日期，YYYY-MM-DD |
| `data.trend[].orderCount` | `integer (int64)` | 是 | 否 | 订单数，按订单计数，≥ 0 |
| `data.trend[].paidAmount` | `string` | 是 | 否 | 实际支付金额，元，保留两位小数 |
| `data.trend[].refundedAmount` | `string` | 是 | 否 | 已退款金额，元，保留两位小数 |
| `data.trend[].netSales` | `string` | 是 | 否 | 净销售额，支付金额减退款金额，可为负数，元，保留两位小数 |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": {
    "userCount": 12,
    "orderCount": 2,
    "productCount": 8,
    "paidAmount": "138.00",
    "refundedAmount": "60.00",
    "netSales": "78.00",
    "trend": [
      {
        "date": "2026-11-19",
        "orderCount": 2,
        "paidAmount": "138.00",
        "refundedAmount": "60.00",
        "netSales": "78.00"
      }
    ]
  }
}
```

## 商家经营汇总及每日趋势

### 1. 基本信息

- **Path 请求地址** `/api/v1/merchant/dashboard`
- **Method 请求类型** `GET`
- **接口描述** 按上海时区逐日汇总当前商家自己的经营数据，userCount 为 null。默认含今天的近 7 天，最多 366 天，空日期补零。
- **访问权限** 商家，需 `dashboard:read`

### 2. 请求参数

请求模型 [`DashboardQueryDTO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto/DashboardQueryDTO.java)。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `from` | Query | `string (date)` | 否 | 开始日期，含当天，YYYY-MM-DD |
| `to` | Query | `string (date)` | 否 | 结束日期，含当天，YYYY-MM-DD |

查询示例 `GET /api/v1/merchant/dashboard?from=2026-11-19&to=2026-11-19`。

### 3. 返回参数

成功响应 `Result<DashboardVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`DashboardVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/DashboardVO.java) | 是 | 否 | 经营汇总与趋势 |
| `data.userCount` | `integer (int64)` | 否 | 是 | 平台用户数，商家查询时为 null，≥ 0 |
| `data.orderCount` | `integer (int64)` | 是 | 否 | 订单数，按订单计数，≥ 0 |
| `data.productCount` | `integer (int64)` | 是 | 否 | 商品数，≥ 0 |
| `data.paidAmount` | `string` | 是 | 否 | 实际支付金额，元，保留两位小数 |
| `data.refundedAmount` | `string` | 是 | 否 | 已退款金额，元，保留两位小数 |
| `data.netSales` | `string` | 是 | 否 | 净销售额，支付金额减退款金额，可为负数，元，保留两位小数 |
| `data.trend` | [`DailyTrendVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/DailyTrendVO.java) 数组 | 是 | 否 | 每日统计，按日期升序，空缺日期补零 |
| `data.trend[].date` | `string (date)` | 是 | 否 | 统计日期，YYYY-MM-DD |
| `data.trend[].orderCount` | `integer (int64)` | 是 | 否 | 订单数，按订单计数，≥ 0 |
| `data.trend[].paidAmount` | `string` | 是 | 否 | 实际支付金额，元，保留两位小数 |
| `data.trend[].refundedAmount` | `string` | 是 | 否 | 已退款金额，元，保留两位小数 |
| `data.trend[].netSales` | `string` | 是 | 否 | 净销售额，支付金额减退款金额，可为负数，元，保留两位小数 |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": {
    "userCount": null,
    "orderCount": 2,
    "productCount": 8,
    "paidAmount": "138.00",
    "refundedAmount": "60.00",
    "netSales": "78.00",
    "trend": [
      {
        "date": "2026-11-19",
        "orderCount": 2,
        "paidAmount": "138.00",
        "refundedAmount": "60.00",
        "netSales": "78.00"
      }
    ]
  }
}
```
