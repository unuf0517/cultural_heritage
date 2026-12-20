# 非遗文化管理平台接口文档

**设计稿 v1.3.0** · 14 个模块 · 115 个路径 · 159 个接口 · [OpenAPI 契约](openapi.yaml) · [开发进度](../progress.md)

点击模块查看完整参数表，或按路径在本页搜索。各接口依次列出基本信息、请求参数、返回参数。业务接口待实现和联调。

> **数据库版本**　本版沿用原版 `cultural_heritage.sql` 的 25 张表。三个端共用 `sys_user`，角色由 `sys_role` 定义。仓库的 [建表脚本](../../sql/schema.sql) 和 [基础数据](../../sql/seed.sql) 与本版一致。

## 模块导航

| 模块 | 接口数 | 常用接口 |
| --- | ---: | --- |
| [注册、登录与个人中心](auth.md) | 14 | [用户端验证码登录](auth.md#用户端验证码登录) · [管理员登录](auth.md#管理员登录) |
| [菜单、角色与账号管理](access.md) | 11 | [当前权限菜单](access.md#当前权限菜单) · [更新角色菜单](access.md#更新角色菜单) |
| [商家入驻与商家管理](merchants.md) | 9 | [提交入驻申请](merchants.md#提交入驻申请) · [审批商家入驻](merchants.md#审批商家入驻) |
| [首页、非遗作品与媒体](heritage.md) | 12 | [公开作品分页](heritage.md#公开作品分页) · [新增作品](heritage.md#新增作品) |
| [传承人与作品关联](inheritors.md) | 8 | [公开传承人分页](inheritors.md#公开传承人分页) · [设置关联作品](inheritors.md#设置关联作品) |
| [活动、报名与签到](activities.md) | 13 | [提交活动报名](activities.md#提交活动报名) · [活动签到](activities.md#活动签到) |
| [课程、章节与学习记录](courses.md) | 17 | [公开章节目录](courses.md#公开章节目录) · [保存学习记录](courses.md#保存学习记录) |
| [商品、分类与收藏](products.md) | 27 | [商家新增商品](products.md#商家新增商品) · [审核商品](products.md#审核商品) |
| [收货地址与购物车](shopping.md) | 11 | [新增地址](shopping.md#新增地址) · [加入购物车](shopping.md#加入购物车) |
| [结算、订单与售后](orders.md) | 21 | [结算预览](orders.md#结算预览) · [创建订单并按商家拆单](orders.md#创建订单并按商家拆单) · [发货](orders.md#发货) |
| [商品评价](reviews.md) | 7 | [提交评价](reviews.md#提交评价) · [软删除评价](reviews.md#软删除评价) |
| [数据看板](dashboard.md) | 2 | [经营汇总及每日趋势](dashboard.md#经营汇总及每日趋势) |
| [AI 会话与流式问答](ai.md) | 5 | [新建会话](ai.md#新建会话) · [发送消息并接收流式回答](ai.md#发送消息并接收流式回答) |
| [文件上传与私有文件访问](files.md) | 2 | [上传文件](files.md#上传文件) · [私有文件访问](files.md#私有文件访问) |

## 登录与数据权限

- 开发地址为 `http://localhost:9000/api/v1`。下文的 Path 已包含 `/api/v1`。公开接口无需令牌，其他接口在请求头携带 `Authorization: Bearer <JWT>`。
- `sys_user.role_id` 指向 `sys_role.id`。返回的 `roleId` 是角色主键，`accountType` 取自该角色的 `account_type`。多个商家可共用同一角色，每家商家的经营数据仍按各自的账号 ID 隔离。
- 服务端校验令牌所属端、账号和当前角色状态、操作权限和资源归属。OpenAPI 使用 `x-session` 指明令牌所属端，`x-access` 指明角色，`x-permission` 指明操作权限。令牌中的身份信息用于识别会话，权限以服务端当前角色及授权为准。

| 身份 | accountType | 登录方式 | 数据范围 |
| --- | ---: | --- | --- |
| 普通用户 | 2 | [用户端邮箱验证码](auth.md#用户端验证码登录) | 公开内容，本人的资料、申请、学习、报名、购物、订单和会话 |
| 商家 | 3 | [用户端邮箱验证码](auth.md#用户端验证码登录) | 继承普通用户的用户端能力，按权限管理自家商品、订单、售后和经营数据 |
| 管理员 | 1 | [后台账号登录](auth.md#管理员登录) | 按权限管理账号、入驻审批、平台内容和经营业务 |

普通用户[申请入驻](merchants.md#提交入驻申请)后，由管理员[审批](merchants.md#审批商家入驻)。通过时保留账号 ID 和有效用户端会话。个人中心刷新[本人资料](auth.md#本人资料)，收到 `accountType=3` 后显示「商家工作台」。工作台继续携带用户端令牌，后端每次请求校验最新角色和经营数据归属。

受保护的 `/app` 接口接受用户端令牌，当前账号类型须为 2 或 3，并满足接口的身份和归属要求。`/merchant` 接口接受用户端令牌，当前账号类型须为 3。`/admin` 受保护接口接受管理端令牌，当前账号类型须为 1。退出登录和文件等公共保护接口接受两个端的令牌，并按当前身份校验资源归属。无有效会话返回 401，已登录但端、角色或权限不符返回 403。

## 请求参数约定

- `Path` 是路径占位符，`Query` 是查询参数，`Header` 是请求头，`Body` 是 JSON 请求体，`Form` 用于文件上传。请求字段名区分大小写。条件必填项按说明中的业务条件判断。
- 数据库主键和外键在 JSON 中使用十进制字符串，例如 `"1001"`。金额使用两位小数的元字符串，例如 `"128.00"`。日期用 `2026-12-19`，时间用带偏移的 ISO 8601 格式，例如 `2026-12-19T09:30:00+08:00`。
- 分页从 `page=1` 开始，`pageSize` 默认 10，范围为 1 至 100。多个条件同时生效，`keyword` 模糊匹配。排序值相同时按 ID 保持稳定顺序。

## 成功响应

普通 JSON 接口成功时返回 HTTP 200，沿用 [Result 统一返回类](../../cultural_heritage/common/src/main/java/com/culturalheritage/result/Result.java)。**业务数据读取 `data`，提示信息读取 `msg`。**

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | integer | 是 | 否 | 成功为 1 |
| `msg` | string | 是 | 是 | 提示信息，现有成功方法默认返回 null |
| `data` | 接口指定类型 | 是 | 按接口 | `Result.success(value)` 返回业务数据，`Result.success()` 返回 null |

“是否必须”表示响应中是否必须出现这个键。“可为 null”表示该键存在时能否取空值。条件必填项在条件满足时必须返回有效值，其他情况下可按表格说明省略或返回 null。例如成功响应中的 `msg` 必须出现，值可以为 `null`。`data.records[].id` 表示当前页中每条记录的 ID。

分页接口返回 `Result<PageResult>`。[PageResult](../../cultural_heritage/common/src/main/java/com/culturalheritage/result/PageResult.java) 只包含总记录数 `total` 和当前页数组 `records`，页码和每页条数由前端保留。没有匹配记录时返回空数组。

```json
{
  "code": 1,
  "msg": null,
  "data": {
    "total": 0,
    "records": []
  }
}
```

[AI 流式回答](ai.md#发送消息并接收流式回答)成功时按 SSE 事件发送数据，[私有文件访问](files.md#私有文件访问)成功时直接返回文件流。建立流前发生的错误按下节返回。

## 失败响应

使用 `Result.error(msg)`。三个字段都必须出现，`code` 为 0，`msg` 为错误提示，`data` 为 null。前端根据 HTTP 状态区分失败原因。

| HTTP 状态 | 含义 |
| --- | --- |
| 400 | 请求参数错误 |
| 401 | 未登录或令牌失效 |
| 403 | 无操作权限或资源不属于当前账号 |
| 404 | 资源不存在 |
| 409 | 业务冲突，例如重复提交待审申请 |
| 429 | 请求过于频繁 |
| 500 | 服务异常 |

```json
{
  "code": 0,
  "msg": "已有待审核的入驻申请",
  "data": null
}
```

## Java 模型

- [DTO 请求模型](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/dto) 对应请求体和查询条件。单独的路径参数、请求头和上传表单在接口表中单列。
- [VO 返回模型](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo) 对应 `data`、数组元素或事件数据。返回给前端的字段按接口选取，密码和验证码不随账号资料返回。
- [Entity 数据库实体](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity) 与原版 SQL 一表一类。实体中的 ID 和金额分别使用 `Long`、`BigDecimal`。服务端负责在实体与接口字段间转换。

| 业务 | 数据表与对应实体源码 |
| --- | --- |
| 账号与权限 | [`sys_user`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/SysUser.java) · [`sys_role`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/SysRole.java) · [`sys_menu`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/SysMenu.java) · [`sys_role_menu`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/SysRoleMenu.java) |
| 商家入驻 | [`merchant_application`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/MerchantApplication.java) |
| 作品与传承人 | [`heritage_work`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/HeritageWork.java) · [`heritage_media`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/HeritageMedia.java) · [`inheritor`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/Inheritor.java) · [`inheritor_work`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/InheritorWork.java) |
| 活动报名 | [`activity`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/Activity.java) · [`activity_registration`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/ActivityRegistration.java) |
| 课程学习 | [`course`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/Course.java) · [`course_chapter`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/CourseChapter.java) · [`study_record`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/StudyRecord.java) |
| 商品与评价 | [`product_category`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/ProductCategory.java) · [`product`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/Product.java) · [`product_favorite`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/ProductFavorite.java) · [`product_review`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/ProductReview.java) |
| 地址与交易 | [`user_address`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/UserAddress.java) · [`cart_item`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/CartItem.java) · [`shop_order`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/ShopOrder.java) · [`order_item`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/OrderItem.java) · [`after_sale`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/AfterSale.java) |
| AI 问答 | [`ai_conversation`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/AiConversation.java) · [`ai_message`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/entity/AiMessage.java) |

本版覆盖入驻审核及整单售后。手册涉及的独立文化认证、历史违规记录、留言沟通和独立合规仲裁尚需确认数据来源与流程，暂未单列接口。

## 按路径检索

### 注册、登录与个人中心

| Method | Path | 接口详情 | 访问范围 |
| --- | --- | --- | --- |
| POST | `/api/v1/auth/codes` | [发送邮箱验证码](auth.md#发送邮箱验证码) | 公开 |
| GET | `/api/v1/auth/captcha` | [管理员图形验证码](auth.md#管理员图形验证码) | 公开 |
| POST | `/api/v1/auth/register` | [注册](auth.md#注册) | 公开 |
| POST | `/api/v1/auth/login` | [用户端验证码登录](auth.md#用户端验证码登录) | 公开 |
| POST | `/api/v1/admin/auth/login` | [管理员登录](auth.md#管理员登录) | 公开 |
| POST | `/api/v1/auth/logout` | [退出登录](auth.md#退出登录) | 三端登录账号 |
| GET | `/api/v1/app/profile` | [本人资料](auth.md#本人资料) | 普通用户、商家 |
| GET | `/api/v1/admin/profile` | [管理员本人资料](auth.md#管理员本人资料) | 管理员 |
| PUT | `/api/v1/app/profile` | [修改资料](auth.md#修改资料) | 普通用户、商家 |
| PUT | `/api/v1/admin/profile` | [管理员修改资料](auth.md#管理员修改资料) | 管理员 |
| PUT | `/api/v1/app/profile/avatar` | [修改头像](auth.md#修改头像) | 普通用户、商家 |
| PUT | `/api/v1/admin/profile/avatar` | [管理员修改头像](auth.md#管理员修改头像) | 管理员 |
| PUT | `/api/v1/app/profile/password` | [修改密码](auth.md#修改密码) | 普通用户、商家 |
| PUT | `/api/v1/admin/profile/password` | [管理员修改密码](auth.md#管理员修改密码) | 管理员 |

### 菜单、角色与账号管理

| Method | Path | 接口详情 | 访问范围 |
| --- | --- | --- | --- |
| GET | `/api/v1/admin/menus/me` | [当前权限菜单](access.md#当前权限菜单) | 管理员 |
| GET | `/api/v1/merchant/menus/me` | [商家当前权限菜单](access.md#商家当前权限菜单) | 商家 |
| GET | `/api/v1/admin/menus` | [完整菜单树](access.md#完整菜单树) | 管理员 |
| GET | `/api/v1/admin/roles` | [角色分页](access.md#角色分页) | 管理员 |
| POST | `/api/v1/admin/roles` | [添加角色](access.md#添加角色) | 管理员 |
| GET | `/api/v1/admin/roles/{roleId}/menus` | [已选菜单](access.md#已选菜单) | 管理员 |
| PUT | `/api/v1/admin/roles/{roleId}/menus` | [更新角色菜单](access.md#更新角色菜单) | 管理员 |
| GET | `/api/v1/admin/users` | [账号分页](access.md#账号分页) | 管理员 |
| POST | `/api/v1/admin/users` | [添加普通用户](access.md#添加普通用户) | 管理员 |
| GET | `/api/v1/admin/users/{userId}` | [账号详情](access.md#账号详情) | 管理员 |
| PUT | `/api/v1/admin/users/{userId}/status` | [切换账号状态](access.md#切换账号状态) | 管理员 |

### 商家入驻与商家管理

| Method | Path | 接口详情 | 访问范围 |
| --- | --- | --- | --- |
| POST | `/api/v1/app/merchant-applications` | [提交入驻申请](merchants.md#提交入驻申请) | 普通用户 |
| GET | `/api/v1/app/merchant-applications` | [本人入驻申请](merchants.md#本人入驻申请) | 登录用户（本人） |
| GET | `/api/v1/admin/merchant-applications` | [入驻申请分页](merchants.md#入驻申请分页) | 管理员 |
| GET | `/api/v1/admin/merchant-applications/{applicationId}` | [申请详情](merchants.md#申请详情) | 管理员 |
| PUT | `/api/v1/admin/merchant-applications/{applicationId}/review` | [审批商家入驻](merchants.md#审批商家入驻) | 管理员 |
| GET | `/api/v1/admin/merchants` | [商家分页](merchants.md#商家分页) | 管理员 |
| GET | `/api/v1/admin/merchants/{merchantId}` | [商家详情](merchants.md#商家详情) | 管理员 |
| PUT | `/api/v1/admin/merchants/{merchantId}` | [修改商家](merchants.md#修改商家) | 管理员 |
| PUT | `/api/v1/admin/merchants/{merchantId}/status` | [切换商家状态](merchants.md#切换商家状态) | 管理员 |

### 首页、非遗作品与媒体

| Method | Path | 接口详情 | 访问范围 |
| --- | --- | --- | --- |
| GET | `/api/v1/app/home` | [首页精选](heritage.md#首页精选) | 公开 |
| GET | `/api/v1/app/works` | [公开作品分页](heritage.md#公开作品分页) | 公开 |
| GET | `/api/v1/app/works/{workId}` | [公开作品详情](heritage.md#公开作品详情) | 公开 |
| GET | `/api/v1/admin/works` | [作品分页](heritage.md#作品分页) | 管理员 |
| POST | `/api/v1/admin/works` | [新增作品](heritage.md#新增作品) | 管理员 |
| GET | `/api/v1/admin/works/{workId}` | [作品详情](heritage.md#作品详情) | 管理员 |
| PUT | `/api/v1/admin/works/{workId}` | [修改作品](heritage.md#修改作品) | 管理员 |
| DELETE | `/api/v1/admin/works/{workId}` | [删除作品](heritage.md#删除作品) | 管理员 |
| PUT | `/api/v1/admin/works/{workId}/status` | [作品状态流转](heritage.md#作品状态流转) | 管理员 |
| POST | `/api/v1/admin/works/{workId}/media` | [添加作品媒体](heritage.md#添加作品媒体) | 管理员 |
| PUT | `/api/v1/admin/works/{workId}/media/{mediaId}` | [修改媒体](heritage.md#修改媒体) | 管理员 |
| DELETE | `/api/v1/admin/works/{workId}/media/{mediaId}` | [移除媒体](heritage.md#移除媒体) | 管理员 |

### 传承人与作品关联

| Method | Path | 接口详情 | 访问范围 |
| --- | --- | --- | --- |
| GET | `/api/v1/app/inheritors` | [公开传承人分页](inheritors.md#公开传承人分页) | 公开 |
| GET | `/api/v1/app/inheritors/{inheritorId}` | [公开传承人详情](inheritors.md#公开传承人详情) | 公开 |
| GET | `/api/v1/admin/inheritors` | [传承人分页](inheritors.md#传承人分页) | 管理员 |
| POST | `/api/v1/admin/inheritors` | [新增传承人](inheritors.md#新增传承人) | 管理员 |
| GET | `/api/v1/admin/inheritors/{inheritorId}` | [传承人详情](inheritors.md#传承人详情) | 管理员 |
| PUT | `/api/v1/admin/inheritors/{inheritorId}` | [修改传承人](inheritors.md#修改传承人) | 管理员 |
| DELETE | `/api/v1/admin/inheritors/{inheritorId}` | [删除传承人](inheritors.md#删除传承人) | 管理员 |
| PUT | `/api/v1/admin/inheritors/{inheritorId}/works` | [设置关联作品](inheritors.md#设置关联作品) | 管理员 |

### 活动、报名与签到

| Method | Path | 接口详情 | 访问范围 |
| --- | --- | --- | --- |
| GET | `/api/v1/app/activities` | [公开活动分页](activities.md#公开活动分页) | 公开 |
| GET | `/api/v1/app/activities/{activityId}` | [公开活动详情](activities.md#公开活动详情) | 公开 |
| POST | `/api/v1/app/activities/{activityId}/registrations` | [提交活动报名](activities.md#提交活动报名) | 登录用户（本人） |
| GET | `/api/v1/app/registrations` | [本人报名记录](activities.md#本人报名记录) | 登录用户（本人） |
| GET | `/api/v1/admin/activities` | [活动分页](activities.md#活动分页) | 管理员 |
| POST | `/api/v1/admin/activities` | [新增活动](activities.md#新增活动) | 管理员 |
| GET | `/api/v1/admin/activities/{activityId}` | [活动详情](activities.md#活动详情) | 管理员 |
| PUT | `/api/v1/admin/activities/{activityId}` | [修改活动](activities.md#修改活动) | 管理员 |
| DELETE | `/api/v1/admin/activities/{activityId}` | [删除活动](activities.md#删除活动) | 管理员 |
| PUT | `/api/v1/admin/activities/{activityId}/status` | [更新活动状态](activities.md#更新活动状态) | 管理员 |
| GET | `/api/v1/admin/activities/{activityId}/registrations` | [报名分页](activities.md#报名分页) | 管理员 |
| PUT | `/api/v1/admin/registrations/{registrationId}/review` | [报名审核](activities.md#报名审核) | 管理员 |
| POST | `/api/v1/admin/registrations/{registrationId}/check-in` | [活动签到](activities.md#活动签到) | 管理员 |

### 课程、章节与学习记录

| Method | Path | 接口详情 | 访问范围 |
| --- | --- | --- | --- |
| GET | `/api/v1/app/courses` | [公开课程分页](courses.md#公开课程分页) | 公开 |
| GET | `/api/v1/app/courses/{courseId}` | [公开课程详情](courses.md#公开课程详情) | 公开 |
| GET | `/api/v1/app/courses/{courseId}/chapters` | [公开章节目录](courses.md#公开章节目录) | 公开 |
| GET | `/api/v1/app/courses/{courseId}/chapters/{chapterId}` | [公开章节详情](courses.md#公开章节详情) | 公开 |
| GET | `/api/v1/app/courses/{courseId}/study-record` | [本人学习记录](courses.md#本人学习记录) | 登录用户（本人） |
| PUT | `/api/v1/app/courses/{courseId}/study-record` | [保存学习记录](courses.md#保存学习记录) | 登录用户（本人） |
| GET | `/api/v1/admin/courses` | [课程分页](courses.md#课程分页) | 管理员 |
| POST | `/api/v1/admin/courses` | [新增课程](courses.md#新增课程) | 管理员 |
| GET | `/api/v1/admin/courses/{courseId}` | [课程详情](courses.md#课程详情) | 管理员 |
| PUT | `/api/v1/admin/courses/{courseId}` | [修改课程](courses.md#修改课程) | 管理员 |
| DELETE | `/api/v1/admin/courses/{courseId}` | [删除课程](courses.md#删除课程) | 管理员 |
| PUT | `/api/v1/admin/courses/{courseId}/status` | [切换课程状态](courses.md#切换课程状态) | 管理员 |
| GET | `/api/v1/admin/courses/{courseId}/chapters` | [章节分页](courses.md#章节分页) | 管理员 |
| POST | `/api/v1/admin/courses/{courseId}/chapters` | [新增章节](courses.md#新增章节) | 管理员 |
| GET | `/api/v1/admin/courses/{courseId}/chapters/{chapterId}` | [章节详情](courses.md#章节详情) | 管理员 |
| PUT | `/api/v1/admin/courses/{courseId}/chapters/{chapterId}` | [修改章节](courses.md#修改章节) | 管理员 |
| DELETE | `/api/v1/admin/courses/{courseId}/chapters/{chapterId}` | [删除章节](courses.md#删除章节) | 管理员 |

### 商品、分类与收藏

| Method | Path | 接口详情 | 访问范围 |
| --- | --- | --- | --- |
| GET | `/api/v1/app/product-categories` | [可用商品分类](products.md#可用商品分类) | 公开 |
| GET | `/api/v1/app/products` | [在售商品分页](products.md#在售商品分页) | 公开 |
| GET | `/api/v1/app/products/{productId}` | [在售商品详情](products.md#在售商品详情) | 公开 |
| GET | `/api/v1/app/favorites` | [收藏列表](products.md#收藏列表) | 登录用户（本人） |
| PUT | `/api/v1/app/favorites/{productId}` | [收藏](products.md#收藏) | 登录用户（本人） |
| DELETE | `/api/v1/app/favorites/{productId}` | [取消收藏](products.md#取消收藏) | 登录用户（本人） |
| GET | `/api/v1/admin/product-categories` | [商品分类分页](products.md#商品分类分页) | 管理员 |
| POST | `/api/v1/admin/product-categories` | [新增商品分类](products.md#新增商品分类) | 管理员 |
| GET | `/api/v1/admin/product-categories/{categoryId}` | [商品分类详情](products.md#商品分类详情) | 管理员 |
| PUT | `/api/v1/admin/product-categories/{categoryId}` | [修改商品分类](products.md#修改商品分类) | 管理员 |
| DELETE | `/api/v1/admin/product-categories/{categoryId}` | [删除商品分类](products.md#删除商品分类) | 管理员 |
| PUT | `/api/v1/admin/product-categories/{categoryId}/status` | [切换分类状态](products.md#切换分类状态) | 管理员 |
| GET | `/api/v1/admin/products` | [商品分页](products.md#商品分页) | 管理员 |
| GET | `/api/v1/merchant/products` | [商家商品分页](products.md#商家商品分页) | 商家 |
| POST | `/api/v1/admin/products` | [新增商品](products.md#新增商品) | 管理员 |
| POST | `/api/v1/merchant/products` | [商家新增商品](products.md#商家新增商品) | 商家 |
| GET | `/api/v1/admin/products/{productId}` | [商品详情](products.md#商品详情) | 管理员 |
| GET | `/api/v1/merchant/products/{productId}` | [商家商品详情](products.md#商家商品详情) | 商家 |
| PUT | `/api/v1/admin/products/{productId}` | [修改商品](products.md#修改商品) | 管理员 |
| PUT | `/api/v1/merchant/products/{productId}` | [商家修改商品](products.md#商家修改商品) | 商家 |
| DELETE | `/api/v1/admin/products/{productId}` | [删除商品](products.md#删除商品) | 管理员 |
| DELETE | `/api/v1/merchant/products/{productId}` | [商家删除商品](products.md#商家删除商品) | 商家 |
| PUT | `/api/v1/admin/products/{productId}/status` | [商品上下架](products.md#商品上下架) | 管理员 |
| PUT | `/api/v1/merchant/products/{productId}/status` | [商家商品上下架](products.md#商家商品上下架) | 商家 |
| PUT | `/api/v1/admin/products/{productId}/audit` | [审核商品](products.md#审核商品) | 管理员 |
| POST | `/api/v1/admin/products/{productId}/stock-adjustments` | [库存调整](products.md#库存调整) | 管理员 |
| POST | `/api/v1/merchant/products/{productId}/stock-adjustments` | [商家库存调整](products.md#商家库存调整) | 商家 |

### 收货地址与购物车

| Method | Path | 接口详情 | 访问范围 |
| --- | --- | --- | --- |
| GET | `/api/v1/app/addresses` | [本人地址](shopping.md#本人地址) | 登录用户（本人） |
| POST | `/api/v1/app/addresses` | [新增地址](shopping.md#新增地址) | 登录用户（本人） |
| GET | `/api/v1/app/addresses/{addressId}` | [地址详情](shopping.md#地址详情) | 登录用户（本人） |
| PUT | `/api/v1/app/addresses/{addressId}` | [修改地址](shopping.md#修改地址) | 登录用户（本人） |
| DELETE | `/api/v1/app/addresses/{addressId}` | [删除地址](shopping.md#删除地址) | 登录用户（本人） |
| PUT | `/api/v1/app/addresses/{addressId}/default` | [设为默认地址](shopping.md#设为默认地址) | 登录用户（本人） |
| GET | `/api/v1/app/cart-items` | [购物车分页](shopping.md#购物车分页) | 登录用户（本人） |
| POST | `/api/v1/app/cart-items` | [加入购物车](shopping.md#加入购物车) | 登录用户（本人） |
| PUT | `/api/v1/app/cart-items/{cartItemId}` | [修改购物车数量](shopping.md#修改购物车数量) | 登录用户（本人） |
| DELETE | `/api/v1/app/cart-items/{cartItemId}` | [删除购物车条目](shopping.md#删除购物车条目) | 登录用户（本人） |
| POST | `/api/v1/app/cart-items/batch-delete` | [批量删除购物车条目](shopping.md#批量删除购物车条目) | 登录用户（本人） |

### 结算、订单与售后

| Method | Path | 接口详情 | 访问范围 |
| --- | --- | --- | --- |
| POST | `/api/v1/app/orders/preview` | [结算预览](orders.md#结算预览) | 登录用户（本人） |
| POST | `/api/v1/app/orders` | [创建订单并按商家拆单](orders.md#创建订单并按商家拆单) | 登录用户（本人） |
| GET | `/api/v1/app/orders` | [我的订单分页](orders.md#我的订单分页) | 登录用户（本人） |
| GET | `/api/v1/app/orders/{orderId}` | [本人订单详情](orders.md#本人订单详情) | 登录用户（本人） |
| POST | `/api/v1/app/orders/{orderId}/pay` | [模拟支付](orders.md#模拟支付) | 登录用户（本人） |
| POST | `/api/v1/app/orders/{orderId}/cancel` | [取消订单](orders.md#取消订单) | 登录用户（本人） |
| POST | `/api/v1/app/orders/{orderId}/confirm` | [确认收货](orders.md#确认收货) | 登录用户（本人） |
| POST | `/api/v1/app/orders/{orderId}/after-sales` | [整单售后申请](orders.md#整单售后申请) | 登录用户（本人） |
| GET | `/api/v1/app/orders/{orderId}/after-sales` | [本人售后历史](orders.md#本人售后历史) | 登录用户（本人） |
| GET | `/api/v1/admin/orders` | [后台订单分页](orders.md#后台订单分页) | 管理员 |
| GET | `/api/v1/merchant/orders` | [商家订单分页](orders.md#商家订单分页) | 商家 |
| GET | `/api/v1/admin/orders/{orderId}` | [后台订单详情](orders.md#后台订单详情) | 管理员 |
| GET | `/api/v1/merchant/orders/{orderId}` | [商家订单详情](orders.md#商家订单详情) | 商家 |
| POST | `/api/v1/admin/orders/{orderId}/ship` | [发货](orders.md#发货) | 管理员 |
| POST | `/api/v1/merchant/orders/{orderId}/ship` | [商家发货](orders.md#商家发货) | 商家 |
| GET | `/api/v1/admin/orders/{orderId}/after-sales` | [后台售后历史](orders.md#后台售后历史) | 管理员 |
| GET | `/api/v1/merchant/orders/{orderId}/after-sales` | [商家售后历史](orders.md#商家售后历史) | 商家 |
| PUT | `/api/v1/admin/after-sales/{afterSaleId}/review` | [售后审核](orders.md#售后审核) | 管理员 |
| PUT | `/api/v1/merchant/after-sales/{afterSaleId}/review` | [商家售后审核](orders.md#商家售后审核) | 商家 |
| POST | `/api/v1/admin/after-sales/{afterSaleId}/resolve` | [售后办结](orders.md#售后办结) | 管理员 |
| POST | `/api/v1/merchant/after-sales/{afterSaleId}/resolve` | [商家售后办结](orders.md#商家售后办结) | 商家 |

### 商品评价

| Method | Path | 接口详情 | 访问范围 |
| --- | --- | --- | --- |
| GET | `/api/v1/app/products/{productId}/reviews` | [公开商品评价](reviews.md#公开商品评价) | 公开 |
| POST | `/api/v1/app/order-items/{orderItemId}/reviews` | [提交评价](reviews.md#提交评价) | 登录用户（本人） |
| GET | `/api/v1/admin/reviews` | [评价分页](reviews.md#评价分页) | 管理员 |
| GET | `/api/v1/merchant/reviews` | [商家评价分页](reviews.md#商家评价分页) | 商家 |
| GET | `/api/v1/admin/reviews/{reviewId}` | [评价详情](reviews.md#评价详情) | 管理员 |
| GET | `/api/v1/merchant/reviews/{reviewId}` | [商家评价详情](reviews.md#商家评价详情) | 商家 |
| DELETE | `/api/v1/admin/reviews/{reviewId}` | [软删除评价](reviews.md#软删除评价) | 管理员 |

### 数据看板

| Method | Path | 接口详情 | 访问范围 |
| --- | --- | --- | --- |
| GET | `/api/v1/admin/dashboard` | [经营汇总及每日趋势](dashboard.md#经营汇总及每日趋势) | 管理员 |
| GET | `/api/v1/merchant/dashboard` | [商家经营汇总及每日趋势](dashboard.md#商家经营汇总及每日趋势) | 商家 |

### AI 会话与流式问答

| Method | Path | 接口详情 | 访问范围 |
| --- | --- | --- | --- |
| GET | `/api/v1/app/conversations` | [会话分页](ai.md#会话分页) | 登录用户（本人） |
| POST | `/api/v1/app/conversations` | [新建会话](ai.md#新建会话) | 登录用户（本人） |
| GET | `/api/v1/app/conversations/{conversationId}/messages` | [消息历史](ai.md#消息历史) | 登录用户（本人） |
| POST | `/api/v1/app/conversations/{conversationId}/messages` | [发送消息并接收流式回答](ai.md#发送消息并接收流式回答) | 登录用户（本人） |
| DELETE | `/api/v1/app/conversations/{conversationId}` | [永久删除会话](ai.md#永久删除会话) | 登录用户（本人） |

### 文件上传与私有文件访问

| Method | Path | 接口详情 | 访问范围 |
| --- | --- | --- | --- |
| POST | `/api/v1/files` | [上传文件](files.md#上传文件) | 三端登录账号 |
| GET | `/api/v1/files/{fileId}` | [私有文件访问](files.md#私有文件访问) | 三端登录账号 |
