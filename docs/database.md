# 数据库设计

依据最新 V2 建表文件，MySQL 8.0.16+，InnoDB，utf8mb4。共 25 张表；字段、默认值及约束以 [schema.sql](../sql/schema.sql) 为准。

在空数据库中依次执行 schema.sql、[seed.sql](../sql/seed.sql)。建表遇到同名表会报错，已有数据必须先核对结构并制定迁移方案。基础数据提供 3 类默认角色及 24 个菜单/操作节点，只在角色初建时授予初始权限。管理员账号由安全初始化流程创建。

## 表关系与设计要点

- 统一账号关联单角色；角色、菜单多对多。入驻审核保留历史。
- 作品有多个媒体，作品与传承人多对多；活动与用户通过报名表关联，课程含多个章节及每用户课程续学记录。
- 商品归属于分类及商家；收藏与购物车由联合唯一键保护；地址属于用户。
- 订单按商家拆分，订单明细与地址保存历史快照；售后和评价独立，展示状态推导见 [订单规格](specs/order.md)。
- AI 会话归属用户，永久删除会话时级联删除消息。

## 字段与约束

### 账号、角色与入驻（5 表）

#### sys_role — 系统角色

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 角色ID |
| `role_code` | `VARCHAR(50) NOT NULL` | 角色唯一编码 |
| `name` | `VARCHAR(50) NOT NULL` | 角色名称 |
| `account_type` | `TINYINT NOT NULL` | 账号类型 1管理员 2普通用户 3商家 |
| `status` | `TINYINT NOT NULL DEFAULT 1` | 0禁用 1启用 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `UNIQUE KEY uk_role_code (role_code)`
- `CHECK (account_type IN (1, 2, 3))`
- `CHECK (status IN (0, 1))`

