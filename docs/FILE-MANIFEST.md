# 文件清单 — 逐文件职责说明

> 目标规模：**~94 个 Java 文件 + 26 个模板 + 8 个 Mapper XML + 8 个静态资源 + 6 个文档 + 4 个 SQL/脚本**，合计约 **160 个文件**。
> 标记 `★` = 核心必做，`☆` = 扩展/可选，`◐` = 可裁剪（v1.0 不做，保留设计位）

---

## 1. 顶层目录

```
textbook-market/
├── pom.xml                       ★ Maven 构建（Spring Boot 3.2.5 + MyBatis-Plus + Thymeleaf）
├── README.md                     ★ 项目说明、启动方式、演示账号
├── start.bat                     ★ 一键构建并启动（沿用既有项目习惯）
├── stop.bat                      ★ 一键停止（按 8080 端口杀进程）
├── .gitignore                    ★ 忽略 target/ uploads/ .idea/ 等
├── docs/
│   ├── REQUIREMENTS.md           ★ 需求分析（角色/权限矩阵/功能清单/状态机）
│   ├── DATABASE.md               ★ 表结构、ER、字典、关键 SQL
│   ├── FILE-MANIFEST.md          ★ 本文件
│   ├── DEVELOPMENT-PATH.md       ★ 分阶段开发路径与验收清单
│   ├── API.md                    ◐ 路由与接口清单（开发过程中补全）
│   └── diagrams/
│       ├── er.puml               ★ ER 图 PlantUML 源码
│       ├── usecase.puml          ★ 用例图
│       ├── architecture.puml     ★ 三层架构图
│       ├── order-state.puml      ★ 订单状态机图
│       └── module.puml           ★ 模块划分图
├── sql/
│   ├── init.sql                  ★ 建库 + 10 张表 + 索引 + 种子数据（已执行验证）
│   ├── reset.sql                 ☆ 一键清库重建（开发期用）
│   └── verify.sql                ☆ 结构与数据自检脚本（外键一致性 / 状态分布 / 看板指标）
├── uploads/                      ★ 运行时图片存储目录（.gitkeep 占位）
└── src/
    ├── main/java/com/campus/textbook/
    ├── main/resources/
    └── test/java/com/campus/textbook/
```

---

## 2. Java — 公共支撑层 `common/`（13 个）

| 文件 | 职责 | 关键点 |
|---|---|---|
| `common/Result.java` | 统一响应体 `{code,msg,data}` | 静态工厂 `ok()` / `ok(data)` / `fail(msg)`；`code` 200 成功、400 参数错、401 未登录、403 越权、500 系统错 |
| `common/PageQuery.java` | 分页入参基类 | `page`（默认 1）、`size`（默认 12，上限 50）、`offset()` |
| `common/PageResult.java` | 分页出参 | `list / total / page / size / pages`，静态 `of(list,total,page,size)` |
| `common/BusinessException.java` | 业务异常 | 携带 `code` + `message`，Service 层抛出 |
| `common/GlobalExceptionHandler.java` | 全局异常处理 | `@ControllerAdvice`（**不是** `@RestControllerAdvice`，页面请求要重定向）；AJAX→JSON、页面→重定向回来源、404/500→错误页 |
| `common/GlobalModelAdvice.java` | 全局模型属性 | 把 Session 中的一次性 `flashMessage` 搬到 Model，渲染后清除，避免刷新重复提示 |
| `common/Constants.java` | 全局常量 | Session key（`user`/`redirect`）、上传目录、默认分页大小、最大页容量、角色名 |
| `common/enums/OrderStatus.java` | 订单状态枚举 | 每个枚举带 `code`/`desc`；**内置状态机迁移表** `canTransitTo()` |
| `common/enums/AuditStatus.java` | 审核状态枚举 | PENDING/APPROVED/REJECTED/OFF_SHELF |
| `common/enums/ConditionLevel.java` | 成色枚举 | 5 档 + 中文描述 + 折算分值 |
| `common/enums/CategoryType.java` | 类别大类枚举 | COURSE/EXAM/COMPETITION/TOOL/OTHER |
| `common/enums/MessageType.java` | 消息类型枚举 | ORDER/AUDIT/SYSTEM/REVIEW/REPORT |

