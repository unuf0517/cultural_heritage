# 非遗文化管理平台

集非遗展示、活动、在线课程、文创商城、订单售后及 AI 问答于一体。

| 目录 | 说明 |
|---|---|
| cultural_heritage/ | Java 后端 common、pojo、server 模块 |
| user_view/ | 用户端 |
| admin_view/ | 管理与商家端 |
| docs/ | 需求、架构、数据库、API 和模块规格 |
| sql/ | 建表和基础数据 |

## 开发入口

阅读 [AGENTS.md](AGENTS.md)、[进度](docs/progress.md)、[数据库](docs/database.md) 及 [接口文档](docs/api/README.md)。

## 本地运行

JDK 17、Maven、Node.js（兼容 Vue CLI 5）、MySQL 8.0.16+。空测试库依次执行 sql/schema.sql 与 sql/seed.sql，数据库连接通过本地外部配置提供；首位后台商家按当前密码校验方案安全初始化，使用 [init_admin.sql](sql/init_admin.sql) 模板。

- 后端：进入 cultural_heritage/ 执行 `mvn test`；安装模块后进入 server 执行 `mvn spring-boot:run`，端口 9000，基础路径 /api/v1。
- 前端：分别进入 user_view/ 和 admin_view/，执行 `npm ci`、`npm run serve`；同时启动时使用不同端口。

当前业务处于设计阶段，接口契约待开发及联调。
