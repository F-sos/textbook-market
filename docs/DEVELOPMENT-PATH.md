# 分阶段开发路径 — 从零到可交付

> 原则：**每阶段结束都能跑起来 + 能演示**。禁止"写完 80 个文件再一起调"的写法。
> 总工期：约 **10 个阶段 / 22 个工作日**（每天 6~8 小时）。可按课程周期压缩，但阶段顺序不要跳。

---

## 当前进度

| 阶段 | 状态 | 完成时间 | 交付物 |
|:--:|:--:|:--:|---|
| 0 骨架 + 依赖 + 启动 | ✅ 已完成 | 2026-10-22 | pom.xml、启动类、application.yml、首页模板、style.css、start/stop.bat、README |
| 1 数据库 | ✅ 已完成 | 2026-10-22 | sql/init.sql（10 表 + 种子）、reset.sql、verify.sql、er.puml；本机 MySQL 已执行并通过自检 |
| 2 公共基建 | ✅ 已完成 | 2026-10-22 | common(13) + config(3) + interceptor(2) + util(4) + entity(10) + 布局片段 + 26 个单测 |
| 3 用户与登录 | ✅ 已完成 | 2026-10-22 | UserMapper(+XML)、AuthService、UserService、AuthController、UserController、4 个 DTO、4 个模板 |
| 4 列表 + 详情 | ✅ 已完成 | 2026-10-22 | Category/Textbook/TextbookImage/Review Mapper(+XML)、CategoryService、TextbookService（读部分）、TextbookController、CategoryController、TextbookQueryDTO、TextbookListVO/DetailVO/UserVO/ReviewVO、book/list.html、book/detail.html、common/_pagination.html |
| 5 发布 + 审核 | ✅ 已完成 | 2026-10-27 | TextbookPublishController、TextbookManageService、图片上传、发布/编辑页、后台教材审核 |
| 6 下单 + 状态机 | ✅ 已完成 | 2026-10-27 | OrderMapper(+XML)、OrderService、OrderController、下单页、订单列表/详情、库存原子扣减与恢复 |
| 7 评价 | ✅ 已完成 | 2026-10-27 | ReviewService、ReviewController、评价列表/表单、一单一评、信用分重算 |
| 8 收藏/消息/举报 | ✅ 已完成 | 2026-10-27 | Favorite/Message/Report Mapper、Service、Controller 与全部页面、未读角标 |
| 9 后台 + 看板 | ✅ 已完成 | 2026-10-27 | AdminController、AdminService、Dashboard、教材/订单/用户/评价/举报/分类/日志页面 |
| 10 打磨 + 测试 | ✅ 已完成 | 2026-10-27 | 首页真实数据、详情页 AJAX 收藏、全站冒烟测试、README/启动脚本更新 |

> 阶段 0 验证：`mvn clean package` 通过；`http://localhost:8080/` 返回 200，页面 UTF-8 编码正确（0 个替换字符）。
> 阶段 1 验证：`sql/verify.sql` 全部检查项通过 —— 外键一致性 7 项异常数均为 0，订单覆盖 9 种状态，审核状态 25/2/3 分布正确，GMV=417.00，平均评分 4.65。
> 阶段 2 验证：`mvn clean test` → **26 个单测全绿**（状态机 9 / 公共组件 9 / 密码 5 / 订单号 3）；
> `mvn clean package` 通过；`/`=200、`/403`=200、未知路径=**404**（曾因 `th:href="javascript:history.back()"` 被 SpEL 解析导致 500，已改为纯 `href` 并补 `NoResourceFoundException` 处理器）；
> `/admin/**` 未登录 → 重定向 `/403`；`/orders` 等受保护路径均由 `AuthInterceptor` 拦截。
> 阶段 2 期间修复的真实缺陷：`OrderNoGenerator` 原为「秒级时间戳 + 4 位随机」，同秒必重复（5000 次生成出现 1135 次重复）→ 改为「毫秒时间戳 + 5 位自增序列 + 3 位随机」共 27 位，并发 3200 次零重复。
> 阶段 4 注意：详情页 `th:href` 用了 `@{/books(categoryId=...)}` 这种查询参数形式；分页片段直接拼接 URL，需保证 `baseUrl` 不带 `page` 参数（本 Controller 已处理）。`/books/categories` 同时暴露在 `/books/categories`（TextbookController）与 `/categories`（CategoryController）两处，便于前端 AJAX 调用。
> 阶段 5~10 验证：`mvn test` 通过；匿名/学生/管理员三类会话访问全部前台与后台页面均返回 200；订单完整链路（下单→确认→付款→交付→收货→双方评价）已用测试订单验证；分类新增/编辑/删除、举报提交/处理已实测；测试数据已清理，种子数据恢复为 12 用户 / 30 教材 / 25 订单 / 20 评价。