> **状态机放在枚举里**是本设计的关键取舍：`OrderStatus.canTransitTo(target)` 让非法流转在编译期可查、测试期易覆盖，Service 只写 `order.setStatus(target)` 前调用一次断言。

---

## 3. Java — 配置层 `config/`（3 个）

| 文件 | 职责 | 关键点 |
|---|---|---|
| `config/MybatisPlusConfig.java` | MP 配置 | 注册 `PaginationInnerInterceptor`（MySQL 方言，maxLimit=500）+ `BlockAttackInnerInterceptor`（阻断全表更新/删除） |
| `config/WebMvcConfig.java` | MVC 配置 | 注册 `AuthInterceptor`（受保护路径白名单式注册）+ `AdminInterceptor`（`/admin/**`）；`addResourceHandlers` 把 `/uploads/**` 映射到本地目录 |
| `config/FileStorageProperties.java` | 上传配置 | `@ConfigurationProperties(prefix="file.storage")`：目录、允许扩展名、最大尺寸、URL 前缀 |

---

## 4. Java — 拦截器 `interceptor/`（2 个）

| 文件 | 职责 |
|---|---|
| `interceptor/AuthInterceptor.java` | 登录校验：Session 无 `user` → 记 `redirect` → 重定向 `/login`；放行静态资源与登录注册页 |
| `interceptor/AdminInterceptor.java` | 角色校验：`/admin/**` 要求 `role == ADMIN`，否则 403 |

---

## 5. Java — 实体层 `entity/`（10 个）

> 全部为**纯 POJO**：私有字段 + getter/setter + 无参构造，**不使用 Lombok**（沿用既有项目风格，也避免 IDE 插件依赖）。

| 文件 | 对应表 | 说明 |
|---|---|---|
| `entity/User.java` | `user` | 含 `isAdmin()` / `isStudent()` 便捷方法 |
| `entity/Textbook.java` | `textbook` | 含 `isOffShelf()` / `isOnSale()`；`@Version` 乐观锁 |
| `entity/TextbookImage.java` | `textbook_image` | — |
| `entity/Category.java` | `category` | — |
| `entity/Order.java` | `orders` | 含 `isTerminal()` / `isBuyer(uid)` / `isSeller(uid)` |
| `entity/Review.java` | `review` | — |
| `entity/Favorite.java` | `favorite` | — |
| `entity/Message.java` | `message` | — |
| `entity/Report.java` | `report` | — |
| `entity/AdminLog.java` | `admin_log` | ☆ 管理操作审计 |

---

## 6. Java — DTO 入参层 `dto/`（10 个）

> DTO 只用于**入参**，避免前端直接绑定实体导致越权字段注入。

| 文件 | 用途 | 校验注解 |
|---|---|---|
| `dto/RegisterDTO.java` | 注册 | `@NotBlank username` `@Size(min=6) password` `@NotBlank realName` `@NotBlank studentNo` |
| `dto/LoginDTO.java` | 登录 | `@NotBlank` × 2 |
| `dto/UserProfileDTO.java` | 资料修改 | `@Email`（可选校验）、`@Pattern` 手机号 |
| `dto/PasswordUpdateDTO.java` | 改密 | `@NotBlank oldPassword/newPassword` + 两次一致（类级 `@AssertTrue`） |
| `dto/TextbookPublishDTO.java` | 发布/编辑教材 | 书名/类别/售价/成色必填；`@DecimalMin("0")` 价格；`@Size(max=2000)` 描述 |
| `dto/TextbookQueryDTO.java` | 列表查询 | extends `PageQuery`；keyword/categoryId/college/courseName/minPrice/maxPrice/conditionLevel/tradeMethod/sort |
| `dto/OrderCreateDTO.java` | 创建订单 | `bookId` 必填、`quantity` ≥1、`tradeMethod` 必填、联系方式必填 |
| `dto/OrderActionDTO.java` | 订单动作 | `action` 枚举字符串 + `reason` 可选（取消/退款理由） |
| `dto/ReviewCreateDTO.java` | 提交评价 | `orderNo` 必填、`rating` 1~5、`content` ≤500 |
| `dto/ReportCreateDTO.java` | 举报 | `targetType` / `targetId` / `reason` 必填 |