#### sys_user — 统一账号，含普通用户、商家及管理员

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 用户ID |
| `role_id` | `BIGINT NOT NULL` | 所属角色，账号类型从角色获取 |
| `username` | `VARCHAR(50) NOT NULL` | 登录用户名 |
| `password_hash` | `VARCHAR(255) NOT NULL` | 密码哈希，例如BCrypt |
| `nickname` | `VARCHAR(50) NULL` | 昵称 |
| `real_name` | `VARCHAR(50) NULL` | 真实姓名 |
| `avatar_url` | `VARCHAR(512) NULL` | 头像地址 |
| `email` | `VARCHAR(128) NULL` | 邮箱，统一小写 |
| `phone` | `VARCHAR(20) NULL` | 手机号，统一格式 |
| `gender` | `TINYINT NOT NULL DEFAULT 0` | 0未知 1男 2女 |
| `status` | `TINYINT NOT NULL DEFAULT 1` | -1封禁 0未激活 1正常 |
| `is_deleted` | `TINYINT NOT NULL DEFAULT 0` | 0正常 1逻辑删除 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 注册时间 |
| `updated_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `UNIQUE KEY uk_username (username)`
- `UNIQUE KEY uk_email (email)`
- `UNIQUE KEY uk_phone (phone)`
- `KEY idx_user_role_status (role_id, status, is_deleted, created_at)`
- `CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES sys_role(id)`
- `CHECK (gender IN (0, 1, 2))`
- `CHECK (status IN (-1, 0, 1))`
- `CHECK (is_deleted IN (0, 1))`

#### sys_menu — 菜单树及可分配权限

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 菜单ID |
| `parent_id` | `BIGINT NULL` | 父菜单ID，顶层为空 |
| `menu_code` | `VARCHAR(64) NOT NULL` | 菜单唯一编码 |
| `name` | `VARCHAR(50) NOT NULL` | 菜单名称 |
| `menu_type` | `TINYINT NOT NULL` | 1目录 2页面 3操作权限 |
| `route_path` | `VARCHAR(200) NULL` | 前端路由路径 |
| `permission_code` | `VARCHAR(100) NULL` | 后端权限标识 |
| `sort_order` | `INT NOT NULL DEFAULT 0` | 同级顺序 |
| `status` | `TINYINT NOT NULL DEFAULT 1` | 0停用 1启用 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `UNIQUE KEY uk_menu_code (menu_code)`
- `UNIQUE KEY uk_menu_permission (permission_code)`
- `KEY idx_menu_parent_sort (parent_id, sort_order)`
- `CONSTRAINT fk_menu_parent FOREIGN KEY (parent_id) REFERENCES sys_menu(id)`
- `CHECK (menu_type IN (1, 2, 3))`
- `CHECK (status IN (0, 1))`
- `CHECK (sort_order >= 0)`

#### sys_role_menu — 角色菜单与权限关联

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `role_id` | `BIGINT NOT NULL` | 角色ID |
| `menu_id` | `BIGINT NOT NULL` | 菜单ID |

键、索引及检查约束

- `PRIMARY KEY (role_id, menu_id)`
- `CONSTRAINT fk_role_menu_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE`
- `CONSTRAINT fk_role_menu_menu FOREIGN KEY (menu_id) REFERENCES sys_menu(id) ON DELETE CASCADE`

#### merchant_application — 商家入驻及审批历史

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 申请ID |
| `user_id` | `BIGINT NOT NULL` | 申请人账号ID |
| `certification_name` | `VARCHAR(100) NOT NULL` | 认证名称或商家名称 |
| `contact_name` | `VARCHAR(50) NOT NULL` | 联系人真实姓名 |
| `contact_phone` | `VARCHAR(20) NOT NULL` | 认证联系电话 |
| `description` | `VARCHAR(1000) NULL` | 入驻申请说明 |
| `credential_urls` | `JSON NULL` | 认证材料URL数组，可空 |
| `status` | `TINYINT NOT NULL DEFAULT 0` | 0待审 1通过 2拒绝 |
| `reviewer_id` | `BIGINT NULL` | 审核管理员ID |
| `reviewed_at` | `DATETIME NULL` | 审核时间 |
| `reject_reason` | `VARCHAR(500) NULL` | 拒绝原因 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 申请时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `KEY idx_application_user (user_id, created_at)`
- `KEY idx_application_status (status, created_at)`
- `KEY idx_application_phone (contact_phone)`
- `CONSTRAINT fk_application_user FOREIGN KEY (user_id) REFERENCES sys_user(id)`
- `CONSTRAINT fk_application_reviewer FOREIGN KEY (reviewer_id) REFERENCES sys_user(id)`
- `CHECK (status IN (0, 1, 2))`
- `CHECK (credential_urls IS NULL OR JSON_TYPE(credential_urls) = 'ARRAY')`
- `CHECK (status <> 2 OR (reject_reason IS NOT NULL AND CHAR_LENGTH(TRIM(reject_reason)) > 0))`

### 非遗作品、媒体及传承人（4 表）

#### heritage_work — 非遗作品/项目

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 作品ID |
| `title` | `VARCHAR(200) NOT NULL` | 作品标题 |
| `category` | `VARCHAR(50) NOT NULL` | 非遗类别 |
| `region` | `VARCHAR(100) NULL` | 所属地区 |
| `summary` | `VARCHAR(500) NULL` | 作品摘要 |
| `content` | `TEXT NULL` | 详细介绍，含历史、艺术特色等 |
| `cover_url` | `VARCHAR(512) NULL` | 封面地址 |
| `status` | `TINYINT NOT NULL DEFAULT 0` | 0草稿 1待审 2已发布 3下架 |
| `created_by` | `BIGINT NOT NULL` | 创建人ID |
| `published_at` | `DATETIME NULL` | 最近发布时间 |
| `is_deleted` | `TINYINT NOT NULL DEFAULT 0` | 0正常 1逻辑删除 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `KEY idx_work_publish (is_deleted, status, published_at, id)`
- `KEY idx_work_category (category, is_deleted, status)`
- `KEY idx_work_region (region, is_deleted, status)`
- `KEY idx_work_created (created_at)`
- `CONSTRAINT fk_work_creator FOREIGN KEY (created_by) REFERENCES sys_user(id)`
- `CHECK (status IN (0, 1, 2, 3))`
- `CHECK (is_deleted IN (0, 1))`
- `CHECK (status <> 2 OR published_at IS NOT NULL)`

#### heritage_media — 非遗作品多媒体

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 媒体ID |
| `work_id` | `BIGINT NOT NULL` | 作品ID |
| `media_type` | `TINYINT NOT NULL` | 1图片 2视频 3音频 4文档 |
| `file_url` | `VARCHAR(512) NOT NULL` | 媒体地址 |
| `sort_order` | `INT NOT NULL DEFAULT 0` | 展示顺序 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `KEY idx_media_work_sort (work_id, sort_order, id)`
- `CONSTRAINT fk_media_work FOREIGN KEY (work_id) REFERENCES heritage_work(id) ON DELETE CASCADE`
- `CHECK (media_type IN (1, 2, 3, 4))`
- `CHECK (sort_order >= 0)`

#### inheritor — 传承人档案

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 传承人ID |
| `name` | `VARCHAR(50) NOT NULL` | 姓名 |
| `title` | `VARCHAR(100) NULL` | 称号 |
| `region` | `VARCHAR(100) NULL` | 地区 |
| `avatar_url` | `VARCHAR(512) NULL` | 头像地址 |
| `introduction` | `TEXT NULL` | 个人经历、技艺特点和传承故事 |
| `is_deleted` | `TINYINT NOT NULL DEFAULT 0` | 0正常 1逻辑删除 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `KEY idx_inheritor_region (region, is_deleted)`
- `CHECK (is_deleted IN (0, 1))`

#### inheritor_work — 传承人与作品多对多关系

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `inheritor_id` | `BIGINT NOT NULL` | 传承人ID |
| `work_id` | `BIGINT NOT NULL` | 作品ID |

键、索引及检查约束

- `PRIMARY KEY (inheritor_id, work_id)`
- `KEY idx_inheritor_work_reverse (work_id, inheritor_id)`
- `CONSTRAINT fk_iw_inheritor FOREIGN KEY (inheritor_id) REFERENCES inheritor(id) ON DELETE CASCADE`
- `CONSTRAINT fk_iw_work FOREIGN KEY (work_id) REFERENCES heritage_work(id) ON DELETE CASCADE`

### 活动与报名（2 表）

#### activity — 非遗活动

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 活动ID |
| `title` | `VARCHAR(200) NOT NULL` | 活动标题 |
| `activity_type` | `TINYINT NOT NULL` | 1展演 2展览 3培训 4比赛 |
| `cover_url` | `VARCHAR(512) NULL` | 封面地址 |
| `start_at` | `DATETIME NOT NULL` | 开始时间 |
| `end_at` | `DATETIME NOT NULL` | 结束时间 |
| `location` | `VARCHAR(255) NULL` | 活动地点 |
| `description` | `TEXT NULL` | 活动详情 |
| `status` | `TINYINT NOT NULL DEFAULT 0` | 0草稿 1报名中 2进行中 3已结束 |
| `is_deleted` | `TINYINT NOT NULL DEFAULT 0` | 0正常 1逻辑删除 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `KEY idx_activity_status (is_deleted, status, activity_type, start_at)`
- `CHECK (activity_type IN (1, 2, 3, 4))`
- `CHECK (status IN (0, 1, 2, 3))`
- `CHECK (is_deleted IN (0, 1))`
- `CHECK (end_at > start_at)`

#### activity_registration — 活动报名及签到

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 报名ID |
| `activity_id` | `BIGINT NOT NULL` | 活动ID |
| `user_id` | `BIGINT NOT NULL` | 报名用户ID |
| `contact_name` | `VARCHAR(50) NOT NULL` | 报名时填写的姓名 |
| `contact_phone` | `VARCHAR(20) NOT NULL` | 报名时填写的电话 |
| `review_status` | `TINYINT NOT NULL DEFAULT 0` | 0待审 1通过 2拒绝 |
| `checked_in_at` | `DATETIME NULL` | 签到时间，为空表示未签到 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 报名时间 |
| `updated_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `UNIQUE KEY uk_activity_user (activity_id, user_id)`
- `KEY idx_registration_review (activity_id, review_status, created_at)`
- `CONSTRAINT fk_registration_activity FOREIGN KEY (activity_id) REFERENCES activity(id)`
- `CONSTRAINT fk_registration_user FOREIGN KEY (user_id) REFERENCES sys_user(id)`
- `CHECK (review_status IN (0, 1, 2))`
- `CHECK (checked_in_at IS NULL OR review_status = 1)`

