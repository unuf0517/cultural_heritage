# AGENTS.md

非遗文化管理平台采用规范驱动开发。用户端负责文化展示、学习、活动、商城与 AI 问答。商家从用户端进入工作台，管理员使用独立管理端。

## 工作流程

1. 阅读 [需求](docs/requirements.md)、[架构](docs/architecture.md)、[开发规范](docs/conventions.md)、[决策](docs/decisions.md) 和 [进度](docs/progress.md)。
2. 按任务阅读 [模块规格](docs/progress.md#模块任务)、[数据库](docs/database.md)、[接口说明](docs/api/README.md) 和 [OpenAPI 契约](docs/api/openapi.yaml)。
3. 查看相关代码和测试，制定可验收的实现方案。若待确认决策影响任务，先确认。
4. 实现并验证正常、异常和越权场景。契约变更同步相关文档。
5. 更新实际进度、测试结果与剩余事项。只有验证通过的任务才标记完成。

## 权威来源及约束

- 团队以 GitHub 仓库 `main` 分支为开发手册。开始开发前，先对照 `main` 上的需求、决策、模块规格和接口契约。已确认的设计变更同步更新相关规范、SQL 和 API，再提交到仓库供团队使用。
- 需求以已确认的需求、决策及模块规格为准。字段、默认值、索引和约束以 [schema.sql](sql/schema.sql) 为准，种子数据见 [seed.sql](sql/seed.sql)。API 以 OpenAPI 为准。
- 保持现有 Maven 三模块。Controller 调用 Service，业务和事务在 Service，SQL 在 Mapper。DTO/VO 与实体分离。
- 三端账号统一保存在 `sys_user`，通过 `role_id` 关联 `sys_role`。账号类型来自角色，编号仅标识身份。普通用户和商家走用户端登录，管理员走独立管理端登录。受保护接口校验所属端、当前角色及权限和资源归属。商家在保留用户端权限的基础上访问获授权的工作台。
- 禁止新增真实数据库凭据、JWT 密钥、AI API Key 及私有用户数据；禁止未经授权清空、重建或迁移真实数据库。
- 保留 `schema.sql` 定义的物理外键。Service 在事务中校验被引用数据的状态、归属和业务约束，按外键规则处理删除。涉及设计和实现冲突时记录差异，并在对应任务处理。仅修改任务相关内容。

## 验证入口

- 后端：在 cultural_heritage/ 执行 `mvn test`，集成测试使用隔离数据库。
- 前端在 `heritage-web/` 执行 `npm run lint` 和 `npm run build`。
- 接口校验 OpenAPI、权限、参数与返回格式；DDL 在空测试库验证。
