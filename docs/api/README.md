# API 接口文档

接口定义见 [openapi.yaml](openapi.yaml)，可用支持 OpenAPI 3.0 的工具查看。当前为设计初稿，尚待实现。接口业务规则见 [模块规格](../progress.md#模块任务)。

- 基础路径 /api/v1，开发端口 9000。用户端 /app、管理端 /admin，登录和上传共用资源单列。
- 保护接口传 Authorization: Bearer <JWT>。后端校验角色、权限及资源归属；商家仅访问自身经营资源。
- 成功 HTTP 200，响应 `{"code":0,"message":"成功","data":...}`；分页 data 包含 records、total、page、pageSize；无返回操作 data 为 null。
- HTTP 400 参数错误（40000）、401 未认证（40100）、403 禁止（40300）、404 不存在（40400）、409 冲突（40900）、429 限流（42900）、500 服务异常（50000），错误 data 为 null。
- page 从 1 起，pageSize 默认 10、最大 100，组合条件 AND；keyword 模糊匹配，排序并列按 ID 稳定处理。
- ID、金额分别用十进制整数字符串、两位小数的元字符串；时间 ISO 8601 含偏移。状态遵循 [数据库](../database.md)。
- 前台 userId 来自 sys_user 身份，后台 adminId、merchantAdminId、reviewerAdminId 来自 sys_admin 身份；账号命名空间独立。审核人、成交价、统计和状态变更由服务端控制，仅接受声明的业务参数。
- SSE 使用 text/event-stream，delta、done、error 的 data 为 JSON；流开始前认证/参数错误用普通错误响应。

分页示例

```json
{"code":0,"message":"成功","data":{"records":[],"total":0,"page":1,"pageSize":10}}
```

## 按模块检索接口

路径均相对于 `/api/v1`。公开接口无需登录，其余需有效身份；管理权限列与种子菜单权限一致。请求、响应字段及约束详见 OpenAPI。

### Auth

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| POST | `/auth/codes` | 发送邮箱验证码 | 公开 |
| GET | `/auth/captcha` | 图形验证码 | 公开 |
| POST | `/auth/register` | 注册 | 公开 |
| POST | `/auth/login` | 前台验证码登录 | 公开 |
| POST | `/admin/auth/login` | 后台登录（商家账号） | 公开 |
| POST | `/auth/logout` | 退出 | 登录 |

### Profile

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| GET | `/app/profile` | 本人资料 | 登录 |
| PUT | `/app/profile` | 修改资料 | 登录 |
| PUT | `/app/profile/avatar` | 修改头像 | 登录 |
| PUT | `/app/profile/password` | 修改密码 | 登录 |

### Roles

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| GET | `/admin/menus/me` | 当前权限菜单 | 登录 |
| GET | `/admin/menus` | 完整菜单树 | role:manage |
| GET | `/admin/roles` | 角色分页 | role:manage |
| POST | `/admin/roles` | 添加角色 | role:manage |
| GET | `/admin/roles/{roleId}/menus` | 已选菜单 | role:manage |
| PUT | `/admin/roles/{roleId}/menus` | 更新角色菜单 | role:manage |

### AdminUsers

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| GET | `/admin/users` | 用户分页 | user:manage |
| POST | `/admin/users` | 添加普通用户 | user:manage |
| GET | `/admin/users/{userId}` | 用户详情 | user:manage |
| PUT | `/admin/users/{userId}/status` | 切换状态 | user:manage |

### Merchant

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| POST | `/app/merchant-applications` | 提交申请 | 登录 |
| GET | `/app/merchant-applications` | 本人申请 | 登录 |
| GET | `/admin/merchant-applications` | 入驻申请分页 | application:manage |
| GET | `/admin/merchant-applications/{applicationId}` | 申请详情 | application:manage |
| PUT | `/admin/merchant-applications/{applicationId}/review` | 审核入驻 | application:manage |
| GET | `/admin/merchants` | 商家分页 | merchant:manage |
| GET | `/admin/merchants/{adminId}` | 商家详情 | merchant:manage |
| PUT | `/admin/merchants/{adminId}` | 修改商家 | merchant:manage |
| PUT | `/admin/merchants/{adminId}/status` | 切换商家状态 | merchant:manage |

### Home

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| GET | `/app/home` | 首页精选 | 公开 |

### Heritage

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| GET | `/app/works` | 公开作品分页 | 公开 |
| GET | `/app/works/{workId}` | 公开作品详情 | 公开 |
| PUT | `/admin/works/{workId}/status` | 作品状态流转 | work:manage |
| POST | `/admin/works/{workId}/media` | 添加作品媒体 | work:manage |
| PUT | `/admin/works/{workId}/media/{mediaId}` | 修改媒体 | work:manage |
| DELETE | `/admin/works/{workId}/media/{mediaId}` | 移除媒体 | work:manage |
| GET | `/admin/works` | 作品分页 | work:manage |
| POST | `/admin/works` | 新增作品 | work:manage |
| GET | `/admin/works/{workId}` | 作品详情 | work:manage |
| PUT | `/admin/works/{workId}` | 修改作品 | work:manage |
| DELETE | `/admin/works/{workId}` | 删除作品 | work:manage |

### Inheritors

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| GET | `/app/inheritors` | 传承人分页 | 公开 |
| GET | `/app/inheritors/{inheritorId}` | 传承人详情 | 公开 |
| PUT | `/admin/inheritors/{inheritorId}/works` | 设置关联作品 | inheritor:manage |
| GET | `/admin/inheritors` | 传承人分页 | inheritor:manage |
| POST | `/admin/inheritors` | 新增传承人 | inheritor:manage |
| GET | `/admin/inheritors/{inheritorId}` | 传承人详情 | inheritor:manage |
| PUT | `/admin/inheritors/{inheritorId}` | 修改传承人 | inheritor:manage |
| DELETE | `/admin/inheritors/{inheritorId}` | 删除传承人 | inheritor:manage |

### Activities

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| GET | `/app/activities` | 活动分页 | 公开 |
| GET | `/app/activities/{activityId}` | 活动详情 | 公开 |
| POST | `/app/activities/{activityId}/registrations` | 报名 | 登录 |
| GET | `/app/registrations` | 本人报名 | 登录 |
| PUT | `/admin/activities/{activityId}/status` | 活动状态 | activity:manage |
| GET | `/admin/activities/{activityId}/registrations` | 报名分页 | registration:manage |
| PUT | `/admin/registrations/{registrationId}/review` | 报名审核 | registration:manage |
| POST | `/admin/registrations/{registrationId}/check-in` | 签到 | registration:manage |
| GET | `/admin/activities` | 活动分页 | activity:manage |
| POST | `/admin/activities` | 新增活动 | activity:manage |
| GET | `/admin/activities/{activityId}` | 活动详情 | activity:manage |
| PUT | `/admin/activities/{activityId}` | 修改活动 | activity:manage |
| DELETE | `/admin/activities/{activityId}` | 删除活动 | activity:manage |

### Courses

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| GET | `/app/courses` | 课程分页 | 公开 |
| GET | `/app/courses/{courseId}` | 课程详情 | 公开 |
| GET | `/app/courses/{courseId}/chapters` | 章节列表 | 公开 |
| GET | `/app/courses/{courseId}/chapters/{chapterId}` | 章节详情 | 公开 |
| GET | `/app/courses/{courseId}/study-record` | 本人学习记录 | 登录 |
| PUT | `/app/courses/{courseId}/study-record` | 保存学习记录 | 登录 |
| PUT | `/admin/courses/{courseId}/status` | 切换课程状态 | course:manage |
| GET | `/admin/courses` | 课程分页 | course:manage |
| POST | `/admin/courses` | 新增课程 | course:manage |
| GET | `/admin/courses/{courseId}` | 课程详情 | course:manage |
| PUT | `/admin/courses/{courseId}` | 修改课程 | course:manage |
| DELETE | `/admin/courses/{courseId}` | 删除课程 | course:manage |
| GET | `/admin/courses/{courseId}/chapters` | 章节分页 | chapter:manage |
| POST | `/admin/courses/{courseId}/chapters` | 新增章节 | chapter:manage |
| GET | `/admin/courses/{courseId}/chapters/{chapterId}` | 章节详情 | chapter:manage |
| PUT | `/admin/courses/{courseId}/chapters/{chapterId}` | 修改章节 | chapter:manage |
| DELETE | `/admin/courses/{courseId}/chapters/{chapterId}` | 删除章节 | chapter:manage |

### Products

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| GET | `/app/product-categories` | 商品分类 | 公开 |
| GET | `/app/products` | 商品分页 | 公开 |
| GET | `/app/products/{productId}` | 商品详情 | 公开 |
| GET | `/app/favorites` | 收藏列表 | 登录 |
| PUT | `/app/favorites/{productId}` | 收藏 | 登录 |
| DELETE | `/app/favorites/{productId}` | 取消收藏 | 登录 |
| PUT | `/admin/product-categories/{categoryId}/status` | 分类状态 | category:manage |
| PUT | `/admin/products/{productId}/status` | 上下架 | product:manage |
| PUT | `/admin/products/{productId}/audit` | 审核商品 | product:audit |
| POST | `/admin/products/{productId}/stock-adjustments` | 库存调整 | product:manage |
| GET | `/admin/product-categories` | 商品分类分页 | category:manage |
| POST | `/admin/product-categories` | 新增商品分类 | category:manage |
| GET | `/admin/product-categories/{categoryId}` | 商品分类详情 | category:manage |
| PUT | `/admin/product-categories/{categoryId}` | 修改商品分类 | category:manage |
| DELETE | `/admin/product-categories/{categoryId}` | 删除商品分类 | category:manage |
| GET | `/admin/products` | 商品分页 | product:manage |
| POST | `/admin/products` | 新增商品 | product:manage |
| GET | `/admin/products/{productId}` | 商品详情 | product:manage |
| PUT | `/admin/products/{productId}` | 修改商品 | product:manage |
| DELETE | `/admin/products/{productId}` | 删除商品 | product:manage |

### Addresses

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| GET | `/app/addresses` | 本人地址 | 登录 |
| POST | `/app/addresses` | 新增地址 | 登录 |
| GET | `/app/addresses/{addressId}` | 地址详情 | 登录 |
| PUT | `/app/addresses/{addressId}` | 修改地址 | 登录 |
| DELETE | `/app/addresses/{addressId}` | 删除地址 | 登录 |
| PUT | `/app/addresses/{addressId}/default` | 默认地址 | 登录 |

### Cart

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| GET | `/app/cart-items` | 购物车分页 | 登录 |
| POST | `/app/cart-items` | 加入购物车 | 登录 |
| PUT | `/app/cart-items/{cartItemId}` | 修改数量 | 登录 |
| DELETE | `/app/cart-items/{cartItemId}` | 删除条目 | 登录 |
| POST | `/app/cart-items/batch-delete` | 批量删除 | 登录 |

### Orders

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| POST | `/app/orders/preview` | 结算预览 | 登录 |
| POST | `/app/orders` | 按商家拆单 | 登录 |
| GET | `/app/orders` | 我的订单分页 | 登录 |
| GET | `/app/orders/{orderId}` | 订单详情 | 登录 |
| POST | `/app/orders/{orderId}/pay` | 模拟支付 | 登录 |
| POST | `/app/orders/{orderId}/cancel` | 取消订单 | 登录 |
| POST | `/app/orders/{orderId}/confirm` | 确认收货 | 登录 |
| POST | `/app/orders/{orderId}/after-sales` | 整单售后申请 | 登录 |
| GET | `/app/orders/{orderId}/after-sales` | 售后历史 | 登录 |
| GET | `/admin/orders` | 后台订单分页 | order:manage |
| GET | `/admin/orders/{orderId}` | 后台订单详情 | order:manage |
| POST | `/admin/orders/{orderId}/ship` | 发货 | order:ship |
| GET | `/admin/orders/{orderId}/after-sales` | 后台售后历史 | order:manage |
| PUT | `/admin/after-sales/{afterSaleId}/review` | 售后审核 | after-sale:review |
| POST | `/admin/after-sales/{afterSaleId}/resolve` | 售后办结 | after-sale:review |

### Reviews

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| GET | `/app/products/{productId}/reviews` | 公开商品评价 | 公开 |
| POST | `/app/order-items/{orderItemId}/reviews` | 提交评价 | 登录 |
| GET | `/admin/reviews` | 评价分页 | review:read |
| GET | `/admin/reviews/{reviewId}` | 评价详情 | review:read |
| DELETE | `/admin/reviews/{reviewId}` | 软删除评价 | review:delete |

### Dashboard

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| GET | `/admin/dashboard` | 汇总及趋势 | dashboard:read |

### AI

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| GET | `/app/conversations` | 会话分页 | 登录 |
| POST | `/app/conversations` | 新建会话 | 登录 |
| GET | `/app/conversations/{conversationId}/messages` | 消息历史 | 登录 |
| POST | `/app/conversations/{conversationId}/messages` | 流式问答 | 登录 |
| DELETE | `/app/conversations/{conversationId}` | 永久删除会话 | 登录 |

### Files

| 方法 | 路径 | 功能 | 权限 |
|---|---|---|---|
| POST | `/files` | 上传文件 | 登录 |
| GET | `/files/{fileId}` | 私有文件访问 | 登录 |
