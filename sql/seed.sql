-- 选中已执行 schema.sql 的数据库后执行。角色和菜单初始化，无预设管理员密码。
SET NAMES utf8mb4;
START TRANSACTION;
SET @new_admin_role = NOT EXISTS(SELECT 1 FROM sys_role WHERE role_code = 'ADMIN');
SET @new_merchant_role = NOT EXISTS(SELECT 1 FROM sys_role WHERE role_code = 'MERCHANT');

INSERT INTO sys_role (role_code, name, account_type) VALUES
    ('ADMIN', '系统管理员', 1),
    ('USER', '普通用户', 2),
    ('MERCHANT', '商家', 3)
ON DUPLICATE KEY UPDATE role_code = sys_role.role_code;

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order) VALUES
    (NULL, 'dashboard', '首页', 2, '/dashboard', 'dashboard:read', 10),
    (NULL, 'personnel', '人员相关', 1, NULL, NULL, 20),
    (NULL, 'heritage', '非遗作品相关', 1, NULL, NULL, 30),
    (NULL, 'activities_root', '活动相关', 1, NULL, NULL, 40),
    (NULL, 'courses_root', '课程相关', 1, NULL, NULL, 50),
    (NULL, 'commerce', '商品相关', 1, NULL, NULL, 60)
ON DUPLICATE KEY UPDATE menu_code = sys_menu.menu_code;

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'dashboard_overview', '全站统计', 3, NULL, 'dashboard:overview', 10
FROM sys_menu p WHERE p.menu_code = 'dashboard'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'dashboard_overview');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'applications', '入驻管理', 2, '/applications', 'application:manage', 10
FROM sys_menu p WHERE p.menu_code = 'personnel'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'applications');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'roles', '权限分配', 2, '/roles', 'role:manage', 20
FROM sys_menu p WHERE p.menu_code = 'personnel'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'roles');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'merchants', '商家管理', 2, '/merchants', 'merchant:manage', 30
FROM sys_menu p WHERE p.menu_code = 'personnel'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'merchants');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'users', '前台用户管理', 2, '/users', 'user:manage', 40
FROM sys_menu p WHERE p.menu_code = 'personnel'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'users');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'works', '非遗作品管理', 2, '/works', 'work:manage', 10
FROM sys_menu p WHERE p.menu_code = 'heritage'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'works');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'inheritors', '传承人管理', 2, '/inheritors', 'inheritor:manage', 20
FROM sys_menu p WHERE p.menu_code = 'heritage'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'inheritors');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'activities', '活动管理', 2, '/activities', 'activity:manage', 10
FROM sys_menu p WHERE p.menu_code = 'activities_root'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'activities');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'registrations', '报名管理', 2, '/registrations', 'registration:manage', 20
FROM sys_menu p WHERE p.menu_code = 'activities_root'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'registrations');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'courses', '课程管理', 2, '/courses', 'course:manage', 10
FROM sys_menu p WHERE p.menu_code = 'courses_root'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'courses');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'chapters', '章节管理', 2, '/chapters', 'chapter:manage', 20
FROM sys_menu p WHERE p.menu_code = 'courses_root'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'chapters');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'categories', '商品分类管理', 2, '/product-categories', 'category:manage', 10
FROM sys_menu p WHERE p.menu_code = 'commerce'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'categories');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'products', '商品管理', 2, '/products', 'product:manage', 20
FROM sys_menu p WHERE p.menu_code = 'commerce'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'products');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'product_audit', '商品审核', 3, NULL, 'product:audit', 10
FROM sys_menu p WHERE p.menu_code = 'products'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'product_audit');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'reviews', '商品评价', 2, '/reviews', 'review:read', 30
FROM sys_menu p WHERE p.menu_code = 'commerce'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'reviews');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'review_delete', '删除评价', 3, NULL, 'review:delete', 10
FROM sys_menu p WHERE p.menu_code = 'reviews'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'review_delete');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'orders', '订单与售后', 2, '/orders', 'order:manage', 40
FROM sys_menu p WHERE p.menu_code = 'commerce'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'orders');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'ship', '订单发货', 3, NULL, 'order:ship', 10
FROM sys_menu p WHERE p.menu_code = 'orders'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'ship');

INSERT INTO sys_menu (parent_id, menu_code, name, menu_type, route_path, permission_code, sort_order)
SELECT p.id, 'after_sale_review', '售后审核', 3, NULL, 'after-sale:review', 20
FROM sys_menu p WHERE p.menu_code = 'orders'
  AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.menu_code = 'after_sale_review');

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.id, m.id FROM sys_role r CROSS JOIN sys_menu m
WHERE @new_admin_role = 1 AND r.role_code = 'ADMIN' AND r.account_type = 1
  AND m.menu_code IN ('dashboard', 'dashboard_overview', 'personnel', 'applications', 'roles', 'merchants', 'users',
    'heritage', 'works', 'inheritors', 'activities_root', 'activities', 'registrations', 'courses_root', 'courses',
    'chapters', 'commerce', 'categories', 'products', 'product_audit', 'reviews', 'review_delete', 'orders', 'ship',
    'after_sale_review')
  AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = r.id AND rm.menu_id = m.id);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.id, m.id FROM sys_role r CROSS JOIN sys_menu m
WHERE @new_merchant_role = 1 AND r.role_code = 'MERCHANT' AND r.account_type = 3
  AND m.menu_code IN ('dashboard', 'commerce', 'products', 'reviews', 'orders', 'ship', 'after_sale_review')
  AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = r.id AND rm.menu_id = m.id);

COMMIT;

-- 后端校验 sys_user 的账号状态、角色类型、菜单权限及资源归属。
-- 平台管理员负责入驻审批。商家经营和统计限定自身资源。
-- 售后凭证、商家认证材料为私有文件，按订单或申请归属鉴权后访问。

-- 初始化结束。可用 SHOW TABLES; 检查应有 25 张业务表。