---

## 阶段总览

| 阶段 | 名称 | 产出 | 预计 | 里程碑 |
|:--:|---|---|:--:|---|
| 0 | 骨架 + 依赖 + 启动 | pom、Application、application.yml | 0.5d | ✅ Hello |
| 1 | 数据库 | init.sql + ER 图 | 0.5d | ✅ 建表成功 |
| 2 | 公共基建 | Result/异常/枚举/拦截器/配置 | 1d | ✅ 统一规范落地 |
| 3 | 用户与登录 | 用户模块 + 登录注册 + 会话 | 1.5d | ✅ **可登录** |
| 4 | 分类 + 教材列表/详情 | 列表筛选排序 + 详情 | 2d | ✅ **能逛教材** |
| 5 | 发布 + 审核 | 发布表单 + 图片上传 + 后台审核 | 2d | ✅ **能发教材** |
| 6 | 下单 + 订单状态机 | 订单全流程 + 并发库存 | 2.5d | ✅ **能成交** |
| 7 | 评价 | 双向评价 + 评分聚合 | 1.5d | ✅ **能评价** |
| 8 | 收藏 + 消息 + 举报 | 扩展模块 | 1.5d | ✅ 体验完整 |
| 9 | 管理后台 + 统计看板 | 后台 8 页 + Dashboard | 2d | ✅ **后台可用** |
| 10 | 打磨 + 测试 + 文档 | 单测、异常页、README、演示脚本 | 2d | ✅ **可交付** |

---

## 阶段 0：骨架与依赖（0.5d）

**目标**：能 `mvn spring-boot:run` 起来并访问首页。

**任务**
1. 创建 Maven 项目，坐标 `com.campus:textbook-market:1.0.0`，父 POM `spring-boot-starter-parent:3.2.5`。
2. `<java.version>21</java.version>`，`<packaging>jar</packaging>`。
3. 引入依赖：web / thymeleaf / validation / mybatis-plus-spring-boot3-starter / mysql-connector-j / spring-security-crypto / test。
4. 建启动类 `TextbookMarketApplication.java`（`@SpringBootApplication` + `@MapperScan("com.campus.textbook.mapper")`）。
5. 建 `application.yml`（端口、数据源、thymeleaf 前缀/后缀、mybatis-plus 配置、上传目录）。
6. 建 `templates/index/index.html` + `static/css/style.css` 空壳。
7. 写 `start.bat` / `stop.bat` / `.gitignore`（沿用既有项目写法）。

**产出文件**：`pom.xml`、`TextbookMarketApplication.java`、`application.yml`、`application-dev.yml`、`index.html`、`style.css`、`start.bat`、`stop.bat`、`.gitignore`

**验收**
- [ ] `mvn clean package` 成功产出 jar
- [ ] `java -jar target/textbook-market-1.0.0.jar` 启动无异常
- [ ] 浏览器访问 `http://localhost:8080/` 显示首页标题
- [ ] `start.bat` / `stop.bat` 一键启停正常

**常见坑**：MySQL 驱动与 `serverTimezone` 不匹配报 `The server time zone value '中国标准时间' is unrecognized` → URL 必须带 `serverTimezone=Asia/Shanghai`。

---

## 阶段 1：数据库设计（0.5d）

**目标**：库里建好 9 张表 + 种子数据。

**任务**
1. 按 `docs/DATABASE.md` 写 `sql/init.sql`：`CREATE DATABASE IF NOT EXISTS textbook_market DEFAULT CHARACTER SET utf8mb4;` + 9 张 `CREATE TABLE` + 索引 + 种子数据。
2. `sql/reset.sql`：DROP DATABASE + source init.sql（开发期一键重建）。
3. 写 `docs/diagrams/er.puml`，用 PlantUML 渲染成 PNG。
4. 在 Navicat/Workbench 里执行脚本并核对表结构。

