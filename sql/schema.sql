-- 非遗文化管理平台 | 25 张表，统一账号
-- MySQL 8.0.16+。请先选中空目标数据库，再执行整个文件。
-- 按外键依赖顺序建表，保留原版 cultural_heritage.sql 的表定义。
SET NAMES utf8mb4;

CREATE TABLE `activity`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '活动标题',
  `activity_type` tinyint NOT NULL COMMENT '1展演 2展览 3培训 4比赛',
  `cover_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面地址',
  `start_at` datetime NOT NULL COMMENT '开始时间',
  `end_at` datetime NOT NULL COMMENT '结束时间',
  `location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '活动地点',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '活动详情',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0草稿 1报名中 2进行中 3已结束',
  `is_deleted` tinyint NOT NULL DEFAULT 0 COMMENT '0正常 1逻辑删除',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_activity_status`(`is_deleted` ASC, `status` ASC, `activity_type` ASC, `start_at` ASC) USING BTREE,
  CONSTRAINT `activity_chk_1` CHECK (`activity_type` in (1,2,3,4)),
  CONSTRAINT `activity_chk_2` CHECK (`status` in (0,1,2,3)),
  CONSTRAINT `activity_chk_3` CHECK (`is_deleted` in (0,1)),
  CONSTRAINT `activity_chk_4` CHECK (`end_at` > `start_at`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '非遗活动' ROW_FORMAT = Dynamic;

CREATE TABLE `inheritor`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '传承人ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '姓名',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '称号',
  `region` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '地区',
  `avatar_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像地址',
  `introduction` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '个人经历、技艺特点和传承故事',
  `is_deleted` tinyint NOT NULL DEFAULT 0 COMMENT '0正常 1逻辑删除',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_inheritor_region`(`region` ASC, `is_deleted` ASC) USING BTREE,
  CONSTRAINT `inheritor_chk_1` CHECK (`is_deleted` in (0,1))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '传承人档案' ROW_FORMAT = Dynamic;

CREATE TABLE `product_category`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '0禁用 1启用',
  `is_deleted` tinyint NOT NULL DEFAULT 0 COMMENT '0正常 1逻辑删除',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_product_category_name`(`name` ASC) USING BTREE,
  CONSTRAINT `product_category_chk_1` CHECK (`status` in (0,1)),
  CONSTRAINT `product_category_chk_2` CHECK (`is_deleted` in (0,1))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文创商品分类' ROW_FORMAT = Dynamic;

CREATE TABLE `sys_menu`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '父菜单ID，顶层为空',
  `menu_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '菜单唯一编码',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '菜单名称',
  `menu_type` tinyint NOT NULL COMMENT '1目录 2页面 3操作权限',
  `route_path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '前端路由路径',
  `permission_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '后端权限标识',
  `sort_order` int NOT NULL DEFAULT 0 COMMENT '同级顺序',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '0停用 1启用',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_menu_code`(`menu_code` ASC) USING BTREE,
  UNIQUE INDEX `uk_menu_permission`(`permission_code` ASC) USING BTREE,
  INDEX `idx_menu_parent_sort`(`parent_id` ASC, `sort_order` ASC) USING BTREE,
  CONSTRAINT `fk_menu_parent` FOREIGN KEY (`parent_id`) REFERENCES `sys_menu` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `sys_menu_chk_1` CHECK (`menu_type` in (1,2,3)),
  CONSTRAINT `sys_menu_chk_2` CHECK (`status` in (0,1)),
  CONSTRAINT `sys_menu_chk_3` CHECK (`sort_order` >= 0)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜单树及可分配权限' ROW_FORMAT = Dynamic;

CREATE TABLE `sys_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色唯一编码',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称',
  `account_type` tinyint NOT NULL COMMENT '账号类型 1管理员 2普通用户 3商家',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '0禁用 1启用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_code`(`role_code` ASC) USING BTREE,
  CONSTRAINT `sys_role_chk_1` CHECK (`account_type` in (1,2,3)),
  CONSTRAINT `sys_role_chk_2` CHECK (`status` in (0,1))
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统角色' ROW_FORMAT = Dynamic;

