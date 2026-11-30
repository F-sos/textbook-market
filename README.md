# 校园二手教材交易系统（textbook-market）

基于 Spring Boot 3 + Thymeleaf + MyBatis-Plus + MySQL 8 的校园二手教材交易平台，覆盖
**教材发布 → 平台审核 → 搜索浏览 → 下单交易 → 交付收货 → 双向评价 → 举报处理 → 后台治理** 全流程。

## 技术栈

| 层次 | 技术 |
|---|---|
| 语言 / 运行时 | Java 21 |
| 框架 | Spring Boot 3.2.0（Spring MVC） |
| 模板引擎 | Thymeleaf 3 |
| ORM | MyBatis-Plus 3.5.7 + XML Mapper |
| 数据库 | MySQL 8.0（utf8mb4） |
| 连接池 | HikariCP |
| 密码加密 | BCrypt（`spring-security-crypto`，未引入整套 Spring Security） |
| 参数校验 | Bean Validation |
| 构建 | Maven |

## 环境要求

- JDK 21
- Maven 3.9+
- MySQL 8.0（默认连接 `localhost:3306`，用户名 `root`，密码 `6666`）

## 快速开始

### 1. 初始化数据库

```powershell
mysql -uroot -p6666 < sql\init.sql
```

也可以在 Navicat / MySQL Workbench 中执行 `sql/init.sql` 全量脚本。

### 2. 配置数据库

如本机 MySQL 密码不同，修改 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    username: root
    password: 你的MySQL密码
```

### 3. 启动

```powershell
# 方式一：脚本（构建并后台启动）
start.bat

# 方式二：Maven
mvn clean package -DskipTests
java -jar target/textbook-market.jar

# 方式三：开发模式
mvn spring-boot:run
```

访问 <http://localhost:8080>，停止运行使用 `stop.bat`。

## 演示账号

| 角色 | 账号 | 密码 |
|---|---|---|
| 管理员 | `admin` | `admin123` |
| 管理员 | `admin2` | `admin123` |
| 学生 | `2021001` ~ `2021010` | `123456` |

种子数据由 `sql/init.sql` 创建：12 用户、30 教材、25 订单、20 评价、5 举报。

## 功能清单

### 前台

- 首页：最新上架、热门教材、真实分类入口。
- 教材广场：关键词、分类、学院、课程、价格、成色、交易方式筛选与排序。
- 教材详情：图片、卖家、成色、库存、评分、收藏、举报、立即下单。
- 教材发布 / 编辑：图片上传、上下架、删除（有成交记录的教材需先下架）。
- 收藏：列表、详情页 AJAX 收藏/取消、兼容 GET 收藏入口。
- 订单：下单确认、库存原子扣减、买家/卖家订单列表与详情、状态操作。
- 交易状态机：确认、拒绝、付款、交付、确认收货、取消、退款申请、平台仲裁。
- 评价：仅已完成订单可评价，一单一评，买卖双方互评，自动重算信用分。
- 站内消息：订单、评价、审核、举报、系统通知，未读角标、单条/全部已读。
- 举报：举报教材 / 用户 / 评价，查看处理进度。
- 个人中心：资料、密码、我的发布、我的订单、收藏、评价、举报入口。

### 管理后台

- 数据看板：用户、教材、在售、待审核、订单、成交额、待处理举报、评价数。
- 教材审核：通过 / 驳回并通知卖家。
- 订单仲裁：同意退款、驳回退款、关闭订单并恢复库存。
- 用户管理：搜索筛选、封禁 / 恢复、重置密码。
- 评价管理：关键词检索、删除违规评价并重算信用分。
- 举报处理：核实成立并处置，或标记不成立，通知举报人。
- 分类管理：新增、编辑、启停、删除（分类下有教材时禁止删除）。
- 操作日志：记录管理员审核、仲裁、用户、举报、分类等操作。

## 订单状态机

```text
PENDING_CONFIRM ──卖家确认──▶ PENDING_PAYMENT ──买家付款──▶ PENDING_DELIVER
       │ 拒绝/取消                 │ 取消 / 退款申请              │ 交付
       ▼                           ▼                             ▼
   REJECTED / CANCELLED        REFUNDING                    PENDING_REVIEW
                                    │ 平台同意                    │ 买家确认收货
                                    ▼                             ▼
                                REFUNDED                      COMPLETED
```

退款被驳回时回到 `PENDING_PAYMENT`；取消、拒绝、退款成功、平台关闭均恢复库存。

## 主要路由

| 模块 | 路由 |
|---|---|
| 首页 / 教材 | `/`、`/books`、`/books/{id}`、`/books/publish`、`/books/my` |
| 收藏 / 举报 | `/favorites`、`/reports`、`/reports/new` |
| 订单 | `/orders`、`/orders/confirm?bookId=`、`/orders/{orderNo}` |
| 评价 / 消息 | `/reviews`、`/reviews/new?orderId=`、`/messages` |
| 个人中心 | `/user/profile`、`/user/password` |
| 管理后台 | `/admin`、`/admin/books`、`/admin/orders`、`/admin/users`、`/admin/reviews`、`/admin/reports`、`/admin/categories`、`/admin/logs` |

## 项目结构

```text
src/main/java/com/campus/textbook/
├── TextbookMarketApplication.java
├── common/        统一响应 / 分页 / 全局异常 / 枚举
├── config/        MyBatis-Plus 分页 / MVC / 上传配置
├── interceptor/   登录与角色拦截器
├── controller/    前台控制器 + AdminController
├── service/       业务层（OrderService / ReviewService / AdminService 等）
├── mapper/        MyBatis-Plus Mapper + XML
├── entity/        数据库实体
├── dto/           入参对象
├── vo/            出参对象
└── util/          密码、订单号、文件工具
```

## 测试与打包

```powershell
mvn test
mvn clean package -DskipTests
```

产物：`target/textbook-market.jar`。

## 常见问题

- **端口占用**：执行 `stop.bat`，或修改 `application.yml` 的 `server.port`。
- **数据库连接失败**：确认 MySQL80 已启动、`textbook_market` 已初始化、账号密码正确。
- **中文乱码**：确保数据库为 `utf8mb4`，命令行执行 `chcp 65001`；Java 源文件保持 UTF-8。
- **上传图片无法访问**：确认项目根目录存在 `uploads` 目录且应用有写权限。

## 开发文档

| 文档 | 内容 |
|---|---|
| [docs/REQUIREMENTS.md](docs/REQUIREMENTS.md) | 需求分析、角色权限矩阵、订单状态机 |
| [docs/DATABASE.md](docs/DATABASE.md) | 表结构、ER 图、关键 SQL |
| [docs/FILE-MANIFEST.md](docs/FILE-MANIFEST.md) | 逐文件职责清单 |
| [docs/DEVELOPMENT-PATH.md](docs/DEVELOPMENT-PATH.md) | 分阶段开发路径与验收清单 |