**产出文件**：`sql/init.sql`、`sql/reset.sql`、`docs/diagrams/er.puml`

**验收**
- [ ] 9 张表全部建成，字符集 utf8mb4
- [ ] 唯一索引生效：重复学号注册报错、重复收藏报错
- [ ] 种子数据：2 管理员 + 10 学生 + 5 类别 + 30 教材 + 18 订单 + 20 评价
- [ ] `SELECT * FROM textbook WHERE audit_status='PENDING'` 返回 3 条

**常见坑**：`order` 是 MySQL 保留字 → 表名用 `orders`；`condition` 是保留字 → 用 `condition_level`；`rank`/`groups` 同理。

---

## 阶段 2：公共基建（1d）

**目标**：所有后续模块共用的规范一次定死。

**任务**
1. `common/`：`Result`、`PageQuery`、`PageResult`、`BusinessException`、`Constants`、`GlobalExceptionHandler`、`GlobalModelAdvice`。
2. `common/enums/`：6 个枚举，**`OrderStatus` 内置 `canTransitTo()` 状态机表**。
3. `config/`：`MybatisPlusConfig`（分页插件）、`WebMvcConfig`（静态资源 + 拦截器注册位）、`FileStorageProperties`。
4. `util/`：`PasswordUtil`（BCrypt）、`OrderNoGenerator`、`FileUtils`、`UserContext`（会话取当前用户）。
5. `interceptor/`：`AuthInterceptor`、`AdminInterceptor`（此时先写好，阶段 3 启用）。
6. `entity/`：10 个 POJO（表结构已定型，先建好供拦截器与后续 Service 使用）。

**产出文件**：common(13) + config(3) + interceptor(2) + util(4) + entity(10) = **32 个 Java 文件** + `templates/fragments/layout.html` + `templates/common/error.html` + `templates/common/403.html` + `templates/error.html`

**验收**
- [x] 业务异常能被 `@ControllerAdvice` 捕获并返回 `{code,msg}`（AJAX）或重定向回来源页（页面）
- [x] 参数校验失败返回字段级提示而非 500 堆栈
- [x] `OrderStatus.canTransitTo()` 对非法流转返回 false（`OrderStatusTest` 9 个用例覆盖）
- [x] 未知路径返回 404 自定义页，未登录访问 `/admin/**` 返回 403 页

**设计要点**
- `Result.code`：200 成功 / 400 参数错误 / 401 未登录 / 403 无权限 / 500 系统错误。页面类操作用 `redirect:` + `flashAttribute` 传提示，AJAX 类用 JSON。
- `GlobalExceptionHandler` 里对 `BusinessException` 与通用 `Exception` 分流，别把堆栈打到前端。

---

## 阶段 3：用户与登录（1.5d）

**目标**：能注册、登录、登出，Session 生效。

**任务**
1. `entity/User.java`（`@TableName("user")`；MySQL 8 中 `user` 为非保留字，实测 `FROM user` 可直接执行，无需反引号）。
2. `mapper/UserMapper.java`（继承 `BaseMapper<User>` + 3 个自定义方法 + `mapper/UserMapper.xml`）。
3. `service/AuthService.java`（注册查重 / 登录 / BCrypt 校验 / 禁用拦截）。
4. `service/UserService.java`（资料、改密）。
5. `controller/AuthController.java`、`controller/UserController.java`。
6. 模板：`auth/login.html`、`auth/register.html`、`user/profile.html`、`user/password.html`。
7. `templates/fragments/layout.html`：导航栏根据 `session.user` 渲染登录态；未读消息角标位。
8. 启用 `AuthInterceptor`：白名单 `/login` `/register` `/css/**` `/js/**` `/img/**` `/uploads/**`。

**产出文件**：entity/User、mapper/UserMapper(+XML)、service/AuthService、service/UserService、controller/AuthController、controller/UserController、4 个 DTO、4 个模板 = **约 16 个文件**

