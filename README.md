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

团队统一查阅 GitHub `main` 分支上的开发手册。开发前从 [开发规范入口](AGENTS.md) 阅读 [需求](docs/requirements.md)、[设计决策](docs/decisions.md)、[模块规格与进度](docs/progress.md)、[数据库设计](docs/database.md) 和 [接口文档](docs/api/README.md)。

## 本地运行

JDK 17、Maven、Node.js（兼容 Vue CLI 5）、MySQL 8.0.16+。空测试库依次执行 [schema.sql](sql/schema.sql) 和 [seed.sql](sql/seed.sql)。使用 [init_admin.sql](sql/init_admin.sql) 创建首位平台管理员，密码哈希采用 BCrypt。数据库连接通过本地外部配置提供。

- 后端：进入 cultural_heritage/ 执行 `mvn test`；安装模块后进入 server 执行 `mvn spring-boot:run`，端口 9000，基础路径 /api/v1。
- 前端：分别进入 user_view/ 和 admin_view/，执行 `npm ci`、`npm run serve`；同时启动时使用不同端口。

当前业务处于设计阶段，接口契约待开发及联调。
