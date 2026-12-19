-- 非遗文化管理平台 V2 | 仅创建25张业务表
-- MySQL 8.0.16+，请先在客户端选中目标数据库，再执行整个文件。
-- 建议目标库为空。已有同名旧表或数据时，先核对结构或迁移。
-- 本脚本不创建数据库、不切换数据库、不插入初始化数据、不删除旧表。
-- CREATE TABLE 遇到同名表会返回错误，避免将旧表当作新结构。
-- 若发生错误应停止执行，检查第一条错误。
SET NAMES utf8mb4;
CREATE TABLE sys_role (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    role_code VARCHAR(50) NOT NULL COMMENT '角色唯一编码',
    name VARCHAR(50) NOT NULL COMMENT '角色名称',
    account_type TINYINT NOT NULL COMMENT '账号类型 1管理员 2普通用户 3商家',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '0禁用 1启用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code),
    CHECK (account_type IN (1, 2, 3)),
    CHECK (status IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统角色';

CREATE TABLE sys_user (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '所属角色，账号类型从角色获取',
    username VARCHAR(50) NOT NULL COMMENT '登录用户名',
    password_hash VARCHAR(255) NOT NULL COMMENT '密码哈希，例如BCrypt',
    nickname VARCHAR(50) NULL COMMENT '昵称',
    real_name VARCHAR(50) NULL COMMENT '真实姓名',
    avatar_url VARCHAR(512) NULL COMMENT '头像地址',
    email VARCHAR(128) NULL COMMENT '邮箱，统一小写',
    phone VARCHAR(20) NULL COMMENT '手机号，统一格式',
    gender TINYINT NOT NULL DEFAULT 0 COMMENT '0未知 1男 2女',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '-1封禁 0未激活 1正常',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1逻辑删除',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email),
    UNIQUE KEY uk_phone (phone),
    KEY idx_user_role_status (role_id, status, is_deleted, created_at),
    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES sys_role(id),
    CHECK (gender IN (0, 1, 2)),
    CHECK (status IN (-1, 0, 1)),
    CHECK (is_deleted IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='统一账号，含普通用户、商家及管理员';

CREATE TABLE sys_menu (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    parent_id BIGINT NULL COMMENT '父菜单ID，顶层为空',
    menu_code VARCHAR(64) NOT NULL COMMENT '菜单唯一编码',
    name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    menu_type TINYINT NOT NULL COMMENT '1目录 2页面 3操作权限',
    route_path VARCHAR(200) NULL COMMENT '前端路由路径',
    permission_code VARCHAR(100) NULL COMMENT '后端权限标识',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '同级顺序',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '0停用 1启用',
    PRIMARY KEY (id),
    UNIQUE KEY uk_menu_code (menu_code),
    UNIQUE KEY uk_menu_permission (permission_code),
    KEY idx_menu_parent_sort (parent_id, sort_order),
    CONSTRAINT fk_menu_parent FOREIGN KEY (parent_id) REFERENCES sys_menu(id),
    CHECK (menu_type IN (1, 2, 3)),
    CHECK (status IN (0, 1)),
    CHECK (sort_order >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='菜单树及可分配权限';

CREATE TABLE sys_role_menu (
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (role_id, menu_id),
    CONSTRAINT fk_role_menu_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE,
    CONSTRAINT fk_role_menu_menu FOREIGN KEY (menu_id) REFERENCES sys_menu(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色菜单与权限关联';

CREATE TABLE merchant_application (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '申请ID',
    user_id BIGINT NOT NULL COMMENT '申请人账号ID',
    certification_name VARCHAR(100) NOT NULL COMMENT '认证名称或商家名称',
    contact_name VARCHAR(50) NOT NULL COMMENT '联系人真实姓名',
    contact_phone VARCHAR(20) NOT NULL COMMENT '认证联系电话',
    description VARCHAR(1000) NULL COMMENT '入驻申请说明',
    credential_urls JSON NULL COMMENT '认证材料URL数组，可空',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2拒绝',
    reviewer_id BIGINT NULL COMMENT '审核管理员ID',
    reviewed_at DATETIME NULL COMMENT '审核时间',
    reject_reason VARCHAR(500) NULL COMMENT '拒绝原因',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    PRIMARY KEY (id),
    KEY idx_application_user (user_id, created_at),
    KEY idx_application_status (status, created_at),
    KEY idx_application_phone (contact_phone),
    CONSTRAINT fk_application_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_application_reviewer FOREIGN KEY (reviewer_id) REFERENCES sys_user(id),
    CHECK (status IN (0, 1, 2)),
    CHECK (credential_urls IS NULL OR JSON_TYPE(credential_urls) = 'ARRAY'),
    CHECK (status <> 2 OR (reject_reason IS NOT NULL AND CHAR_LENGTH(TRIM(reject_reason)) > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商家入驻及审批历史';

CREATE TABLE heritage_work (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '作品ID',
    title VARCHAR(200) NOT NULL COMMENT '作品标题',
    category VARCHAR(50) NOT NULL COMMENT '非遗类别',
    region VARCHAR(100) NULL COMMENT '所属地区',
    summary VARCHAR(500) NULL COMMENT '作品摘要',
    content TEXT NULL COMMENT '详细介绍，含历史、艺术特色等',
    cover_url VARCHAR(512) NULL COMMENT '封面地址',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0草稿 1待审 2已发布 3下架',
    created_by BIGINT NOT NULL COMMENT '创建人ID',
    published_at DATETIME NULL COMMENT '最近发布时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1逻辑删除',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_work_publish (is_deleted, status, published_at, id),
    KEY idx_work_category (category, is_deleted, status),
    KEY idx_work_region (region, is_deleted, status),
    KEY idx_work_created (created_at),
    CONSTRAINT fk_work_creator FOREIGN KEY (created_by) REFERENCES sys_user(id),
    CHECK (status IN (0, 1, 2, 3)),
    CHECK (is_deleted IN (0, 1)),
    CHECK (status <> 2 OR published_at IS NOT NULL)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='非遗作品/项目';

CREATE TABLE heritage_media (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '媒体ID',
    work_id BIGINT NOT NULL COMMENT '作品ID',
    media_type TINYINT NOT NULL COMMENT '1图片 2视频 3音频 4文档',
    file_url VARCHAR(512) NOT NULL COMMENT '媒体地址',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '展示顺序',
    PRIMARY KEY (id),
    KEY idx_media_work_sort (work_id, sort_order, id),
    CONSTRAINT fk_media_work FOREIGN KEY (work_id) REFERENCES heritage_work(id) ON DELETE CASCADE,
    CHECK (media_type IN (1, 2, 3, 4)),
    CHECK (sort_order >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='非遗作品多媒体';

CREATE TABLE inheritor (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '传承人ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    title VARCHAR(100) NULL COMMENT '称号',
    region VARCHAR(100) NULL COMMENT '地区',
    avatar_url VARCHAR(512) NULL COMMENT '头像地址',
    introduction TEXT NULL COMMENT '个人经历、技艺特点和传承故事',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1逻辑删除',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_inheritor_region (region, is_deleted),
    CHECK (is_deleted IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='传承人档案';

CREATE TABLE inheritor_work (
    inheritor_id BIGINT NOT NULL COMMENT '传承人ID',
    work_id BIGINT NOT NULL COMMENT '作品ID',
    PRIMARY KEY (inheritor_id, work_id),
    KEY idx_inheritor_work_reverse (work_id, inheritor_id),
    CONSTRAINT fk_iw_inheritor FOREIGN KEY (inheritor_id) REFERENCES inheritor(id) ON DELETE CASCADE,
    CONSTRAINT fk_iw_work FOREIGN KEY (work_id) REFERENCES heritage_work(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='传承人与作品多对多关系';

CREATE TABLE activity (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '活动ID',
    title VARCHAR(200) NOT NULL COMMENT '活动标题',
    activity_type TINYINT NOT NULL COMMENT '1展演 2展览 3培训 4比赛',
    cover_url VARCHAR(512) NULL COMMENT '封面地址',
    start_at DATETIME NOT NULL COMMENT '开始时间',
    end_at DATETIME NOT NULL COMMENT '结束时间',
    location VARCHAR(255) NULL COMMENT '活动地点',
    description TEXT NULL COMMENT '活动详情',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0草稿 1报名中 2进行中 3已结束',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1逻辑删除',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_activity_status (is_deleted, status, activity_type, start_at),
    CHECK (activity_type IN (1, 2, 3, 4)),
    CHECK (status IN (0, 1, 2, 3)),
    CHECK (is_deleted IN (0, 1)),
    CHECK (end_at > start_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='非遗活动';

CREATE TABLE activity_registration (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '报名ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '报名用户ID',
    contact_name VARCHAR(50) NOT NULL COMMENT '报名时填写的姓名',
    contact_phone VARCHAR(20) NOT NULL COMMENT '报名时填写的电话',
    review_status TINYINT NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2拒绝',
    checked_in_at DATETIME NULL COMMENT '签到时间，为空表示未签到',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_activity_user (activity_id, user_id),
    KEY idx_registration_review (activity_id, review_status, created_at),
    CONSTRAINT fk_registration_activity FOREIGN KEY (activity_id) REFERENCES activity(id),
    CONSTRAINT fk_registration_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CHECK (review_status IN (0, 1, 2)),
    CHECK (checked_in_at IS NULL OR review_status = 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='活动报名及签到';

CREATE TABLE course (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '课程ID',
    title VARCHAR(200) NOT NULL COMMENT '课程标题',
    difficulty TINYINT NOT NULL DEFAULT 1 COMMENT '1入门 2中级 3高级',
    cover_url VARCHAR(512) NULL COMMENT '课程封面',
    introduction TEXT NULL COMMENT '课程简介',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0未发布 1已发布',
    created_by BIGINT NOT NULL COMMENT '课程创建人ID',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1逻辑删除',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_course_list (is_deleted, status, difficulty, created_at),
    CONSTRAINT fk_course_creator FOREIGN KEY (created_by) REFERENCES sys_user(id),
    CHECK (difficulty IN (1, 2, 3)),
    CHECK (status IN (0, 1)),
    CHECK (is_deleted IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='在线课程';

CREATE TABLE course_chapter (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '章节ID',
    course_id BIGINT NOT NULL COMMENT '所属课程ID',
    title VARCHAR(200) NOT NULL COMMENT '章节标题',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '章节顺序',
    content MEDIUMTEXT NULL COMMENT '图文内容',
    video_url VARCHAR(512) NULL COMMENT '教学视频地址',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1逻辑删除',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_chapter_course_id (course_id, id),
    KEY idx_chapter_course_sort (course_id, is_deleted, sort_order, id),
    CONSTRAINT fk_chapter_course FOREIGN KEY (course_id) REFERENCES course(id),
    CHECK (sort_order >= 0),
    CHECK (is_deleted IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程章节，可同时包含图文及视频';

CREATE TABLE study_record (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '学习记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    last_chapter_id BIGINT NOT NULL COMMENT '最后学习的章节',
    position_seconds INT NOT NULL DEFAULT 0 COMMENT '视频续播位置，单位秒',
    progress TINYINT NOT NULL DEFAULT 0 COMMENT '课程学习进度百分比',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后学习时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_study_user_course (user_id, course_id),
    KEY idx_study_history (user_id, updated_at),
    CONSTRAINT fk_study_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_study_chapter FOREIGN KEY (course_id, last_chapter_id) REFERENCES course_chapter(course_id, id),
    CHECK (progress BETWEEN 0 AND 100),
    CHECK (position_seconds >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='每个用户每门课程一条续学记录';

CREATE TABLE product_category (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '0禁用 1启用',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1逻辑删除',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_product_category_name (name),
    CHECK (status IN (0, 1)),
    CHECK (is_deleted IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文创商品分类';

CREATE TABLE product (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    category_id BIGINT NOT NULL COMMENT '商品分类ID',
    merchant_id BIGINT NOT NULL COMMENT '所有者账号ID，自营商品用管理员账号',
    title VARCHAR(200) NOT NULL COMMENT '商品标题',
    subtitle VARCHAR(255) NULL COMMENT '副标题',
    price DECIMAL(12,2) NOT NULL COMMENT '单价，人民币元',
    stock INT NOT NULL DEFAULT 0 COMMENT '当前可售库存',
    cover_url VARCHAR(512) NULL COMMENT '商品封面地址',
    images JSON NULL COMMENT '商品图片URL有序数组，最多10张',
    description MEDIUMTEXT NULL COMMENT '商品详情富文本',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0下架 1上架',
    audit_status TINYINT NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2拒绝',
    audit_remark VARCHAR(500) NULL COMMENT '审核拒绝原因',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1逻辑删除',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_product_category (category_id, is_deleted, status, audit_status, price),
    KEY idx_product_merchant (merchant_id, is_deleted, status, created_at),
    KEY idx_product_stock (is_deleted, stock),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES product_category(id),
    CONSTRAINT fk_product_merchant FOREIGN KEY (merchant_id) REFERENCES sys_user(id),
    CHECK (price > 0),
    CHECK (stock >= 0),
    CHECK (status IN (0, 1)),
    CHECK (audit_status IN (0, 1, 2)),
    CHECK (is_deleted IN (0, 1)),
    CHECK (images IS NULL OR (JSON_TYPE(images) = 'ARRAY' AND JSON_LENGTH(images) <= 10)),
    CHECK (status = 0 OR (audit_status = 1 AND is_deleted = 0)),
    CHECK (audit_status <> 2 OR (audit_remark IS NOT NULL AND CHAR_LENGTH(TRIM(audit_remark)) > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文创商品，单规格';

CREATE TABLE product_favorite (
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '收藏商品ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (user_id, product_id),
    KEY idx_favorite_time (user_id, created_at, product_id),
    CONSTRAINT fk_favorite_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_favorite_product FOREIGN KEY (product_id) REFERENCES product(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='我的商品收藏';

CREATE TABLE cart_item (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '购物车条目ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT NOT NULL DEFAULT 1 COMMENT '购买数量',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_cart_user_product (user_id, product_id),
    KEY idx_cart_user_time (user_id, updated_at, id),
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_cart_product FOREIGN KEY (product_id) REFERENCES product(id),
    CHECK (quantity > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='购物车商品条目';

CREATE TABLE user_address (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '地址ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    recipient VARCHAR(50) NOT NULL COMMENT '收货人',
    phone VARCHAR(20) NOT NULL COMMENT '收货联系电话',
    province VARCHAR(50) NOT NULL COMMENT '省份',
    city VARCHAR(50) NOT NULL COMMENT '城市',
    district VARCHAR(50) NOT NULL COMMENT '区县',
    detail VARCHAR(255) NOT NULL COMMENT '详细地址',
    is_default TINYINT NOT NULL DEFAULT 0 COMMENT '0普通 1默认地址',
    PRIMARY KEY (id),
    KEY idx_address_user_default (user_id, is_default),
    CONSTRAINT fk_address_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CHECK (is_default IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户常用收货地址';

CREATE TABLE shop_order (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(40) NOT NULL COMMENT '唯一业务订单号',
    buyer_id BIGINT NOT NULL COMMENT '下单用户ID',
    merchant_id BIGINT NOT NULL COMMENT '订单所属商家ID',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0待支付 1已支付 2已发货 3已完成 4已关闭',
    total_amount DECIMAL(14,2) NOT NULL COMMENT '订单商品总额',
    paid_amount DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '原始实际支付金额',
    refunded_amount DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '实际已退金额',
    payment_method VARCHAR(32) NULL COMMENT '支付方式',
    recipient VARCHAR(50) NOT NULL COMMENT '下单时收货人',
    recipient_phone VARCHAR(20) NOT NULL COMMENT '下单时收货电话',
    recipient_address VARCHAR(512) NOT NULL COMMENT '下单时完整收货地址',
    remark VARCHAR(500) NULL COMMENT '买家订单备注',
    logistics_no VARCHAR(100) NULL COMMENT '物流单号',
    paid_at DATETIME NULL COMMENT '支付成功时间',
    shipped_at DATETIME NULL COMMENT '发货时间',
    completed_at DATETIME NULL COMMENT '确认收货时间',
    closed_at DATETIME NULL COMMENT '关闭时间',
    refunded_at DATETIME NULL COMMENT '整单退款成功时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_order_buyer (buyer_id, status, created_at, id),
    KEY idx_order_merchant (merchant_id, status, created_at, id),
    KEY idx_order_status (status, created_at, id),
    KEY idx_order_created (created_at),
    KEY idx_order_paid (paid_at),
    KEY idx_order_refunded (refunded_at),
    CONSTRAINT fk_order_buyer FOREIGN KEY (buyer_id) REFERENCES sys_user(id),
    CONSTRAINT fk_order_merchant FOREIGN KEY (merchant_id) REFERENCES sys_user(id),
    CHECK (status IN (0, 1, 2, 3, 4)),
    CHECK (total_amount > 0),
    CHECK (paid_amount >= 0 AND paid_amount <= total_amount),
    CHECK (refunded_amount >= 0 AND refunded_amount <= paid_amount),
    CHECK ((paid_at IS NULL AND paid_amount = 0) OR (paid_at IS NOT NULL AND paid_amount > 0)),
    CHECK ((refunded_at IS NULL AND refunded_amount = 0) OR (refunded_at IS NOT NULL AND refunded_amount = paid_amount AND refunded_amount > 0)),
    CHECK (status NOT IN (1, 2, 3) OR paid_at IS NOT NULL),
    CHECK (status NOT IN (2, 3) OR (shipped_at IS NOT NULL AND logistics_no IS NOT NULL)),
    CHECK (status <> 3 OR completed_at IS NOT NULL),
    CHECK (status <> 4 OR (closed_at IS NOT NULL AND refunded_amount = paid_amount))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商城订单，单商家与整单退款';

CREATE TABLE order_item (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单明细ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_title VARCHAR(200) NOT NULL COMMENT '成交时商品名称快照',
    product_cover VARCHAR(512) NULL COMMENT '成交时商品封面快照',
    unit_price DECIMAL(12,2) NOT NULL COMMENT '成交时商品单价',
    quantity INT NOT NULL COMMENT '成交数量',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_product (order_id, product_id),
    KEY idx_order_item_product (product_id, order_id),
    CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES shop_order(id),
    CONSTRAINT fk_item_product FOREIGN KEY (product_id) REFERENCES product(id),
    CHECK (unit_price > 0),
    CHECK (quantity > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单商品快照，明细小计按单价乘数量计算';

CREATE TABLE after_sale (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '售后申请ID',
    order_id BIGINT NOT NULL COMMENT '订单ID，申请人从订单获取',
    service_type TINYINT NOT NULL COMMENT '1退款 2换货',
    reason VARCHAR(1000) NOT NULL COMMENT '申请说明',
    evidence_urls JSON NOT NULL COMMENT '买家凭证URL数组，1-3张',
    review_status TINYINT NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2拒绝',
    reviewer_id BIGINT NULL COMMENT '审核人ID',
    reviewed_at DATETIME NULL COMMENT '审核时间',
    reject_reason VARCHAR(500) NULL COMMENT '拒绝原因',
    reject_evidence_urls JSON NULL COMMENT '拒绝凭证URL数组，最多3张',
    exchange_logistics_no VARCHAR(100) NULL COMMENT '换货补发物流号',
    resolved_at DATETIME NULL COMMENT '退款完成或换货办结时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    PRIMARY KEY (id),
    KEY idx_after_sale_order (order_id, created_at, id),
    KEY idx_after_sale_review (review_status, created_at),
    CONSTRAINT fk_after_sale_order FOREIGN KEY (order_id) REFERENCES shop_order(id),
    CONSTRAINT fk_after_sale_reviewer FOREIGN KEY (reviewer_id) REFERENCES sys_user(id),
    CHECK (service_type IN (1, 2)),
    CHECK (review_status IN (0, 1, 2)),
    CHECK (CHAR_LENGTH(TRIM(reason)) > 0),
    CHECK (JSON_TYPE(evidence_urls) = 'ARRAY' AND JSON_LENGTH(evidence_urls) BETWEEN 1 AND 3),
    CHECK (reject_evidence_urls IS NULL OR (JSON_TYPE(reject_evidence_urls) = 'ARRAY' AND JSON_LENGTH(reject_evidence_urls) <= 3)),
    CHECK (review_status <> 2 OR (reject_reason IS NOT NULL AND CHAR_LENGTH(TRIM(reject_reason)) > 0)),
    CHECK (resolved_at IS NULL OR review_status = 1),
    CHECK (exchange_logistics_no IS NULL OR (service_type = 2 AND review_status = 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单售后，可保留多次申请历史';

CREATE TABLE product_review (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
    order_item_id BIGINT NOT NULL COMMENT '订单明细ID，订单、商品、作者均由明细关系取得',
    rating TINYINT NOT NULL COMMENT '评分1-5星',
    content TEXT NOT NULL COMMENT '富文本评价',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '0公开 1逻辑删除',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_review_order_item (order_item_id),
    KEY idx_review_rating (rating, is_deleted, created_at),
    CHECK (rating BETWEEN 1 AND 5),
    CHECK (is_deleted IN (0, 1)),
    CONSTRAINT fk_review_item FOREIGN KEY (order_item_id) REFERENCES order_item(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品评价，每条订单明细只能评价一次';

CREATE TABLE ai_conversation (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '会话ID',
    user_id BIGINT NOT NULL COMMENT '会话所属用户',
    title VARCHAR(100) NOT NULL DEFAULT '新对话' COMMENT '会话标题',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最近会话更新时间',
    PRIMARY KEY (id),
    KEY idx_conversation_user_time (user_id, updated_at, id),
    CONSTRAINT fk_conversation_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI会话';

CREATE TABLE ai_message (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    conversation_id BIGINT NOT NULL COMMENT '会话ID',
    role VARCHAR(16) NOT NULL COMMENT 'user 用户 / assistant 智能助手',
    content MEDIUMTEXT NOT NULL COMMENT '对话消息正文',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    PRIMARY KEY (id),
    KEY idx_message_conversation (conversation_id, id),
    CONSTRAINT fk_message_conversation FOREIGN KEY (conversation_id) REFERENCES ai_conversation(id) ON DELETE CASCADE,
    CHECK (role IN ('user', 'assistant'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI对话消息';