**验收**
- [x] 注册时学号重复 → 页面提示"学号已被注册"
- [x] 密码错误 → 提示"账号或密码错误"，**不区分账号不存在/密码错**
- [x] 未登录访问 `/user/profile` → 重定向 `/login`，登录后跳回 `/user/profile`
- [x] 登出后再访问受保护页 → 再次跳登录
- [x] 数据库里的密码是 `$2a$10$...` BCrypt 密文，**绝不是明文**

**易错点**
- Thymeleaf 取 Session：`${session.user.realName}`；未登录时 `session.user` 为 null → 模板里必须 `<span th:if="${session.user != null}">`。
- `User` 放 Session 后，改密码/禁用后旧 Session 仍有效 → 敏感操作后 `session.invalidate()` 重登。
- **Tomcat 会给重定向地址追加 `;jsessionid=`**，Spring 6 已移除该后缀解析 → 必须配 `server.servlet.session.tracking-modes: cookie`。
- 表单校验失败时 `th:object` 指向的 DTO 必须在 Model 里存在，否则 Thymeleaf 渲染报错 → GET 渲染时手动 `model.addAttribute("xxxForm", new XxxDTO())`。

---

## 阶段 4：分类 + 教材列表 + 详情（2d）

**目标**：前台能像淘宝一样筛教材。

**任务**
1. `entity/Category.java` + `entity/Textbook.java` + `entity/TextbookImage.java` 及对应 Mapper。
2. `service/CategoryService.java`（类别列表）。
3. `service/TextbookService.java` 的**读**部分：`pageQuery`、`getDetail`（组装 `TextbookDetailVO`：图片、卖家、评分、评价、相关推荐）、`incrementView`。
4. `mapper/TextbookMapper.xml` 的 `pageQuery` 动态 SQL（见 `docs/DATABASE.md` §4.2，`<where>` + `<if>` + `<choose>` 排序）。
5. `dto/TextbookQueryDTO.java`（extends PageQuery）。
6. `controller/TextbookController.java` 的 `list` / `detail`；`controller/CategoryController.java` 返回类别 JSON。
7. 模板：`book/list.html`（筛选栏 + 排序 Tab + 卡片列表 + 分页）、`book/detail.html`（图片轮播 + 价格 + 成色 + 卖家卡 + 评价区 + 相关推荐）。
8. `common/_pagination.html` 分页片段（`th:fragment`）。

**产出文件**：3 entity + 3 mapper + 1 XML + 2 service + 1 dto + 2 controller + 3 模板 = **约 16 个文件**

**验收**
- [ ] `/books` 支持关键词搜索书名/ISBN/作者/课程名
- [ ] 价格区间 + 成色 + 类别 + 学院 4 类筛选可组合
- [ ] 6 种排序切换正确（最新/价格升/价格降/销量/评分）
- [ ] 分页保留筛选条件（URL 参数携带，不是纯 JS 隐藏）
- [ ] 详情页显示 5 星评分与评价列表；浏览量 +1
- [ ] 关键查询在 `EXPLAIN` 中命中索引（`idx_title`/`idx_audit_status`/`idx_created_at`）

**易错点**
- MyBatis 的 `<` `>` 必须转义为 `&lt;` `&gt;`（价格区间 `BETWEEN` 可避免）。
- `#{}` 预编译不能防注入，`${}` 才行 → 排序字段**必须白名单校验**，禁止前端直传列名。

---

## 阶段 5：发布 + 图片上传 + 审核（2d）

**目标**：学生能发布带图教材，管理员能审核。

**任务**
1. `service/TextbookService` 的**写**部分：`publish`、`update`、`shelf`、`remove`（含归属校验）。
2. `dto/TextbookPublishDTO.java` + `@Valid` 校验。
3. `service/FileStorageService.java`：`@MultipartFile` 接收 → 扩展名/MIME/大小三重校验 → UUID 重命名 → 存 `uploads/yyyy/MM/dd/` → 返回 URL。
4. `controller/FileUploadController.java`：`POST /upload/image` → `{code,msg,data:{url}}`。
5. `service/TextbookImageService.java`：多图入库、设封面（sort_order=0）、删除时同步 `cover_url`。
6. 模板：`book/publish.html`（多图上传组件：选择→预览→排序→删除）、`book/edit.html`、`book/my.html`。
7. 审核：`controller/admin/AdminTextbookController.java` 的审核接口 + `book-audit.html`；审核通过/驳回写 `audit_status/audit_remark/audit_time/auditor_id`，并给卖家发消息。

