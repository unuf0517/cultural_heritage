# 开发规范

- Java 包名使用 com.culturalheritage 下的 controller、service、mapper 等；类 PascalCase，方法/字段 camelCase，SQL 表列 snake_case。
- Controller 只处理请求、验证与响应，Service 实施业务及事务，Mapper 使用参数化 SQL。动态排序只允许契约枚举；DTO、VO、数据库实体分离。
- 请求校验类型、长度、枚举、列表数量及文件归属。富文本采用安全白名单；上传限制文件类型、大小与访问范围。
- 并发写入检查原状态和影响行数。库存、订单和审核等必要时加行锁；使用事务保证一致性。
- 金额使用 BigDecimal，数据库 DECIMAL，JSON 金额字符串；BIGINT ID 在 JSON 使用字符串。数据库时间采用 Asia/Shanghai，API 时间 ISO 8601 带偏移。
- 账号统一保存至 `sys_user`，由 `role_id` 关联 `sys_role`。数据库通过定义的物理外键校验关联，Service 在事务中检查关联对象的状态、权限和归属，必要时锁定父记录。软删除按表定义。日志及响应禁止输出密码哈希、密钥、私有凭证和内部异常详情。
- 遵循 [API 约定](api/README.md)。Vue 按业务组织 views、components、api、store，封装 HTTP 客户端和鉴权失效处理，表单含加载、错误及重复提交控制。
- 后端执行 mvn test，前端执行 npm run lint、npm run build。关键 MySQL 约束在隔离 MySQL 验证。覆盖正常、参数、越权、状态冲突和事务失败。
- Git 提交建议 feat、fix、docs、test 前缀；提交前检查 git diff 与 git status。进度记录标明实际测试及限制。