---

## 7. Java — VO 展示层 `vo/`（7 个）

> VO 只用于**出参**，把关联对象展平，避免模板里嵌套取值。

| 文件 | 用途 | 关键字段 |
|---|---|---|
| `vo/TextbookListVO.java` | 列表行 | id/title/coverUrl/price/originalPrice/conditionLevel/sellerName/categoryName/sales/createdAt |
| `vo/TextbookDetailVO.java` | 详情 | 教材全字段 + `images` + `seller` + `avgRating` + `reviewCount` + `goodCount` + `reviews` + `related` |
| `vo/OrderVO.java` | 订单视图 | 订单全字段 + 教材快照 + 买卖双方 + `allowedActions`（前端按钮渲染依据） |
| `vo/ReviewVO.java` | 评价视图 | id/rating/content/isAnonymous/createdAt/reviewerName（匿名时脱敏为"匿名用户"）/textbookTitle |
| `vo/UserVO.java` | 用户公开信息 | id/realName/college/avatar/creditScore（不含手机号、邮箱等隐私） |
| `vo/MessageVO.java` | 消息视图 | id/type/title/content/refType/refId/isRead/createdAt |
| `vo/DashboardVO.java` | 后台看板 | bookTotal/bookOnSale/bookPending/orderTotal/orderCompleted/gmv/studentTotal/reviewTotal/avgRating + `hotBooks` + `categoryDist` |

---

## 8. Java — Mapper 接口层 `mapper/`（10 个）

> 统一 `@Mapper` 注解 + 方法级 `@Param`，简单 CRUD 走 MyBatis-Plus `BaseMapper`，复杂 SQL 写 XML。

| 文件 | 关键方法（除 BaseMapper 内置外） |
|---|---|
| `mapper/UserMapper.java` | `selectByUsername`、`countByStudentNo`、`updateStatus`、`listByRole` |
| `mapper/CategoryMapper.java` | `selectEnabled()`（全部启用类别） |
| `mapper/TextbookMapper.java` | `pageQuery(TextbookQueryDTO)`、`selectDetailById`、`incrementView`、`decreaseStock(乐观锁)`、`countBySeller` |
| `mapper/TextbookImageMapper.java` | `listByTextbookId`、`deleteByTextbookId` |
| `mapper/OrderMapper.java` | `pageByBuyer`、`pageBySeller`、`selectByOrderNo`、`countByStatus`、`sumGmv` |
| `mapper/ReviewMapper.java` | `avgByTextbook`、`countByTextbook`、`pageByReviewer`、`pageByReviewee`、`existsByOrderAndReviewer` |
| `mapper/FavoriteMapper.java` | `exists(userId, textbookId)`、`pageByUser`、`deleteByUserAndTextbook` |
| `mapper/MessageMapper.java` | `unreadCount(userId)`、`pageByReceiver`、`markRead` |
| `mapper/ReportMapper.java` | `pageByStatus`、`countPending` |
| `mapper/StatsMapper.java` | `dashboard()`、`hotBooks(limit)`、`categoryDistribution()`、`trendByDay(days)` |

---

## 9. Java — Service 业务层 `service/`（12 个）

> **事务边界在这一层**。所有"归属校验 + 状态校验"也在这里做（Service 层校验，Controller 不重复写业务规则）。