CREATE TABLE `sys_role_menu`  (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`, `menu_id`) USING BTREE,
  INDEX `fk_role_menu_menu`(`menu_id` ASC) USING BTREE,
  CONSTRAINT `fk_role_menu_menu` FOREIGN KEY (`menu_id`) REFERENCES `sys_menu` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_role_menu_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色菜单与权限关联' ROW_FORMAT = Dynamic;

CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '所属角色，账号类型从角色获取',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '登录用户名',
  `password_hash` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码哈希，例如BCrypt',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `avatar_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像地址',
  `email` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱，统一小写',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号，统一格式',
  `gender` tinyint NOT NULL DEFAULT 0 COMMENT '0未知 1男 2女',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '-1封禁 0未激活 1正常',
  `is_deleted` tinyint NOT NULL DEFAULT 0 COMMENT '0正常 1逻辑删除',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `uk_email`(`email` ASC) USING BTREE,
  UNIQUE INDEX `uk_phone`(`phone` ASC) USING BTREE,
  INDEX `idx_user_role_status`(`role_id` ASC, `status` ASC, `is_deleted` ASC, `created_at` ASC) USING BTREE,
  CONSTRAINT `fk_user_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `sys_user_chk_1` CHECK (`gender` in (0,1,2)),
  CONSTRAINT `sys_user_chk_2` CHECK (`status` in (-(1),0,1)),
  CONSTRAINT `sys_user_chk_3` CHECK (`is_deleted` in (0,1))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '统一账号，含普通用户、商家及管理员' ROW_FORMAT = Dynamic;

CREATE TABLE `user_address`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '地址ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `recipient` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '收货人',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '收货联系电话',
  `province` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '省份',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '城市',
  `district` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '区县',
  `detail` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '详细地址',
  `is_default` tinyint NOT NULL DEFAULT 0 COMMENT '0普通 1默认地址',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_address_user_default`(`user_id` ASC, `is_default` ASC) USING BTREE,
  CONSTRAINT `fk_address_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `user_address_chk_1` CHECK (`is_default` in (0,1))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户常用收货地址' ROW_FORMAT = Dynamic;

CREATE TABLE `activity_registration`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '报名ID',
  `activity_id` bigint NOT NULL COMMENT '活动ID',
  `user_id` bigint NOT NULL COMMENT '报名用户ID',
  `contact_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '报名时填写的姓名',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '报名时填写的电话',
  `review_status` tinyint NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2拒绝',
  `checked_in_at` datetime NULL DEFAULT NULL COMMENT '签到时间，为空表示未签到',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_activity_user`(`activity_id` ASC, `user_id` ASC) USING BTREE,
  INDEX `idx_registration_review`(`activity_id` ASC, `review_status` ASC, `created_at` ASC) USING BTREE,
  INDEX `fk_registration_user`(`user_id` ASC) USING BTREE,
  CONSTRAINT `fk_registration_activity` FOREIGN KEY (`activity_id`) REFERENCES `activity` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_registration_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `activity_registration_chk_1` CHECK (`review_status` in (0,1,2)),
  CONSTRAINT `activity_registration_chk_2` CHECK ((`checked_in_at` is null) or (`review_status` = 1))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '活动报名及签到' ROW_FORMAT = Dynamic;

CREATE TABLE `ai_conversation`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '会话ID',
  `user_id` bigint NOT NULL COMMENT '会话所属用户',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '新对话' COMMENT '会话标题',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最近会话更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_conversation_user_time`(`user_id` ASC, `updated_at` ASC, `id` ASC) USING BTREE,
  CONSTRAINT `fk_conversation_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI会话' ROW_FORMAT = Dynamic;

CREATE TABLE `ai_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `conversation_id` bigint NOT NULL COMMENT '会话ID',
  `role` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'user 用户 / assistant 智能助手',
  `content` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '对话消息正文',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_message_conversation`(`conversation_id` ASC, `id` ASC) USING BTREE,
  CONSTRAINT `fk_message_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `ai_conversation` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `ai_message_chk_1` CHECK (`role` in (_utf8mb4'user',_utf8mb4'assistant'))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI对话消息' ROW_FORMAT = Dynamic;

CREATE TABLE `course`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '课程ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '课程标题',
  `difficulty` tinyint NOT NULL DEFAULT 1 COMMENT '1入门 2中级 3高级',
  `cover_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '课程封面',
  `introduction` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '课程简介',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0未发布 1已发布',
  `created_by` bigint NOT NULL COMMENT '课程创建人ID',
  `is_deleted` tinyint NOT NULL DEFAULT 0 COMMENT '0正常 1逻辑删除',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_course_list`(`is_deleted` ASC, `status` ASC, `difficulty` ASC, `created_at` ASC) USING BTREE,
  INDEX `fk_course_creator`(`created_by` ASC) USING BTREE,
  CONSTRAINT `fk_course_creator` FOREIGN KEY (`created_by`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `course_chk_1` CHECK (`difficulty` in (1,2,3)),
  CONSTRAINT `course_chk_2` CHECK (`status` in (0,1)),
  CONSTRAINT `course_chk_3` CHECK (`is_deleted` in (0,1))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '在线课程' ROW_FORMAT = Dynamic;

CREATE TABLE `course_chapter`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '章节ID',
  `course_id` bigint NOT NULL COMMENT '所属课程ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '章节标题',
  `sort_order` int NOT NULL DEFAULT 0 COMMENT '章节顺序',
  `content` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '图文内容',
  `video_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '教学视频地址',
  `is_deleted` tinyint NOT NULL DEFAULT 0 COMMENT '0正常 1逻辑删除',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_chapter_course_id`(`course_id` ASC, `id` ASC) USING BTREE,
  INDEX `idx_chapter_course_sort`(`course_id` ASC, `is_deleted` ASC, `sort_order` ASC, `id` ASC) USING BTREE,
  CONSTRAINT `fk_chapter_course` FOREIGN KEY (`course_id`) REFERENCES `course` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `course_chapter_chk_1` CHECK (`sort_order` >= 0),
  CONSTRAINT `course_chapter_chk_2` CHECK (`is_deleted` in (0,1))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '课程章节，可同时包含图文及视频' ROW_FORMAT = Dynamic;

CREATE TABLE `heritage_work`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '作品ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '作品标题',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '非遗类别',
  `region` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属地区',
  `summary` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '作品摘要',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '详细介绍，含历史、艺术特色等',
  `cover_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面地址',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0草稿 1待审 2已发布 3下架',
  `created_by` bigint NOT NULL COMMENT '创建人ID',
  `published_at` datetime NULL DEFAULT NULL COMMENT '最近发布时间',
  `is_deleted` tinyint NOT NULL DEFAULT 0 COMMENT '0正常 1逻辑删除',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_work_publish`(`is_deleted` ASC, `status` ASC, `published_at` ASC, `id` ASC) USING BTREE,
  INDEX `idx_work_category`(`category` ASC, `is_deleted` ASC, `status` ASC) USING BTREE,
  INDEX `idx_work_region`(`region` ASC, `is_deleted` ASC, `status` ASC) USING BTREE,
  INDEX `idx_work_created`(`created_at` ASC) USING BTREE,
  INDEX `fk_work_creator`(`created_by` ASC) USING BTREE,
  CONSTRAINT `fk_work_creator` FOREIGN KEY (`created_by`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `heritage_work_chk_1` CHECK (`status` in (0,1,2,3)),
  CONSTRAINT `heritage_work_chk_2` CHECK (`is_deleted` in (0,1)),
  CONSTRAINT `heritage_work_chk_3` CHECK ((`status` <> 2) or (`published_at` is not null))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '非遗作品/项目' ROW_FORMAT = Dynamic;

CREATE TABLE `inheritor_work`  (
  `inheritor_id` bigint NOT NULL COMMENT '传承人ID',
  `work_id` bigint NOT NULL COMMENT '作品ID',
  PRIMARY KEY (`inheritor_id`, `work_id`) USING BTREE,
  INDEX `idx_inheritor_work_reverse`(`work_id` ASC, `inheritor_id` ASC) USING BTREE,
  CONSTRAINT `fk_iw_inheritor` FOREIGN KEY (`inheritor_id`) REFERENCES `inheritor` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_iw_work` FOREIGN KEY (`work_id`) REFERENCES `heritage_work` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '传承人与作品多对多关系' ROW_FORMAT = Dynamic;

CREATE TABLE `merchant_application`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `user_id` bigint NOT NULL COMMENT '申请人账号ID',
  `certification_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '认证名称或商家名称',
  `contact_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系人真实姓名',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '认证联系电话',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '入驻申请说明',
  `credential_urls` json NULL COMMENT '认证材料URL数组，可空',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2拒绝',
  `reviewer_id` bigint NULL DEFAULT NULL COMMENT '审核管理员ID',
  `reviewed_at` datetime NULL DEFAULT NULL COMMENT '审核时间',
  `reject_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '拒绝原因',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_application_user`(`user_id` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_application_status`(`status` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_application_phone`(`contact_phone` ASC) USING BTREE,
  INDEX `fk_application_reviewer`(`reviewer_id` ASC) USING BTREE,
  CONSTRAINT `fk_application_reviewer` FOREIGN KEY (`reviewer_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_application_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `merchant_application_chk_1` CHECK (`status` in (0,1,2)),
  CONSTRAINT `merchant_application_chk_2` CHECK ((`credential_urls` is null) or (json_type(`credential_urls`) = _utf8mb4'ARRAY')),
  CONSTRAINT `merchant_application_chk_3` CHECK ((`status` <> 2) or ((`reject_reason` is not null) and (char_length(trim(`reject_reason`)) > 0)))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商家入驻及审批历史' ROW_FORMAT = Dynamic;

CREATE TABLE `product`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `category_id` bigint NOT NULL COMMENT '商品分类ID',
  `merchant_id` bigint NOT NULL COMMENT '所有者账号ID，自营商品用管理员账号',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商品标题',
  `subtitle` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '副标题',
  `price` decimal(12, 2) NOT NULL COMMENT '单价，人民币元',
  `stock` int NOT NULL DEFAULT 0 COMMENT '当前可售库存',
  `cover_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商品封面地址',
  `images` json NULL COMMENT '商品图片URL有序数组，最多10张',
  `description` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '商品详情富文本',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0下架 1上架',
  `audit_status` tinyint NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2拒绝',
  `audit_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审核拒绝原因',
  `is_deleted` tinyint NOT NULL DEFAULT 0 COMMENT '0正常 1逻辑删除',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_product_category`(`category_id` ASC, `is_deleted` ASC, `status` ASC, `audit_status` ASC, `price` ASC) USING BTREE,
  INDEX `idx_product_merchant`(`merchant_id` ASC, `is_deleted` ASC, `status` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_product_stock`(`is_deleted` ASC, `stock` ASC) USING BTREE,
  CONSTRAINT `fk_product_category` FOREIGN KEY (`category_id`) REFERENCES `product_category` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_product_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `product_chk_1` CHECK (`price` > 0),
  CONSTRAINT `product_chk_2` CHECK (`stock` >= 0),
  CONSTRAINT `product_chk_3` CHECK (`status` in (0,1)),
  CONSTRAINT `product_chk_4` CHECK (`audit_status` in (0,1,2)),
  CONSTRAINT `product_chk_5` CHECK (`is_deleted` in (0,1)),
  CONSTRAINT `product_chk_6` CHECK ((`images` is null) or ((json_type(`images`) = _utf8mb4'ARRAY') and (json_length(`images`) <= 10))),
  CONSTRAINT `product_chk_7` CHECK ((`status` = 0) or ((`audit_status` = 1) and (`is_deleted` = 0))),
  CONSTRAINT `product_chk_8` CHECK ((`audit_status` <> 2) or ((`audit_remark` is not null) and (char_length(trim(`audit_remark`)) > 0)))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文创商品，单规格' ROW_FORMAT = Dynamic;

CREATE TABLE `product_favorite`  (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `product_id` bigint NOT NULL COMMENT '收藏商品ID',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`user_id`, `product_id`) USING BTREE,
  INDEX `idx_favorite_time`(`user_id` ASC, `created_at` ASC, `product_id` ASC) USING BTREE,
  INDEX `fk_favorite_product`(`product_id` ASC) USING BTREE,
  CONSTRAINT `fk_favorite_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '我的商品收藏' ROW_FORMAT = Dynamic;

CREATE TABLE `shop_order`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '唯一业务订单号',
  `buyer_id` bigint NOT NULL COMMENT '下单用户ID',
  `merchant_id` bigint NOT NULL COMMENT '订单所属商家ID',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0待支付 1已支付 2已发货 3已完成 4已关闭',
  `total_amount` decimal(14, 2) NOT NULL COMMENT '订单商品总额',
  `paid_amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '原始实际支付金额',
  `refunded_amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '实际已退金额',
  `payment_method` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '支付方式',
  `recipient` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '下单时收货人',
  `recipient_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '下单时收货电话',
  `recipient_address` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '下单时完整收货地址',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '买家订单备注',
  `logistics_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '物流单号',
  `paid_at` datetime NULL DEFAULT NULL COMMENT '支付成功时间',
  `shipped_at` datetime NULL DEFAULT NULL COMMENT '发货时间',
  `completed_at` datetime NULL DEFAULT NULL COMMENT '确认收货时间',
  `closed_at` datetime NULL DEFAULT NULL COMMENT '关闭时间',
  `refunded_at` datetime NULL DEFAULT NULL COMMENT '整单退款成功时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no`(`order_no` ASC) USING BTREE,
  INDEX `idx_order_buyer`(`buyer_id` ASC, `status` ASC, `created_at` ASC, `id` ASC) USING BTREE,
  INDEX `idx_order_merchant`(`merchant_id` ASC, `status` ASC, `created_at` ASC, `id` ASC) USING BTREE,
  INDEX `idx_order_status`(`status` ASC, `created_at` ASC, `id` ASC) USING BTREE,
  INDEX `idx_order_created`(`created_at` ASC) USING BTREE,
  INDEX `idx_order_paid`(`paid_at` ASC) USING BTREE,
  INDEX `idx_order_refunded`(`refunded_at` ASC) USING BTREE,
  CONSTRAINT `fk_order_buyer` FOREIGN KEY (`buyer_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_order_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `shop_order_chk_1` CHECK (`status` in (0,1,2,3,4)),
  CONSTRAINT `shop_order_chk_10` CHECK ((`status` <> 4) or ((`closed_at` is not null) and (`refunded_amount` = `paid_amount`))),
  CONSTRAINT `shop_order_chk_2` CHECK (`total_amount` > 0),
  CONSTRAINT `shop_order_chk_3` CHECK ((`paid_amount` >= 0) and (`paid_amount` <= `total_amount`)),
  CONSTRAINT `shop_order_chk_4` CHECK ((`refunded_amount` >= 0) and (`refunded_amount` <= `paid_amount`)),
  CONSTRAINT `shop_order_chk_5` CHECK (((`paid_at` is null) and (`paid_amount` = 0)) or ((`paid_at` is not null) and (`paid_amount` > 0))),
  CONSTRAINT `shop_order_chk_6` CHECK (((`refunded_at` is null) and (`refunded_amount` = 0)) or ((`refunded_at` is not null) and (`refunded_amount` = `paid_amount`) and (`refunded_amount` > 0))),
  CONSTRAINT `shop_order_chk_7` CHECK ((`status` not in (1,2,3)) or (`paid_at` is not null)),
  CONSTRAINT `shop_order_chk_8` CHECK ((`status` not in (2,3)) or ((`shipped_at` is not null) and (`logistics_no` is not null))),
  CONSTRAINT `shop_order_chk_9` CHECK ((`status` <> 3) or (`completed_at` is not null))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商城订单，单商家与整单退款' ROW_FORMAT = Dynamic;

CREATE TABLE `study_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '学习记录ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `last_chapter_id` bigint NOT NULL COMMENT '最后学习的章节',
  `position_seconds` int NOT NULL DEFAULT 0 COMMENT '视频续播位置，单位秒',
  `progress` tinyint NOT NULL DEFAULT 0 COMMENT '课程学习进度百分比',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后学习时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_study_user_course`(`user_id` ASC, `course_id` ASC) USING BTREE,
  INDEX `idx_study_history`(`user_id` ASC, `updated_at` ASC) USING BTREE,
  INDEX `fk_study_chapter`(`course_id` ASC, `last_chapter_id` ASC) USING BTREE,
  CONSTRAINT `fk_study_chapter` FOREIGN KEY (`course_id`, `last_chapter_id`) REFERENCES `course_chapter` (`course_id`, `id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_study_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `study_record_chk_1` CHECK (`progress` between 0 and 100),
  CONSTRAINT `study_record_chk_2` CHECK (`position_seconds` >= 0)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '每个用户每门课程一条续学记录' ROW_FORMAT = Dynamic;

CREATE TABLE `after_sale`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '售后申请ID',
  `order_id` bigint NOT NULL COMMENT '订单ID，申请人从订单获取',
  `service_type` tinyint NOT NULL COMMENT '1退款 2换货',
  `reason` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '申请说明',
  `evidence_urls` json NOT NULL COMMENT '买家凭证URL数组，1-3张',
  `review_status` tinyint NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2拒绝',
  `reviewer_id` bigint NULL DEFAULT NULL COMMENT '审核人ID',
  `reviewed_at` datetime NULL DEFAULT NULL COMMENT '审核时间',
  `reject_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '拒绝原因',
  `reject_evidence_urls` json NULL COMMENT '拒绝凭证URL数组，最多3张',
  `exchange_logistics_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '换货补发物流号',
  `resolved_at` datetime NULL DEFAULT NULL COMMENT '退款完成或换货办结时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_after_sale_order`(`order_id` ASC, `created_at` ASC, `id` ASC) USING BTREE,
  INDEX `idx_after_sale_review`(`review_status` ASC, `created_at` ASC) USING BTREE,
  INDEX `fk_after_sale_reviewer`(`reviewer_id` ASC) USING BTREE,
  CONSTRAINT `fk_after_sale_order` FOREIGN KEY (`order_id`) REFERENCES `shop_order` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_after_sale_reviewer` FOREIGN KEY (`reviewer_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `after_sale_chk_1` CHECK (`service_type` in (1,2)),
  CONSTRAINT `after_sale_chk_2` CHECK (`review_status` in (0,1,2)),
  CONSTRAINT `after_sale_chk_3` CHECK (char_length(trim(`reason`)) > 0),
  CONSTRAINT `after_sale_chk_4` CHECK ((json_type(`evidence_urls`) = _utf8mb4'ARRAY') and (json_length(`evidence_urls`) between 1 and 3)),
  CONSTRAINT `after_sale_chk_5` CHECK ((`reject_evidence_urls` is null) or ((json_type(`reject_evidence_urls`) = _utf8mb4'ARRAY') and (json_length(`reject_evidence_urls`) <= 3))),
  CONSTRAINT `after_sale_chk_6` CHECK ((`review_status` <> 2) or ((`reject_reason` is not null) and (char_length(trim(`reject_reason`)) > 0))),
  CONSTRAINT `after_sale_chk_7` CHECK ((`resolved_at` is null) or (`review_status` = 1)),
  CONSTRAINT `after_sale_chk_8` CHECK ((`exchange_logistics_no` is null) or ((`service_type` = 2) and (`review_status` = 1)))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单售后，可保留多次申请历史' ROW_FORMAT = Dynamic;

CREATE TABLE `cart_item`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '购物车条目ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `quantity` int NOT NULL DEFAULT 1 COMMENT '购买数量',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_cart_user_product`(`user_id` ASC, `product_id` ASC) USING BTREE,
  INDEX `idx_cart_user_time`(`user_id` ASC, `updated_at` ASC, `id` ASC) USING BTREE,
  INDEX `fk_cart_product`(`product_id` ASC) USING BTREE,
  CONSTRAINT `fk_cart_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_cart_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `cart_item_chk_1` CHECK (`quantity` > 0)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '购物车商品条目' ROW_FORMAT = Dynamic;

CREATE TABLE `heritage_media`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '媒体ID',
  `work_id` bigint NOT NULL COMMENT '作品ID',
  `media_type` tinyint NOT NULL COMMENT '1图片 2视频 3音频 4文档',
  `file_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '媒体地址',
  `sort_order` int NOT NULL DEFAULT 0 COMMENT '展示顺序',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_media_work_sort`(`work_id` ASC, `sort_order` ASC, `id` ASC) USING BTREE,
  CONSTRAINT `fk_media_work` FOREIGN KEY (`work_id`) REFERENCES `heritage_work` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `heritage_media_chk_1` CHECK (`media_type` in (1,2,3,4)),
  CONSTRAINT `heritage_media_chk_2` CHECK (`sort_order` >= 0)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '非遗作品多媒体' ROW_FORMAT = Dynamic;

CREATE TABLE `order_item`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单明细ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `product_title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '成交时商品名称快照',
  `product_cover` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '成交时商品封面快照',
  `unit_price` decimal(12, 2) NOT NULL COMMENT '成交时商品单价',
  `quantity` int NOT NULL COMMENT '成交数量',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_product`(`order_id` ASC, `product_id` ASC) USING BTREE,
  INDEX `idx_order_item_product`(`product_id` ASC, `order_id` ASC) USING BTREE,
  CONSTRAINT `fk_item_order` FOREIGN KEY (`order_id`) REFERENCES `shop_order` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_item_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `order_item_chk_1` CHECK (`unit_price` > 0),
  CONSTRAINT `order_item_chk_2` CHECK (`quantity` > 0)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单商品快照，明细小计按单价乘数量计算' ROW_FORMAT = Dynamic;

CREATE TABLE `product_review`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `order_item_id` bigint NOT NULL COMMENT '订单明细ID，订单、商品、作者均由明细关系取得',
  `rating` tinyint NOT NULL COMMENT '评分1-5星',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '富文本评价',
  `is_deleted` tinyint NOT NULL DEFAULT 0 COMMENT '0公开 1逻辑删除',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_review_order_item`(`order_item_id` ASC) USING BTREE,
  INDEX `idx_review_rating`(`rating` ASC, `is_deleted` ASC, `created_at` ASC) USING BTREE,
  CONSTRAINT `fk_review_item` FOREIGN KEY (`order_item_id`) REFERENCES `order_item` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `product_review_chk_1` CHECK (`rating` between 1 and 5),
  CONSTRAINT `product_review_chk_2` CHECK (`is_deleted` in (0,1))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商品评价，每条订单明细只能评价一次' ROW_FORMAT = Dynamic;
