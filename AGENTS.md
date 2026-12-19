# AGENTS.md

非遗文化管理平台采用规范驱动开发。用户端负责文化展示、学习、活动、商城与 AI 问答，管理端负责平台及商家业务。

## 工作流程

1. 阅读 [需求](docs/requirements.md)、[架构](docs/architecture.md)、[开发规范](docs/conventions.md)、[决策](docs/decisions.md) 和 [进度](docs/progress.md)。
2. 按任务阅读 [模块规格](docs/progress.md#模块任务)、[数据库](docs/database.md)、[接口说明](docs/api/README.md) 和 [OpenAPI 契约](docs/api/openapi.yaml)。
3. 查看相关代码和测试，制定可验收的实现方案。若待确认决策影响任务，先确认。
4. 实现并验证正常、异常和越权场景。契约变更同步相关文档。
5. 更新实际进度、测试结果与剩余事项。只有验证通过的任务才标记完成。

## 权威来源及约束

- 需求以已确认的需求、决策及模块规格为准。字段、默认值、索引和约束以 [schema.sql](sql/schema.sql) 为准，种子数据见 [seed.sql](sql/seed.sql)。API 以 OpenAPI 为准。
- 保持现有 Maven 三模块和两套 Vue 应用；Controller 调用 Service，业务和事务在 Service，SQL 在 Mapper。DTO/VO 与实体分离。
- 前台账号只查 sys_user，后台管理员（商家）只查 sys_admin，后台角色和菜单权限独立。保护接口校验相应身份、权限与资源归属；禁止混用前后台 ID。
- 禁止新增真实数据库凭据、JWT 密钥、AI API Key 及私有用户数据；禁止未经授权清空、重建或迁移真实数据库。
- 所有表关联使用逻辑外键，Service 在事务中保证目标存在、状态及删除一致性。涉及设计和实现冲突时记录差异，并在对应任务处理。仅修改任务相关内容。

## 验证入口

- 后端：在 cultural_heritage/ 执行 `mvn test`，集成测试使用隔离数据库。
- 前端：分别在 admin_view/、user_view/ 执行 `npm ci`、`npm run lint`、`npm run build`。
- 接口校验 OpenAPI、权限、参数与返回格式；DDL 在空测试库验证。
