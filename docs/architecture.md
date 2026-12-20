# 系统架构

## 当前技术栈

| 层 | 配置 |
|---|---|
| 后端 | Java 17、Spring Boot 4.1.1、Maven、MyBatis Starter 4.1.0 |
| 数据库 | MySQL 8.0.16+、InnoDB、utf8mb4 |
| 测试 | Spring Boot Test、H2，已有 Mapper 冒烟测试 |
| 前端 | Vue 2、TypeScript、Vue Router，登录工程位于 heritage-web/ |
| API | HTTP JSON，现有 context-path /api/v1、端口 9000；AI SSE |
| 身份认证 | JWT、BCrypt、SMTP 邮箱验证码、管理员图形验证码 |
| 待引入 | 文件上传、ECharts、DeepSeek 客户端 |

```mermaid
flowchart LR
  U[用户端] --> C[Controller与鉴权]
  W[商家工作台] --> C
  A[管理端] --> C
  C --> S[Service与事务]
  S --> M[MyBatis Mapper]
  M --> D[(MySQL)]
  S --> F[文件存储]
  S --> AI[DeepSeek]
```

后端采用单体应用。common 放公共响应、异常、常量和共享工具；pojo 放 entity、dto、vo；server 放 controller、service、mapper、鉴权、配置和外部服务集成。Mapper XML 位于 server 的 resources/mapper/，现有配置开启下划线转驼峰。

前端统一 HTTP 客户端、登录状态和鉴权。三种身份共用 `sys_user`，通过 `role_id` 读取 `sys_role` 的账号类型。用户端和管理端分别登录并签发各自的令牌。商家工作台沿用用户端令牌。工作台和管理端各按权限树渲染导航，后端每次请求独立检查所属端、账号与当前角色状态、操作权限和资源归属。数据库外键保证引用完整，Service 在事务内维护业务约束。文件及 AI 由后端控制，SSE 返回模型结果。

账号权限先开发；作品、活动、课程可并行；商品和地址先于购物车、订单、售后；看板依赖用户和交易数据；AI 依赖账号和模型配置。