### 课程及学习记录（3 表）

#### course — 在线课程

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 课程ID |
| `title` | `VARCHAR(200) NOT NULL` | 课程标题 |
| `difficulty` | `TINYINT NOT NULL DEFAULT 1` | 1入门 2中级 3高级 |
| `cover_url` | `VARCHAR(512) NULL` | 课程封面 |
| `introduction` | `TEXT NULL` | 课程简介 |
| `status` | `TINYINT NOT NULL DEFAULT 0` | 0未发布 1已发布 |
| `created_by` | `BIGINT NOT NULL` | 课程创建人ID |
| `is_deleted` | `TINYINT NOT NULL DEFAULT 0` | 0正常 1逻辑删除 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `KEY idx_course_list (is_deleted, status, difficulty, created_at)`
- `CONSTRAINT fk_course_creator FOREIGN KEY (created_by) REFERENCES sys_user(id)`
- `CHECK (difficulty IN (1, 2, 3))`
- `CHECK (status IN (0, 1))`
- `CHECK (is_deleted IN (0, 1))`

#### course_chapter — 课程章节，可同时包含图文及视频

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 章节ID |
| `course_id` | `BIGINT NOT NULL` | 所属课程ID |
| `title` | `VARCHAR(200) NOT NULL` | 章节标题 |
| `sort_order` | `INT NOT NULL DEFAULT 0` | 章节顺序 |
| `content` | `MEDIUMTEXT NULL` | 图文内容 |
| `video_url` | `VARCHAR(512) NULL` | 教学视频地址 |
| `is_deleted` | `TINYINT NOT NULL DEFAULT 0` | 0正常 1逻辑删除 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `UNIQUE KEY uk_chapter_course_id (course_id, id)`
- `KEY idx_chapter_course_sort (course_id, is_deleted, sort_order, id)`
- `CONSTRAINT fk_chapter_course FOREIGN KEY (course_id) REFERENCES course(id)`
- `CHECK (sort_order >= 0)`
- `CHECK (is_deleted IN (0, 1))`