**产出文件**：2 dto + 2 service + 2 controller + 3 模板 + 1 JS + `application.yml` 上传配置 = **约 11 个文件**

**验收**
- [ ] 发布成功后教材状态为 `PENDING`，前台列表**看不到**
- [ ] 管理员审核通过 → 前台可见；驳回 → 卖家在"我的发布"看到红色驳回理由
- [ ] 非本人无法编辑/删除他人物教材（直接改 URL 也无效）
- [ ] 上传非图片（.txt/.exe）被拒绝；超 2MB 被拒绝
- [ ] 上传的文件名是 UUID，不含用户原始名与路径

**易错点**
- `application.yml` 需配 `spring.servlet.multipart.max-file-size: 2MB`、`max-request-size: 10MB`。
- 静态映射：`registry.addResourceHandler("/uploads/**").addResourceLocations("file:" + uploadDir + "/")`；Windows 路径转 `file:/C:/...` 需用 `Paths.get(dir).toUri()`。

---

## 阶段 6：下单 + 订单状态机（2.5d）★ 核心

**目标**：完整交易闭环 + 不超卖。

**任务**
1. `entity/Order.java`（`@TableName("orders")`）、`mapper/OrderMapper.java` + `OrderMapper.xml`。
2. `dto/OrderCreateDTO.java`、`dto/OrderActionDTO.java`。
3. `service/OrderService.java`：
   - `create(dto, buyerId)`：`@Transactional` → 查教材（校验 APPROVED + stock>0 + 非本人）→ **乐观锁扣库存** → 生成订单号 → 落单 → 发消息给卖家。
   - `action(orderNo, action, userId, reason)`：查单 → 校验参与者身份 → `OrderStatus.canTransitTo()` 断言 → 按 action 执行（改状态 / 回滚库存 / 销量+1）→ 发消息。
   - `getDetail`、`pageByBuyer`、`pageBySeller`。
4. `controller/OrderController.java`：确认页、创建、列表、详情、动作接口。
5. 模板：`order/confirm.html`、`order/list.html`（买家/卖家视角 + 状态分组 Tab）、`order/detail.html`（状态时间轴 + 操作按钮）、`order/_timeline.html`。
6. `js/order.js`。

**状态机实现（关键）**

```java
// OrderStatus 枚举内
public boolean canTransitTo(OrderStatus target) {
    return switch (this) {
        case PENDING_CONFIRM -> Set.of(PENDING_PAYMENT, REJECTED, CANCELLED).contains(target);
        case PENDING_PAYMENT  -> Set.of(PENDING_DELIVER, CANCELLED, REFUNDING).contains(target);
        case PENDING_DELIVER  -> Set.of(PENDING_REVIEW, CANCELLED, REFUNDING).contains(target);
        case PENDING_REVIEW   -> Set.of(COMPLETED).contains(target);
        case REFUNDING        -> Set.of(REFUNDED, PENDING_PAYMENT).contains(target);
        default -> false; // 终态
    };
}
```

**并发防超卖（关键）**

```java
@Transactional(rollbackFor = Exception.class)
public Order create(OrderCreateDTO dto, Long buyerId) {
    Textbook book = textbookMapper.selectById(dto.getBookId());
    if (book == null || !"APPROVED".equals(book.getAuditStatus())) {
        throw new BusinessException("教材不存在或已下架");
    }
    if (book.getSellerId().equals(buyerId)) {
        throw new BusinessException("不能购买自己发布的教材");
    }
    int rows = textbookMapper.decreaseStock(book.getId(), book.getVersion(), dto.getQuantity());
    if (rows == 0) {
        throw new BusinessException("手慢了，教材已被抢走");
    }
    // ... 建单、通知
}
```

**产出文件**：1 entity + 1 mapper + 1 XML + 2 dto + 1 service + 1 controller + 4 模板 + 1 JS = **约 12 个文件**

