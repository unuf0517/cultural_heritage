-- 执行 seed.sql 后，填写首位平台管理员的用户名与 BCrypt 密码哈希。
-- 在本地使用应用的 BCrypt 方案生成哈希。保留哈希大小写，勿提交实际密码或哈希。
-- 未填写时不插入账号。已存在同名账号时保持其角色和密码。
SET NAMES utf8mb4;
SET @admin_username = NULL;
SET @admin_password_hash = NULL;

INSERT INTO sys_user (role_id, username, password_hash, status)
SELECT r.id, TRIM(@admin_username), @admin_password_hash, 1
FROM sys_role r
WHERE r.role_code = 'ADMIN' AND r.account_type = 1 AND r.status = 1
  AND CHAR_LENGTH(TRIM(@admin_username)) BETWEEN 1 AND 50
  AND CHAR_LENGTH(@admin_password_hash) = 60
  AND REGEXP_LIKE(@admin_password_hash, '^[$]2[aby][$](0[4-9]|[12][0-9]|3[01])[$][./A-Za-z0-9]{53}$', 'c')
  AND NOT EXISTS (SELECT 1 FROM sys_user u WHERE u.username = TRIM(@admin_username));

SELECT ROW_COUNT() AS created_admin_count;
