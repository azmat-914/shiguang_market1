# 拾光集市

- 学号：202433452308
- 姓名：艾孜麦提·吐尔逊

一个可用于课程答辩的 B2C 在线购物网站，包含顾客端、销售管理后台、JWT 鉴权、购物车、订单、模拟支付、库存事务、邮件记录和销售报表。

## 技术栈

- 后端：Java 17、Spring Boot 3.3、Spring Security、JWT、MyBatis-Plus、MySQL 8
- 前端：Vue 3、TypeScript、Vite、Vue Router、Pinia、Axios、Element Plus、ECharts
- 部署：Docker Compose、Nginx

## 目录

```text
backend/       Spring Boot REST API
frontend/      Vue 3 顾客端与管理后台（含 Nginx 配置）
docker-compose.yml
```

## 本地启动

1. 创建 MySQL 数据库：

```sql
CREATE DATABASE shiguang_market CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 配置并启动后端：

```bash
cd backend
export DB_URL='jdbc:mysql://localhost:3306/shiguang_market?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai'
export DB_USERNAME='root'
export DB_PASSWORD='你的数据库密码'
export JWT_SECRET='至少32位的随机字符串'
mvn spring-boot:run
```

3. 启动前端：

```bash
cd frontend
npm install
npm run dev
```

访问 `http://localhost:5173`。首次启动会自动执行 `schema.sql` 与 `data.sql`。

## 演示账号

- 管理员：`admin@shiguang.shop` / `Admin@123`
- 顾客：`demo@shiguang.shop` / `Demo@123`

密码在数据库中仅保存 BCrypt 哈希。上线前请修改演示账号密码或移除种子账号。

## Docker 一键部署

复制配置并修改敏感值：

```bash
cp .env.example .env
docker compose up -d --build
```

访问 `http://服务器IP`。生产环境建议在 Nginx 前配置域名与 HTTPS。

## 核心演示路径

1. 顾客登录，搜索或筛选商品。
2. 进入详情，加购物车并修改数量。
3. 填写收货信息创建订单，完成模拟支付。
4. 在“我的订单”查看订单状态。
5. 管理员登录 `/admin`，管理商品与订单，并查看销售趋势和热销排行。

## 邮件

未配置 SMTP 时，付款通知会写入 `notify_log` 并输出到后端日志。配置 `MAIL_HOST`、`MAIL_PORT`、`MAIL_USERNAME`、`MAIL_PASSWORD` 后即可发送真实邮件。

## 答辩重点

- Spring Security 在服务端校验 JWT 与角色，后台权限不依赖前端隐藏。
- 下单在一个事务中校验并扣减库存、生成订单快照、清空购物车，任一步失败整体回滚。
- 商品改价不会影响历史订单，因为订单明细保存名称和单价快照。
- 订单状态机拒绝非法流转，例如待付款不能直接发货。
- 报表数据由 SQL 聚合生成，前端 ECharts 只负责展示。

## AI 工具使用说明

- 使用工具：豆包（Doubao）AI 编程助手。
- 使用范围：前后端代码骨架与业务逻辑生成、数据库表结构与 SQL 设计、联调问题排查、Docker / Nginx 部署编排。
- 说明：AI 生成的代码均由本人阅读理解、本地联调与测试后采用；数据库口令、JWT 密钥等敏感信息通过环境变量注入，未在代码中硬编码。关键类与页面已在源码注释中标注「AI 辅助生成」。