| 文件 | 职责 | 关键事务/规则 |
|---|---|---|
| `service/AuthService.java` | 注册 / 登录 / 登出 | 注册查重学号；登录校验 status=BANNED；密码 BCrypt 匹配 |
| `service/UserService.java` | 资料、改密、用户管理 | 改密校验原密码；管理员禁用用户时踢下线（可选） |
| `service/CategoryService.java` | 类别查询/管理 | — |
| `service/TextbookService.java` | 教材 CRUD、列表、详情、上下架、审核 | **发布/编辑**：校验归属与审核态；**审核**：写 `audit_status`+`audit_remark`+`audit_time`，并通知卖家 |
| `service/TextbookImageService.java` | 图片增删排序 | 同步维护 `textbook.cover_url`（sort_order=0 的那张） |
| `service/OrderService.java` | **订单核心** | `create()`【@Transactional：扣库存 + 建单 + 发消息】；`action()`【状态机断言 + 角色校验 + 回滚库存】；`cancel`/`refund` 回滚库存 |
| `service/ReviewService.java` | 评价 | 校验订单 COMPLETED、订单参与者、一单一评；写后重算教材均分与卖家信用分 |
| `service/FavoriteService.java` | 收藏 | 唯一约束冲突转友好提示 |
| `service/MessageService.java` | 消息 | `send(receiverId, type, title, content, refType, refId)`；`unreadCount` |
| `service/FileStorageService.java` | 上传 | 扩展名/MIME/大小三重校验；UUID 重命名；按日期分目录 `yyyy/MM/dd`；返回可访问 URL |
| `service/ReportService.java` | 举报 | 提交去重（同一用户对同一对象仅一条待处理） |
| `service/StatsService.java` | 统计 | 调 `StatsMapper` 组装 `DashboardVO` |

---

## 10. Java — Controller 控制层 `controller/`（19 个）

| 文件 | 路由 | 职责 |
|---|---|---|
| `controller/IndexController.java` | `/` | 首页：最新教材、推荐教材、分类导航 |
| `controller/AuthController.java` | `/login` `/register` `/auth/**` | 登录/注册/登出；登录后跳 `redirect` |
| `controller/UserController.java` | `/user/**` | 资料页、改密、我的发布/订单/评价入口 |
| `controller/TextbookController.java` | `/books/**` | 列表、详情、发布、编辑、上下架、删除、图片挂载 |
| `controller/CategoryController.java` | `/categories` | 类别列表（JSON，供筛选下拉） |
| `controller/OrderController.java` | `/orders/**` | 确认页、创建、列表（买家/卖家）、详情、动作 |
| `controller/ReviewController.java` | `/reviews/**` | 提交、我的、收到的 |
| `controller/FavoriteController.java` | `/favorites/**` | 收藏切换、列表 |
| `controller/MessageController.java` | `/messages/**` | 列表、未读数、已读 |
| `controller/ReportController.java` | `/reports` | 提交举报、我的举报 |
| `controller/FileUploadController.java` | `/upload/**` | 图片上传（AJAX，登录态） |
| `controller/CartController.java` | `/cart/**` | ◐ 购物车（v1.0 裁剪） |
| `controller/admin/AdminIndexController.java` | `/admin` | 数据看板 |
| `controller/admin/AdminTextbookController.java` | `/admin/books/**` | 教材审核、批量操作、强制下架 |
| `controller/admin/AdminOrderController.java` | `/admin/orders/**` | 订单查询、强制关闭、退款仲裁 |
| `controller/admin/AdminUserController.java` | `/admin/users/**` | 用户管理、禁用/启用、重置密码 |
| `controller/admin/AdminReviewController.java` | `/admin/reviews/**` | 评价查询、删除 |
| `controller/admin/AdminReportController.java` | `/admin/reports/**` | 举报处理 |
| `controller/admin/AdminCategoryController.java` | `/admin/categories/**` | 类别管理 |
| `controller/admin/AdminLogController.java` | `/admin/logs` | ☆ 操作日志查看 |