#### study_record — 每个用户每门课程一条续学记录

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 学习记录ID |
| `user_id` | `BIGINT NOT NULL` | 用户ID |
| `course_id` | `BIGINT NOT NULL` | 课程ID |
| `last_chapter_id` | `BIGINT NOT NULL` | 最后学习的章节 |
| `position_seconds` | `INT NOT NULL DEFAULT 0` | 视频续播位置，单位秒 |
| `progress` | `TINYINT NOT NULL DEFAULT 0` | 课程学习进度百分比 |
| `updated_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 最后学习时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `UNIQUE KEY uk_study_user_course (user_id, course_id)`
- `KEY idx_study_history (user_id, updated_at)`
- `CONSTRAINT fk_study_user FOREIGN KEY (user_id) REFERENCES sys_user(id)`
- `CONSTRAINT fk_study_chapter FOREIGN KEY (course_id, last_chapter_id) REFERENCES course_chapter(course_id, id)`
- `CHECK (progress BETWEEN 0 AND 100)`
- `CHECK (position_seconds >= 0)`

### 商品、分类及收藏（3 表）

#### product_category — 文创商品分类

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 分类ID |
| `name` | `VARCHAR(50) NOT NULL` | 分类名称 |
| `status` | `TINYINT NOT NULL DEFAULT 1` | 0禁用 1启用 |
| `is_deleted` | `TINYINT NOT NULL DEFAULT 0` | 0正常 1逻辑删除 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `UNIQUE KEY uk_product_category_name (name)`
- `CHECK (status IN (0, 1))`
- `CHECK (is_deleted IN (0, 1))`

#### product — 文创商品，单规格

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 商品ID |
| `category_id` | `BIGINT NOT NULL` | 商品分类ID |
| `merchant_id` | `BIGINT NOT NULL` | 所有者账号ID，自营商品用管理员账号 |
| `title` | `VARCHAR(200) NOT NULL` | 商品标题 |
| `subtitle` | `VARCHAR(255) NULL` | 副标题 |
| `price` | `DECIMAL(12,2) NOT NULL` | 单价，人民币元 |
| `stock` | `INT NOT NULL DEFAULT 0` | 当前可售库存 |
| `cover_url` | `VARCHAR(512) NULL` | 商品封面地址 |
| `images` | `JSON NULL` | 商品图片URL有序数组，最多10张 |
| `description` | `MEDIUMTEXT NULL` | 商品详情富文本 |
| `status` | `TINYINT NOT NULL DEFAULT 0` | 0下架 1上架 |
| `audit_status` | `TINYINT NOT NULL DEFAULT 0` | 0待审 1通过 2拒绝 |
| `audit_remark` | `VARCHAR(500) NULL` | 审核拒绝原因 |
| `is_deleted` | `TINYINT NOT NULL DEFAULT 0` | 0正常 1逻辑删除 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `KEY idx_product_category (category_id, is_deleted, status, audit_status, price)`
- `KEY idx_product_merchant (merchant_id, is_deleted, status, created_at)`
- `KEY idx_product_stock (is_deleted, stock)`
- `CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES product_category(id)`
- `CONSTRAINT fk_product_merchant FOREIGN KEY (merchant_id) REFERENCES sys_user(id)`
- `CHECK (price > 0)`
- `CHECK (stock >= 0)`
- `CHECK (status IN (0, 1))`
- `CHECK (audit_status IN (0, 1, 2))`
- `CHECK (is_deleted IN (0, 1))`
- `CHECK (images IS NULL OR (JSON_TYPE(images) = 'ARRAY' AND JSON_LENGTH(images) <= 10))`
- `CHECK (status = 0 OR (audit_status = 1 AND is_deleted = 0))`
- `CHECK (audit_status <> 2 OR (audit_remark IS NOT NULL AND CHAR_LENGTH(TRIM(audit_remark)) > 0))`

#### product_favorite — 我的商品收藏

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `user_id` | `BIGINT NOT NULL` | 用户ID |
| `product_id` | `BIGINT NOT NULL` | 收藏商品ID |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 收藏时间 |

键、索引及检查约束

- `PRIMARY KEY (user_id, product_id)`
- `KEY idx_favorite_time (user_id, created_at, product_id)`
- `CONSTRAINT fk_favorite_user FOREIGN KEY (user_id) REFERENCES sys_user(id)`
- `CONSTRAINT fk_favorite_product FOREIGN KEY (product_id) REFERENCES product(id)`

### 购物车和地址（2 表）

#### cart_item — 购物车商品条目

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 购物车条目ID |
| `user_id` | `BIGINT NOT NULL` | 用户ID |
| `product_id` | `BIGINT NOT NULL` | 商品ID |
| `quantity` | `INT NOT NULL DEFAULT 1` | 购买数量 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 加入时间 |
| `updated_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `UNIQUE KEY uk_cart_user_product (user_id, product_id)`
- `KEY idx_cart_user_time (user_id, updated_at, id)`
- `CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES sys_user(id)`
- `CONSTRAINT fk_cart_product FOREIGN KEY (product_id) REFERENCES product(id)`
- `CHECK (quantity > 0)`

