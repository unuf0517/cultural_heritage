# 系统架构

## 当前技术栈

| 层 | 配置 |
|---|---|
| 后端 | Java 17、Spring Boot 4.1.1、Maven、MyBatis Starter 4.1.0 |
| 数据库 | MySQL 8.0.16+、InnoDB、utf8mb4 |
| 测试 | Spring Boot Test、H2，已有 Mapper 冒烟测试 |
| 两个前端 | Vue 2.6、Vue CLI 5、TypeScript 4.5、Vue Router 3、Vuex 3 |
| API | HTTP JSON，现有 context-path /api/v1、端口 9000；AI SSE |
| 待引入 | JWT、密码哈希、验证码、文件上传、ECharts、DeepSeek 客户端 |

```mermaid
flowchart LR
  U[用户端] --> C[Controller与鉴权]
  A[管理和商家端] --> C
  C --> S[Service与事务]
  S --> M[MyBatis Mapper]
  M --> D[(MySQL)]
  S --> F[文件存储]
  S --> AI[DeepSeek]
```

后端采用单体应用。common 放公共响应、异常、常量和共享工具；pojo 放 entity、dto、vo；server 放 controller、service、mapper、鉴权、配置和外部服务集成。Mapper XML 位于 server 的 resources/mapper/，现有配置开启下划线转驼峰。

前端统一 HTTP 客户端、登录状态和鉴权。前台 sys_user 和后台 sys_admin 身份相互隔离，使用各自认证上下文。管理端按权限树渲染导航，后端独立校验操作权限。逻辑外键完整性由 Service 事务维护。文件及 AI 由后端控制，SSE 返回模型结果。

账号权限先开发；作品、活动、课程可并行；商品和地址先于购物车、订单、售后；看板依赖用户和交易数据；AI 依赖账号和模型配置。