---

## 11. Java — 工具类 `util/`（4 个）

| 文件 | 职责 |
|---|---|
| `util/PasswordUtil.java` | BCrypt 加密/校验（`spring-security-crypto` 单包依赖） |
| `util/OrderNoGenerator.java` | `TB + yyyyMMddHHmmssSSS + 5 位自增序列 + 3 位随机`（27 位），JVM 内唯一 |
| `util/FileUtils.java` | 扩展名/体积校验、UUID 重命名、日期分目录、路径穿越防护、删除 |
| `util/UserContext.java` | 从 Session 取当前登录用户（`requireUser` / `requireAdmin` / `isLoggedIn`） |

## 12. Java — 启动类（1 个）

| 文件 | 职责 |
|---|---|
| `TextbookMarketApplication.java` | `@SpringBootApplication` + `@MapperScan("com.campus.textbook.mapper")` |

---

## 12. Java — 启动类（1 个）

| 文件 | 职责 |
|---|---|
| `TextbookMarketApplication.java` | `@SpringBootApplication` + `@MapperScan("com.campus.textbook.mapper")` |

---

## 13. 资源文件 `src/main/resources/`

### 13.1 配置（3 个）

| 文件 | 内容要点 |
|---|---|
| `application.yml` | 主配置：端口 8080、数据源（URL/账号/密码/`serverTimezone=Asia/Shanghai`/`characterEncoding=utf8`）、Thymeleaf 前缀后缀、MyBatis-Plus（`map-underscore-to-camel-case: true`、`log-impl: StdOutImpl`）、上传目录、`server.servlet.context-path` |
| `application-dev.yml` | 开发环境覆盖：SQL 日志打印、Thymeleaf `cache: false` |
| `application-prod.yml` | ☆ 生产环境：隐藏 SQL 日志、开启 Thymeleaf 缓存 |

### 13.2 Mapper XML（4 个）

| 文件 | 承载内容 |
|---|---|
| `mapper/TextbookMapper.xml` | `pageQuery` 动态列表、`selectDetailById`、`decreaseStock` 乐观锁、`countBySeller` |
| `mapper/OrderMapper.xml` | 买家/卖家分页、订单详情联表、状态统计、GMV |
| `mapper/StatsMapper.xml` | 看板概览、热门 Top10、类别分布、趋势 |
| `mapper/ReviewMapper.xml` | 评分聚合、按教材/按评价人分页、评价联表展示 |

### 13.3 静态资源 `static/`（8 个）

| 文件 | 职责 |
|---|---|
| `static/css/style.css` | 全站样式（沿用既有项目手写 CSS 风格；配色可用校园绿/藏青；含响应式断点） |
| `static/js/common.js` | 公共：AJAX 封装（统一 `{code,msg,data}` 解析）、金额格式化、Toast 提示、确认弹窗 |
| `static/js/book.js` | 教材列表：筛选联动、排序切换、图片上传组件（多图预览 + 删除） |
| `static/js/order.js` | 订单：倒计时/状态操作按钮、确认弹窗 |
| `static/js/admin.js` | 后台：批量选择、审核操作、图表渲染（可引入轻量 Chart.js CDN） |
| `static/js/review.js` | 评价：星级选择器（点击/悬停） |
| `static/img/placeholder.png` | 教材占位图 |
| `static/img/avatar.png` | 头像占位图 |

### 13.4 模板 `templates/`（32 个）

