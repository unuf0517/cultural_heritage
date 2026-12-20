# 非遗文化管理平台

集非遗展示、活动、在线课程、文创商城、订单售后及 AI 问答于一体。

| 目录 | 说明 |
|---|---|
| cultural_heritage/ | Java 后端 common、pojo、server 模块 |
| heritage-web/ | 用户登录、管理员登录及商家工作台入口 |
| docs/ | 需求、架构、数据库、API 和模块规格 |
| sql/ | 建表和基础数据 |

## 开发入口

团队统一查阅 GitHub `main` 分支上的开发手册。开发前从 [开发规范入口](AGENTS.md) 阅读 [需求](docs/requirements.md)、[设计决策](docs/decisions.md)、[模块规格与进度](docs/progress.md)、[数据库设计](docs/database.md) 和 [接口文档](docs/api/README.md)。

## 本地运行

JDK 17、Maven、MySQL 8.0.16+。空测试库依次执行 [schema.sql](sql/schema.sql) 和 [seed.sql](sql/seed.sql)。使用 [init_admin.sql](sql/init_admin.sql) 创建首位平台管理员，密码哈希采用 BCrypt。数据库连接通过本地外部配置提供。

- 后端在 `cultural_heritage/` 执行 `mvn package`，再执行 `java -jar server/target/server-1.0-SNAPSHOT.jar`。端口为 9000，接口基础路径为 `/api/v1`。
- 前端在 `heritage-web/` 执行 `npm ci`、`npm run serve`。页面默认显示用户登录，卡片右上角可切换管理员登录。

登录已接入。运行前填写下列环境变量，后端配置中的 TODO 与变量一一对应。

| 变量 | 用途 |
| --- | --- |
| `HERITAGE_DB_URL`、`HERITAGE_DB_USERNAME`、`HERITAGE_DB_PASSWORD` | 已初始化的 MySQL 数据库 |
| `HERITAGE_JWT_SECRET` | 随机 JWT 签名密钥，Base64 解码后至少 32 字节 |
| `HERITAGE_SMTP_HOST`、`HERITAGE_SMTP_PORT`、`HERITAGE_SMTP_USERNAME`、`HERITAGE_SMTP_PASSWORD`、`HERITAGE_SMTP_FROM` | 通过 STARTTLS 发送邮箱验证码。端口默认 587 |
| `HERITAGE_DEV_API_TARGET` | 可选。前端开发代理默认连接 `http://localhost:9000` |

用户端使用数据库中已启用、已绑定邮箱的普通用户或商家账号。管理员按 `sql/init_admin.sql` 创建后使用用户名、密码和图形验证码登录。部署前端时，将同源的 `/api/v1` 代理到后端。

当前验证码、限流及有效会话登记使用单个后端实例的内存。后端重启后需要重新登录。管理员专属接口已实现并通过 H2 测试；完整业务进度见 [开发进度](docs/progress.md)。
