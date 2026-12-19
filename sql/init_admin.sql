-- 已执行 seed.sql 后，在目标 V3 数据库中手动运行。
-- TODO 填写首位具有运营管理角色的商家用户名及 UTF-8 密码的 32 位 MD5 十六进制摘要。
-- 本地计算摘要，只填写摘要。密码须满足 8 至 64 字符。
SET @admin_username = NULL;
SET @admin_password_md5 = NULL;

INSERT INTO sys_admin (role_id, username, password_hash, status)
SELECT r.id, TRIM(@admin_username), LOWER(@admin_password_md5), 1
FROM sys_role r
WHERE r.role_code = 'MERCHANT_MANAGER' AND r.status = 1
  AND CHAR_LENGTH(TRIM(@admin_username)) BETWEEN 1 AND 50
  AND REGEXP_LIKE(@admin_password_md5, '^[0-9a-fA-F]{32}$', 'c');

SELECT ROW_COUNT() AS created_admin_count;