**验收**
- [ ] 完整跑通：下单 → 卖家接受 → 付款 → 卖家标记交付 → 买家确认收货 → 已完成
- [ ] 非法流转被拒：未付款直接"确认收货" → 提示"当前状态不允许该操作"
- [ ] 取消订单后库存回滚（`stock` 复原）
- [ ] 退款成功后库存回滚
- [ ] 同一教材并发下单（用 10 个线程 / 压测脚本）不出现 `stock` 为负
- [ ] 订单列表按买家/卖家视角分别只显示自己的订单
- [ ] 订单号唯一且可读（`TB20261022153012XXXX`）

**易错点**
- 库存回滚要**幂等**：已 CANCELLED 的订单再次取消不能重复 +1（靠状态机断言挡住）。
- 订单里的 `unit_price/total_amount` 必须**下单时快照**，不能实时查教材价。

---

## 阶段 7：评价（1.5d）

**目标**：评价闭环 + 评分聚合。

**任务**
1. `entity/Review.java`、`mapper/ReviewMapper.java` + XML。
2. `dto/ReviewCreateDTO.java`（`@Min(1) @Max(5)` 评分）。
3. `service/ReviewService.java`：校验订单 COMPLETED、评价人是订单一方、**同一订单同一评价人唯一**、被评价人是对方；写入后重算教材均分与卖家信用分。
4. `controller/ReviewController.java`：提交（AJAX）、我的评价、收到的评价。
5. 模板：`review/write.html`（星级选择器 + 文字）、`review/list.html`。
6. 教材详情页评价区接入聚合数据；用户主页展示信用分。

**产出文件**：1 entity + 1 mapper + 1 XML + 1 dto + 1 service + 1 controller + 2 模板 + 1 JS = **约 9 个文件**

**验收**
- [ ] 未完成订单不能评价
- [ ] 同一订单同一角色只能评价一次（二次提交被唯一索引挡住并转友好提示）
- [ ] 买家能评卖家、卖家能评买家，同订单最多 2 条
- [ ] 教材详情页均分、条数、五星分布随新评价实时变化
- [ ] 选"匿名"时列表展示"匿名用户"，但后台可追溯

**易错点**
- 唯一索引冲突 `DuplicateKeyException` 要在 Service 捕获并转成业务提示，不能直接 500。

---

## 阶段 8：收藏 + 消息 + 举报（1.5d）

**任务**
1. `Favorite` / `Message` / `Report` 三组 entity + mapper + service + controller（各 4 个文件）。
2. 模板：`favorite/list.html`、`message/list.html`、`report/new.html`。
3. 消息在关键节点自动产生：订单状态变更（阶段 6 已埋）、审核结果（阶段 5 已埋）、收到评价。
4. 收藏按钮在详情页回显"已收藏"。
5. 举报：详情页"举报"入口 → 弹层表单。

**产出文件**：3 entity + 3 mapper + 3 service + 3 controller + 3 模板 = **约 15 个文件**

**验收**
- [ ] 收藏/取消收藏即时生效，重复收藏被唯一索引挡住
- [ ] 消息中心显示未读数角标，点开标记已读
- [ ] 订单流转后对方能收到对应消息
- [ ] 举报提交后进入管理员待处理列表

---

## 阶段 9：管理后台 + 统计看板（2d）

**目标**：后台可演示。

**任务**
1. `mapper/StatsMapper.java` + `StatsMapper.xml`（看板概览、热门 Top10、类别分布、近 7 日趋势）。
2. `service/StatsService.java` → `DashboardVO`。
3. 后台 Controller 6 个 + 模板 7 个。
4. `AdminCategoryController` 类别 CRUD。
5. `AdminLogController` + `admin_log` 写入（教材审核、订单关闭、删评价、禁用户）。
6. 看板图表：用轻量 Chart.js（CDN 或本地 `static/js/chart.min.js`），离线环境退化为 CSS 条形图。

**产出文件**：1 mapper + 1 XML + 1 service + 1 vo + 7 controller + 7 模板 + 1 JS = **约 19 个文件**

**验收**
- [ ] 看板数字与数据库一致（用 SQL 手工核对 GMV、订单数）
- [ ] 教材审核页可按状态筛选、可通过/驳回、可批量操作
- [ ] 订单管理可查看全部订单并强制关闭
- [ ] 用户管理可禁用账号（禁用后该用户无法登录）
- [ ] 学生访问 `/admin/**` → 403 页面
- [ ] 管理操作写入 `admin_log`