#### user_address — 用户常用收货地址

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 地址ID |
| `user_id` | `BIGINT NOT NULL` | 用户ID |
| `recipient` | `VARCHAR(50) NOT NULL` | 收货人 |
| `phone` | `VARCHAR(20) NOT NULL` | 收货联系电话 |
| `province` | `VARCHAR(50) NOT NULL` | 省份 |
| `city` | `VARCHAR(50) NOT NULL` | 城市 |
| `district` | `VARCHAR(50) NOT NULL` | 区县 |
| `detail` | `VARCHAR(255) NOT NULL` | 详细地址 |
| `is_default` | `TINYINT NOT NULL DEFAULT 0` | 0普通 1默认地址 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `KEY idx_address_user_default (user_id, is_default)`
- `CONSTRAINT fk_address_user FOREIGN KEY (user_id) REFERENCES sys_user(id)`
- `CHECK (is_default IN (0, 1))`

### 订单、售后和评价（4 表）

#### shop_order — 商城订单，单商家与整单退款

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 订单ID |
| `order_no` | `VARCHAR(40) NOT NULL` | 唯一业务订单号 |
| `buyer_id` | `BIGINT NOT NULL` | 下单用户ID |
| `merchant_id` | `BIGINT NOT NULL` | 订单所属商家ID |
| `status` | `TINYINT NOT NULL DEFAULT 0` | 0待支付 1已支付 2已发货 3已完成 4已关闭 |
| `total_amount` | `DECIMAL(14,2) NOT NULL` | 订单商品总额 |
| `paid_amount` | `DECIMAL(14,2) NOT NULL DEFAULT 0` | 原始实际支付金额 |
| `refunded_amount` | `DECIMAL(14,2) NOT NULL DEFAULT 0` | 实际已退金额 |
| `payment_method` | `VARCHAR(32) NULL` | 支付方式 |
| `recipient` | `VARCHAR(50) NOT NULL` | 下单时收货人 |
| `recipient_phone` | `VARCHAR(20) NOT NULL` | 下单时收货电话 |
| `recipient_address` | `VARCHAR(512) NOT NULL` | 下单时完整收货地址 |
| `remark` | `VARCHAR(500) NULL` | 买家订单备注 |
| `logistics_no` | `VARCHAR(100) NULL` | 物流单号 |
| `paid_at` | `DATETIME NULL` | 支付成功时间 |
| `shipped_at` | `DATETIME NULL` | 发货时间 |
| `completed_at` | `DATETIME NULL` | 确认收货时间 |
| `closed_at` | `DATETIME NULL` | 关闭时间 |
| `refunded_at` | `DATETIME NULL` | 整单退款成功时间 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 下单时间 |
| `updated_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `UNIQUE KEY uk_order_no (order_no)`
- `KEY idx_order_buyer (buyer_id, status, created_at, id)`
- `KEY idx_order_merchant (merchant_id, status, created_at, id)`
- `KEY idx_order_status (status, created_at, id)`
- `KEY idx_order_created (created_at)`
- `KEY idx_order_paid (paid_at)`
- `KEY idx_order_refunded (refunded_at)`
- `CONSTRAINT fk_order_buyer FOREIGN KEY (buyer_id) REFERENCES sys_user(id)`
- `CONSTRAINT fk_order_merchant FOREIGN KEY (merchant_id) REFERENCES sys_user(id)`
- `CHECK (status IN (0, 1, 2, 3, 4))`
- `CHECK (total_amount > 0)`
- `CHECK (paid_amount >= 0 AND paid_amount <= total_amount)`
- `CHECK (refunded_amount >= 0 AND refunded_amount <= paid_amount)`
- `CHECK ((paid_at IS NULL AND paid_amount = 0) OR (paid_at IS NOT NULL AND paid_amount > 0))`
- `CHECK ((refunded_at IS NULL AND refunded_amount = 0) OR (refunded_at IS NOT NULL AND refunded_amount = paid_amount AND refunded_amount > 0))`
- `CHECK (status NOT IN (1, 2, 3) OR paid_at IS NOT NULL)`
- `CHECK (status NOT IN (2, 3) OR (shipped_at IS NOT NULL AND logistics_no IS NOT NULL))`
- `CHECK (status <> 3 OR completed_at IS NOT NULL)`
- `CHECK (status <> 4 OR (closed_at IS NOT NULL AND refunded_amount = paid_amount))`

#### order_item — 订单商品快照，明细小计按单价乘数量计算

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 订单明细ID |
| `order_id` | `BIGINT NOT NULL` | 订单ID |
| `product_id` | `BIGINT NOT NULL` | 商品ID |
| `product_title` | `VARCHAR(200) NOT NULL` | 成交时商品名称快照 |
| `product_cover` | `VARCHAR(512) NULL` | 成交时商品封面快照 |
| `unit_price` | `DECIMAL(12,2) NOT NULL` | 成交时商品单价 |
| `quantity` | `INT NOT NULL` | 成交数量 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `UNIQUE KEY uk_order_product (order_id, product_id)`
- `KEY idx_order_item_product (product_id, order_id)`
- `CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES shop_order(id)`
- `CONSTRAINT fk_item_product FOREIGN KEY (product_id) REFERENCES product(id)`
- `CHECK (unit_price > 0)`
- `CHECK (quantity > 0)`

#### after_sale — 订单售后，可保留多次申请历史

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 售后申请ID |
| `order_id` | `BIGINT NOT NULL` | 订单ID，申请人从订单获取 |
| `service_type` | `TINYINT NOT NULL` | 1退款 2换货 |
| `reason` | `VARCHAR(1000) NOT NULL` | 申请说明 |
| `evidence_urls` | `JSON NOT NULL` | 买家凭证URL数组，1-3张 |
| `review_status` | `TINYINT NOT NULL DEFAULT 0` | 0待审 1通过 2拒绝 |
| `reviewer_id` | `BIGINT NULL` | 审核人ID |
| `reviewed_at` | `DATETIME NULL` | 审核时间 |
| `reject_reason` | `VARCHAR(500) NULL` | 拒绝原因 |
| `reject_evidence_urls` | `JSON NULL` | 拒绝凭证URL数组，最多3张 |
| `exchange_logistics_no` | `VARCHAR(100) NULL` | 换货补发物流号 |
| `resolved_at` | `DATETIME NULL` | 退款完成或换货办结时间 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 申请时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `KEY idx_after_sale_order (order_id, created_at, id)`
- `KEY idx_after_sale_review (review_status, created_at)`
- `CONSTRAINT fk_after_sale_order FOREIGN KEY (order_id) REFERENCES shop_order(id)`
- `CONSTRAINT fk_after_sale_reviewer FOREIGN KEY (reviewer_id) REFERENCES sys_user(id)`
- `CHECK (service_type IN (1, 2))`
- `CHECK (review_status IN (0, 1, 2))`
- `CHECK (CHAR_LENGTH(TRIM(reason)) > 0)`
- `CHECK (JSON_TYPE(evidence_urls) = 'ARRAY' AND JSON_LENGTH(evidence_urls) BETWEEN 1 AND 3)`
- `CHECK (reject_evidence_urls IS NULL OR (JSON_TYPE(reject_evidence_urls) = 'ARRAY' AND JSON_LENGTH(reject_evidence_urls) <= 3))`
- `CHECK (review_status <> 2 OR (reject_reason IS NOT NULL AND CHAR_LENGTH(TRIM(reject_reason)) > 0))`
- `CHECK (resolved_at IS NULL OR review_status = 1)`
- `CHECK (exchange_logistics_no IS NULL OR (service_type = 2 AND review_status = 1))`

#### product_review — 商品评价，每条订单明细只能评价一次

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 评价ID |
| `order_item_id` | `BIGINT NOT NULL` | 订单明细ID，订单、商品、作者均由明细关系取得 |
| `rating` | `TINYINT NOT NULL` | 评分1-5星 |
| `content` | `TEXT NOT NULL` | 富文本评价 |
| `is_deleted` | `TINYINT NOT NULL DEFAULT 0` | 0公开 1逻辑删除 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 评价时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `UNIQUE KEY uk_review_order_item (order_item_id)`
- `KEY idx_review_rating (rating, is_deleted, created_at)`
- `CHECK (rating BETWEEN 1 AND 5)`
- `CHECK (is_deleted IN (0, 1))`
- `CONSTRAINT fk_review_item FOREIGN KEY (order_item_id) REFERENCES order_item(id)`

### AI 会话与消息（2 表）

#### ai_conversation — AI会话

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 会话ID |
| `user_id` | `BIGINT NOT NULL` | 会话所属用户 |
| `title` | `VARCHAR(100) NOT NULL DEFAULT '新对话'` | 会话标题 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 最近会话更新时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `KEY idx_conversation_user_time (user_id, updated_at, id)`
- `CONSTRAINT fk_conversation_user FOREIGN KEY (user_id) REFERENCES sys_user(id)`

#### ai_message — AI对话消息

| 字段 | 类型及约束 | 含义 |
|---|---|---|
| `id` | `BIGINT NOT NULL AUTO_INCREMENT` | 消息ID |
| `conversation_id` | `BIGINT NOT NULL` | 会话ID |
| `role` | `VARCHAR(16) NOT NULL` | user 用户 / assistant 智能助手 |
| `content` | `MEDIUMTEXT NOT NULL` | 对话消息正文 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 发送时间 |

键、索引及检查约束

- `PRIMARY KEY (id)`
- `KEY idx_message_conversation (conversation_id, id)`
- `CONSTRAINT fk_message_conversation FOREIGN KEY (conversation_id) REFERENCES ai_conversation(id) ON DELETE CASCADE`
- `CHECK (role IN ('user', 'assistant'))`