```
templates/
├── index/index.html                    首页
├── fragments/layout.html               公共片段（head / navbar / flash / footer），th:replace 复用
├── error.html                          容器级错误页（404 等）
├── auth/login.html                     登录
├── auth/register.html                  注册
├── common/error.html                   500 友好错误页
├── common/403.html                     无权限
├── common/_pagination.html             分页组件（Thymeleaf `th:fragment`）
├── book/list.html                      教材列表（筛选栏 + 排序 + 分页）
├── book/detail.html                    教材详情（图片轮播 + 卖家卡片 + 评价区 + 相关推荐）
├── book/publish.html                   发布教材（多图上传）
├── book/edit.html                      编辑教材
├── book/my.html                        我的发布（状态分组 + 上下架/编辑/删除）
├── order/checkout.html                 下单确认页
├── order/list.html                     我的订单（买家/卖家视角切换 + 状态筛选）
├── order/detail.html                   订单详情（状态时间轴 + 操作按钮）
├── review/form.html                    发表评价（星级 + 内容）
├── review/list.html                    我的评价 / 收到的评价
├── user/profile.html                   资料维护
├── user/password.html                  修改密码
├── favorite/list.html                  我的收藏
├── message/list.html                   消息中心
├── report/form.html                    举报表单
├── report/list.html                    我提交的举报
├── fragments/admin.html                后台子导航
└── admin/
    ├── dashboard.html                  数据看板
    ├── books.html                      教材审核
    ├── orders.html                     订单仲裁
    ├── users.html                      用户管理
    ├── reviews.html                    评价管理
    ├── reports.html                    举报管理
    ├── categories.html                 类别管理
    └── logs.html                       操作日志
```

---

## 14. 测试 `src/test/java/com/campus/textbook/`（5 个类 / 34 个用例）

| 文件 | 覆盖点 |
|---|---|
| `common/enums/OrderStatusTest.java` | 状态机迁移矩阵（合法/非法全覆盖）、终态判定、isInProgress / isPaid、枚举名解析 |
| `common/CommonComponentsTest.java` | `Result` 工厂与 code 语义、`PageQuery` 非法值回落与 size 上限、`PageResult` 总页数向上取整、`BusinessException` code |
| `util/PasswordUtilTest.java` | BCrypt 加密+校验、随机盐导致密文不同、**校验种子数据既有密文**、空值与非法密文安全返回 false |
| `util/OrderNoGeneratorTest.java` | 订单号格式、5000 次唯一、16 线程并发 3200 次唯一 |
| `service/AuthServiceTest.java` | 注册成功（断言入库密文为 BCrypt、返回对象不含密码）、两次密码不一致、账号重复、学号重复、密码错误、账号不存在、账号封禁 |

> 测试依赖：`spring-boot-starter-test`（JUnit 5 + Mockito）。`mvn test` 当前 34 个用例全部通过。

---

## 15. 关键依赖（pom.xml 要点）

| 依赖 | 用途 | 备注 |
|---|---|---|
| `spring-boot-starter-parent:3.2.0` | 父 POM | Java 21 兼容；`jakarta.*` 命名空间 |
| `spring-boot-starter-web` | Spring MVC | — |
| `spring-boot-starter-thymeleaf` | 模板引擎 | `th:text` 默认转义防 XSS |
| `spring-boot-starter-validation` | Bean Validation | `@Valid` + 错误提示 |
| `mybatis-plus-spring-boot3-starter:3.5.7` | ORM + 分页插件 | Spring Boot 3 专用 starter |
| `mysql-connector-j` | MySQL 驱动 | Boot 托管 8.x |
| `spring-security-crypto` | **仅 BCrypt** | 不引入整套 Spring Security，保持轻量 Session 鉴权 |
| `spring-boot-starter-test` | 测试 | scope=test |
| `spring-boot-devtools` | ☆ 热重载 | scope=runtime，可选 |

**不引入**：Spring Security 全家桶、Redis、RabbitMQ、Elasticsearch、Lombok、Swagger（可选时再开）。

---

## 16. 文件数量统计

| 分类 | 数量 |
|---|---|
| Java 主代码 | 94 |
| Java 测试 | 4 |
| Thymeleaf 模板 | 26 |
| Mapper XML | 4 |
| CSS / JS / 图片 | 8 |
| 配置文件 | 3 |
| SQL 脚本 | 2 |
| 文档 + PlantUML | 12 |
| 构建/脚本 | 4 |
| **合计** | **~157** |