---

## 阶段 10：打磨 + 测试 + 文档（2d）

**任务**
1. **单元测试**（4 个测试类，重点 `OrderServiceTest` 覆盖状态机全矩阵）。
2. **异常页**：`403/404/500` 模板 + 全局异常兜底。
3. **安全自查**：密码 BCrypt、SQL 全 `#{}`、上传白名单、越权双校验、Thymeleaf 转义。
4. **性能自查**：`EXPLAIN` 关键查询、补索引、`PageHelper/MP` 分页上限。
5. **README.md**：技术栈、启动步骤、演示账号、模块截图、已知限制。
6. **演示脚本**（写在 README）：5 分钟演示动线 —— 注册 → 搜教材 → 发布 → 审核 → 下单 → 收货 → 评价 → 后台看板。
7. `docs/diagrams/` 补齐用例图/架构图/状态机图 PNG。

**验收**
- [ ] `mvn clean package` 通过，`mvn test` 全绿
- [ ] 断网/重启后数据不丢，图片能正常显示
- [ ] README 可让同学 5 分钟跑起来
- [ ] 演示动线 5 分钟内走通，无 500 报错

---

## 里程碑演示脚本（答辩用）

| 时间 | 动作 | 展示点 |
|:--:|---|---|
| 0:00 | 打开 `/`，首页 | 首页布局、分类导航、最新教材 |
| 0:30 | 搜索「数据结构」，按价格升序 | 关键词搜索 + 多条件筛选 + 排序 + 分页 |
| 1:00 | 点进详情 | 图片轮播、评分、卖家信息、评价列表 |
| 1:30 | 登录学生账号 → 发布一本带图教材 | 表单校验、图片上传、状态变"待审核" |
| 2:00 | 切管理员账号 → 审核通过 | 后台审核台、消息通知 |
| 2:30 | 学生B 搜索并下单 | 订单确认页、库存扣减 |
| 3:00 | 卖家接受 → 买家付款 → 卖家交付 → 买家收货 | **订单状态机全流程** |
| 3:30 | 买家评价 5 星，卖家回评 | 一单一评、评分聚合实时更新 |
| 4:00 | 管理员看数据看板 | GMV、订单数、热门 Top10、类别分布 |
| 4:30 | 展示越权被拦截 / 非法状态流转被拒 | 安全与业务规则 |
| 5:00 | 展示 `docs/` 与单元测试 | 工程规范 |

---

## 风险清单与应对

| 风险 | 影响 | 应对 |
|---|---|---|
| 图片上传在 Windows 路径踩坑 | 静态资源 404 | 用 `Paths.get(dir).toUri()` 生成 location |
| 订单并发超卖 | 数据错误 | 乐观锁 + 事务 + 影响行数校验（阶段 6 必做） |
| 状态机遗漏分支 | 逻辑漏洞 | 把迁移表写进枚举 + 单测覆盖全矩阵 |
| Thymeleaf 表达式空指针 | 页面白屏 | `session.user` 一律判空；用 `${#lists.isEmpty(list)}` 判空集合 |
| 前端传任意排序字段 | SQL 注入 | 服务端白名单映射排序字段 |
| 阶段跳跃导致返工 | 工期失控 | 严格按阶段走，每阶段末尾自检后再进入下一阶段 |
| MP 版本与 Boot 3 不兼容 | 启动报错 | 必须用 `mybatis-plus-spring-boot3-starter`（不是普通 starter） |
| 密码明文存储 | 安全扣分 | BCrypt（`spring-security-crypto` 单包） |

---

## 每日节奏建议

1. 开工先跑一次 `mvn clean package` 确认基线绿。
2. 一个阶段内按 **entity → mapper → service → controller → 模板** 顺序写（自底向上），每层写完先编译。
3. 收工前：`mvn test` + 手工点一遍本阶段功能 + 更新本文件的进度勾选。
4. 每完成 2 个阶段提交一次 Git（`feat: 阶段X-模块名`），沿用既有项目的 `.gitignore` 约定。
