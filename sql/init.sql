-- =============================================================================
--  校园二手教材交易系统 —— 数据库初始化脚本
--  MySQL 8.0 / InnoDB / utf8mb4
--  用法：mysql -uroot -p < sql/init.sql
-- =============================================================================

DROP DATABASE IF EXISTS `textbook_market`;
CREATE DATABASE `textbook_market` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `textbook_market`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- =============================================================================
--  1. user 用户表
-- =============================================================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`      VARCHAR(50)  NOT NULL                COMMENT '登录账号（学号/工号）',
    `password`      VARCHAR(100) NOT NULL                COMMENT 'BCrypt 密文',
    `real_name`     VARCHAR(50)  NOT NULL                COMMENT '姓名',
    `student_no`    VARCHAR(30)  NOT NULL                COMMENT '学号',
    `college`       VARCHAR(50)  DEFAULT NULL            COMMENT '学院',
    `phone`         VARCHAR(20)  DEFAULT NULL            COMMENT '手机号',
    `email`         VARCHAR(100) DEFAULT NULL            COMMENT '邮箱',
    `avatar`        VARCHAR(255) DEFAULT NULL            COMMENT '头像 URL',
    `role`          ENUM('STUDENT','ADMIN') NOT NULL DEFAULT 'STUDENT' COMMENT '角色',
    `status`        ENUM('ACTIVE','BANNED')   NOT NULL DEFAULT 'ACTIVE'   COMMENT '账号状态',
    `credit_score`  DECIMAL(4,2) NOT NULL DEFAULT 0.00   COMMENT '信用分（评价聚合）',
    `is_deleted`    TINYINT(1)   NOT NULL DEFAULT 0      COMMENT '逻辑删除 0否 1是',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_student_no` (`student_no`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`),
    KEY `idx_college` (`college`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- =============================================================================
--  2. category 教材类别表
-- =============================================================================
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`        VARCHAR(50) NOT NULL                COMMENT '类别名称',
    `type`        ENUM('COURSE','EXAM','COMPETITION','TOOL','OTHER') NOT NULL DEFAULT 'COURSE' COMMENT '类别大类',
    `sort_order`  INT         NOT NULL DEFAULT 0      COMMENT '排序值',
    `status`      TINYINT(1)  NOT NULL DEFAULT 1      COMMENT '1启用 0停用',
    `is_deleted`  TINYINT(1)  NOT NULL DEFAULT 0      COMMENT '逻辑删除 0否 1是',
    `created_at`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_category_name` (`name`),
    KEY `idx_type` (`type`),
    KEY `idx_sort` (`sort_order`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '教材类别表';

-- =============================================================================
--  3. textbook 教材表（核心）
-- =============================================================================
DROP TABLE IF EXISTS `textbook`;
CREATE TABLE `textbook` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `seller_id`       BIGINT        NOT NULL                COMMENT '卖家 ID',
    `category_id`     BIGINT        NOT NULL                COMMENT '类别 ID',
    `title`           VARCHAR(100)  NOT NULL                COMMENT '书名',
    `isbn`            VARCHAR(20)   DEFAULT NULL            COMMENT 'ISBN',
    `author`          VARCHAR(100)  DEFAULT NULL            COMMENT '作者',
    `publisher`       VARCHAR(100)  DEFAULT NULL            COMMENT '出版社',
    `edition`         VARCHAR(30)   DEFAULT NULL            COMMENT '版次',
    `course_name`     VARCHAR(100)  DEFAULT NULL            COMMENT '对应课程名',
    `college`         VARCHAR(50)   DEFAULT NULL            COMMENT '所属学院',
    `cover_url`       VARCHAR(255)  DEFAULT NULL            COMMENT '封面图 URL',
    `original_price`  DECIMAL(10,2) NOT NULL DEFAULT 0.00   COMMENT '原价',
    `price`           DECIMAL(10,2) NOT NULL                COMMENT '售价',
    `condition_level` ENUM('NEW','ALMOST_NEW','GOOD','FAIR','POOR') NOT NULL DEFAULT 'GOOD' COMMENT '成色',
    `condition_desc`  VARCHAR(200)  DEFAULT NULL            COMMENT '成色补充描述',
    `description`     TEXT                                   COMMENT '教材介绍',
    `trade_method`    ENUM('PICKUP','EXPRESS') NOT NULL DEFAULT 'PICKUP' COMMENT '交易方式',
    `trade_place`     VARCHAR(100)  DEFAULT NULL            COMMENT '交易地点',
    `contact`         VARCHAR(50)   DEFAULT NULL            COMMENT '联系方式',
    `stock`           INT           NOT NULL DEFAULT 1      COMMENT '库存',
    `sales`           INT           NOT NULL DEFAULT 0      COMMENT '成交量',
    `view_count`      INT           NOT NULL DEFAULT 0      COMMENT '浏览量',
    `audit_status`    ENUM('PENDING','APPROVED','REJECTED','OFF_SHELF') NOT NULL DEFAULT 'PENDING' COMMENT '审核状态',
    `audit_remark`    VARCHAR(255)  DEFAULT NULL            COMMENT '审核意见 / 驳回理由',
    `auditor_id`      BIGINT        DEFAULT NULL            COMMENT '审核人 ID',
    `audit_time`      DATETIME      DEFAULT NULL            COMMENT '审核时间',
    `version`         INT           NOT NULL DEFAULT 0      COMMENT '乐观锁版本号',
    `is_deleted`      TINYINT(1)    NOT NULL DEFAULT 0      COMMENT '逻辑删除 0否 1是',
    `created_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    `updated_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_seller` (`seller_id`),
    KEY `idx_category` (`category_id`),
    KEY `idx_title` (`title`),
    KEY `idx_isbn` (`isbn`),
    KEY `idx_price` (`price`),
    KEY `idx_course` (`course_name`),
    KEY `idx_college` (`college`),
    KEY `idx_audit_status` (`audit_status`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_textbook_seller`   FOREIGN KEY (`seller_id`)   REFERENCES `user` (`id`),
    CONSTRAINT `fk_textbook_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '教材表';

-- =============================================================================
--  4. textbook_image 教材图片表
-- =============================================================================
DROP TABLE IF EXISTS `textbook_image`;
CREATE TABLE `textbook_image` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `textbook_id` BIGINT       NOT NULL                COMMENT '教材 ID',
    `image_url`   VARCHAR(255) NOT NULL                COMMENT '图片 URL',
    `sort_order`  INT          NOT NULL DEFAULT 0      COMMENT '排序（0 为封面）',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_textbook` (`textbook_id`),
    CONSTRAINT `fk_image_textbook` FOREIGN KEY (`textbook_id`) REFERENCES `textbook` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '教材图片表';

-- =============================================================================
--  5. orders 订单表（order 是 MySQL 保留字，故用 orders）
-- =============================================================================
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
    `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_no`       VARCHAR(32)   NOT NULL                COMMENT '业务订单号',
    `textbook_id`    BIGINT        NOT NULL                COMMENT '教材 ID',
    `buyer_id`       BIGINT        NOT NULL                COMMENT '买家 ID',
    `seller_id`      BIGINT        NOT NULL                COMMENT '卖家 ID',
    `quantity`       INT           NOT NULL DEFAULT 1      COMMENT '数量',
    `unit_price`     DECIMAL(10,2) NOT NULL                COMMENT '成交单价（下单快照）',
    `total_amount`   DECIMAL(10,2) NOT NULL                COMMENT '订单总额',
    `trade_method`   ENUM('PICKUP','EXPRESS') NOT NULL    COMMENT '交易方式快照',
    `receiver_name`  VARCHAR(50)   DEFAULT NULL            COMMENT '收货/取货人',
    `receiver_phone` VARCHAR(20)   DEFAULT NULL            COMMENT '联系电话',
    `address`        VARCHAR(255)  DEFAULT NULL            COMMENT '取货/收货地址',
    `remark`         VARCHAR(255)  DEFAULT NULL            COMMENT '买家备注',
    `status`         ENUM('PENDING_CONFIRM','PENDING_PAYMENT','PENDING_DELIVER','PENDING_REVIEW','COMPLETED','CANCELLED','REJECTED','REFUNDING','REFUNDED')
                     NOT NULL DEFAULT 'PENDING_CONFIRM'    COMMENT '订单状态',
    `cancel_reason`  VARCHAR(255)  DEFAULT NULL            COMMENT '取消/拒绝理由',
    `refund_reason`  VARCHAR(255)  DEFAULT NULL            COMMENT '退款理由',
    `paid_at`        DATETIME      DEFAULT NULL            COMMENT '付款时间',
    `completed_at`   DATETIME      DEFAULT NULL            COMMENT '完成时间',
    `created_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    `updated_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_buyer` (`buyer_id`),
    KEY `idx_seller` (`seller_id`),
    KEY `idx_textbook` (`textbook_id`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_order_textbook` FOREIGN KEY (`textbook_id`) REFERENCES `textbook` (`id`),
    CONSTRAINT `fk_order_buyer`    FOREIGN KEY (`buyer_id`)    REFERENCES `user` (`id`),
    CONSTRAINT `fk_order_seller`   FOREIGN KEY (`seller_id`)   REFERENCES `user` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '订单表';

-- =============================================================================
--  6. review 评价表
-- =============================================================================
DROP TABLE IF EXISTS `review`;
CREATE TABLE `review` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_id`     BIGINT       NOT NULL                COMMENT '订单 ID',
    `textbook_id`  BIGINT       NOT NULL                COMMENT '教材 ID',
    `reviewer_id`  BIGINT       NOT NULL                COMMENT '评价人 ID',
    `reviewee_id`  BIGINT       NOT NULL                COMMENT '被评价人 ID',
    `rating`       TINYINT      NOT NULL                COMMENT '评分 1~5',
    `content`      VARCHAR(500) DEFAULT NULL            COMMENT '评价内容',
    `is_anonymous` TINYINT(1)   NOT NULL DEFAULT 0      COMMENT '是否匿名',
    `is_deleted`   TINYINT(1)   NOT NULL DEFAULT 0      COMMENT '逻辑删除 0否 1是',
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_reviewer` (`order_id`, `reviewer_id`),
    KEY `idx_textbook` (`textbook_id`),
    KEY `idx_reviewer` (`reviewer_id`),
    KEY `idx_reviewee` (`reviewee_id`),
    CONSTRAINT `fk_review_order`     FOREIGN KEY (`order_id`)    REFERENCES `orders` (`id`),
    CONSTRAINT `fk_review_textbook`  FOREIGN KEY (`textbook_id`) REFERENCES `textbook` (`id`),
    CONSTRAINT `fk_review_reviewer`  FOREIGN KEY (`reviewer_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_review_reviewee`  FOREIGN KEY (`reviewee_id`) REFERENCES `user` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '评价表';

-- =============================================================================
--  7. favorite 收藏表
-- =============================================================================
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`     BIGINT   NOT NULL                COMMENT '用户 ID',
    `textbook_id` BIGINT   NOT NULL                COMMENT '教材 ID',
    `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_book` (`user_id`, `textbook_id`),
    KEY `idx_fav_textbook` (`textbook_id`),
    CONSTRAINT `fk_fav_user`     FOREIGN KEY (`user_id`)     REFERENCES `user` (`id`),
    CONSTRAINT `fk_fav_textbook` FOREIGN KEY (`textbook_id`) REFERENCES `textbook` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '收藏表';

-- =============================================================================
--  8. message 站内消息表
-- =============================================================================
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `receiver_id` BIGINT       NOT NULL                COMMENT '接收人 ID',
    `sender_id`   BIGINT       DEFAULT NULL            COMMENT '发送人 ID（系统消息为 NULL）',
    `type`        ENUM('ORDER','AUDIT','SYSTEM','REVIEW','REPORT') NOT NULL DEFAULT 'SYSTEM' COMMENT '消息类型',
    `title`       VARCHAR(100) NOT NULL                COMMENT '标题',
    `content`     VARCHAR(500) DEFAULT NULL            COMMENT '内容',
    `ref_type`    VARCHAR(20)  DEFAULT NULL            COMMENT '关联对象类型',
    `ref_id`      BIGINT       DEFAULT NULL            COMMENT '关联对象 ID',
    `is_read`     TINYINT(1)   NOT NULL DEFAULT 0      COMMENT '是否已读',
    `is_deleted`  TINYINT(1)   NOT NULL DEFAULT 0      COMMENT '逻辑删除 0否 1是',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    PRIMARY KEY (`id`),
    KEY `idx_receiver_read` (`receiver_id`, `is_read`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_msg_receiver` FOREIGN KEY (`receiver_id`) REFERENCES `user` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '站内消息表';

-- =============================================================================
--  9. report 举报表
-- =============================================================================
DROP TABLE IF EXISTS `report`;
CREATE TABLE `report` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `reporter_id`   BIGINT       NOT NULL                COMMENT '举报人 ID',
    `target_type`   ENUM('TEXTBOOK','USER','REVIEW') NOT NULL COMMENT '举报对象类型',
    `target_id`     BIGINT       NOT NULL                COMMENT '举报对象 ID',
    `reason`        VARCHAR(50)  NOT NULL                COMMENT '举报理由',
    `content`       VARCHAR(500) DEFAULT NULL            COMMENT '补充说明',
    `status`        ENUM('PENDING','HANDLED','IGNORED') NOT NULL DEFAULT 'PENDING' COMMENT '处理状态',
    `handler_id`    BIGINT       DEFAULT NULL            COMMENT '处理人 ID',
    `handle_remark` VARCHAR(255) DEFAULT NULL            COMMENT '处理结果说明',
    `is_deleted`    TINYINT(1)   NOT NULL DEFAULT 0      COMMENT '逻辑删除 0否 1是',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '举报时间',
    `handled_at`    DATETIME     DEFAULT NULL            COMMENT '处理时间',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_reporter` (`reporter_id`),
    KEY `idx_target` (`target_type`, `target_id`),
    CONSTRAINT `fk_report_reporter` FOREIGN KEY (`reporter_id`) REFERENCES `user` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '举报表';

-- =============================================================================
-- 10. admin_log 管理操作日志表
-- =============================================================================
DROP TABLE IF EXISTS `admin_log`;
CREATE TABLE `admin_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `admin_id`    BIGINT       NOT NULL                COMMENT '管理员 ID',
    `action`      VARCHAR(50)  NOT NULL                COMMENT '操作名',
    `target_type` VARCHAR(20)  DEFAULT NULL            COMMENT '对象类型',
    `target_id`   BIGINT       DEFAULT NULL            COMMENT '对象 ID',
    `detail`      VARCHAR(500) DEFAULT NULL            COMMENT '操作详情',
    `ip`          VARCHAR(50)  DEFAULT NULL            COMMENT '来源 IP',
    `is_deleted`  TINYINT(1)   NOT NULL DEFAULT 0      COMMENT '逻辑删除 0否 1是',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_admin` (`admin_id`),
    KEY `idx_action` (`action`),
    CONSTRAINT `fk_log_admin` FOREIGN KEY (`admin_id`) REFERENCES `user` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '管理操作日志表';

SET FOREIGN_KEY_CHECKS = 1;


-- =============================================================================
--  种子数据
-- =============================================================================

-- ---------- 用户：2 个管理员 + 10 个学生 ----------
-- 密码说明：admin/admin123，学生/123456，均为 BCrypt 密文
INSERT INTO `user` (`id`, `username`, `password`, `real_name`, `student_no`, `college`, `phone`, `email`, `role`, `status`, `credit_score`, `created_at`) VALUES
(1,  'admin',    '$2a$10$HIZuRYfyd20CDirZB4nPLO9g.ClgY6S2XcpfkDNHkRI/qyhuI158W', '系统管理员', 'A0001', '信息中心',   '13800000001', 'admin@campus.edu',    'ADMIN',   'ACTIVE', 5.00, '2026-08-01 09:00:00'),
(2,  'admin2',   '$2a$10$HIZuRYfyd20CDirZB4nPLO9g.ClgY6S2XcpfkDNHkRI/qyhuI158W', '李管理',   'A0002', '信息中心',   '13800000002', 'admin2@campus.edu',   'ADMIN',   'ACTIVE', 5.00, '2026-08-01 09:05:00'),
(3,  '2021001',  '$2a$10$GrXchQnZJj877ZuiG/Ke.uAPfMPVIrMIKMVuPhJKlikR4nqWb9tNi', '张明远',   '2021001', '计算机学院', '13910000001', '2021001@campus.edu', 'STUDENT', 'ACTIVE', 4.80, '2026-08-05 10:12:00'),
(4,  '2021002',  '$2a$10$KnFYtQwtW/NaH7RrwJHvBO6xLqg6nOKhZ4rhMGQ8RQQSsv/yIiiqS', '李思远',   '2021002', '计算机学院', '13910000002', '2021002@campus.edu', 'STUDENT', 'ACTIVE', 4.60, '2026-08-05 10:20:00'),
(5,  '2021003',  '$2a$10$xnZUAJGgtE0hIOxLw5qCyuP.1KEc2XrumqzZBXY7xQTPCdf7/W5Iq', '王雨欣',   '2021003', '软件学院',   '13910000003', '2021003@campus.edu', 'STUDENT', 'ACTIVE', 4.90, '2026-08-06 14:30:00'),
(6,  '2021004',  '$2a$10$GrXchQnZJj877ZuiG/Ke.uAPfMPVIrMIKMVuPhJKlikR4nqWb9tNi', '陈子轩',   '2021004', '软件学院',   '13910000004', '2021004@campus.edu', 'STUDENT', 'ACTIVE', 4.70, '2026-08-06 15:10:00'),
(7,  '2021005',  '$2a$10$KnFYtQwtW/NaH7RrwJHvBO6xLqg6nOKhZ4rhMGQ8RQQSsv/yIiiqS', '刘梦琪',   '2021005', '电子信息学院', '13910000005', '2021005@campus.edu', 'STUDENT', 'ACTIVE', 4.50, '2026-08-07 09:40:00'),
(8,  '2021006',  '$2a$10$xnZUAJGgtE0hIOxLw5qCyuP.1KEc2XrumqzZBXY7xQTPCdf7/W5Iq', '赵一鸣',   '2021006', '电子信息学院', '13910000006', '2021006@campus.edu', 'STUDENT', 'ACTIVE', 4.40, '2026-08-07 10:05:00'),
(9,  '2021007',  '$2a$10$GrXchQnZJj877ZuiG/Ke.uAPfMPVIrMIKMVuPhJKlikR4nqWb9tNi', '孙博文',   '2021007', '数学学院',   '13910000007', '2021007@campus.edu', 'STUDENT', 'ACTIVE', 4.30, '2026-08-08 16:22:00'),
(10, '2021008',  '$2a$10$KnFYtQwtW/NaH7RrwJHvBO6xLqg6nOKhZ4rhMGQ8RQQSsv/yIiiqS', '周雅琴',   '2021008', '外国语学院', '13910000008', '2021008@campus.edu', 'STUDENT', 'ACTIVE', 4.20, '2026-08-08 17:00:00'),
(11, '2021009',  '$2a$10$xnZUAJGgtE0hIOxLw5qCyuP.1KEc2XrumqzZBXY7xQTPCdf7/W5Iq', '吴昊天',   '2021009', '机械学院',   '13910000009', '2021009@campus.edu', 'STUDENT', 'ACTIVE', 4.10, '2026-08-09 11:11:00'),
(12, '2021010',  '$2a$10$GrXchQnZJj877ZuiG/Ke.uAPfMPVIrMIKMVuPhJKlikR4nqWb9tNi', '郑小满',   '2021010', '经济学院',   '13910000010', '2021010@campus.edu', 'STUDENT', 'ACTIVE', 4.00, '2026-08-09 12:30:00');

-- ---------- 教材类别 ----------
INSERT INTO `category` (`id`, `name`, `type`, `sort_order`, `status`) VALUES
(1, '课程教材',     'COURSE',       1, 1),
(2, '考研专区',     'EXAM',         2, 1),
(3, '竞赛书籍',     'COMPETITION',  3, 1),
(4, '工具书 / 考证', 'TOOL',        4, 1),
(5, '其他闲置',     'OTHER',        5, 1);

-- ---------- 教材（30 条：25 条已上架 + 3 条待审核 + 2 条已驳回） ----------
INSERT INTO `textbook`
(`id`, `seller_id`, `category_id`, `title`, `isbn`, `author`, `publisher`, `edition`, `course_name`, `college`, `cover_url`, `original_price`, `price`, `condition_level`, `condition_desc`, `description`, `trade_method`, `trade_place`, `contact`, `stock`, `sales`, `view_count`, `audit_status`, `audit_remark`, `auditor_id`, `audit_time`, `created_at`) VALUES
(1, 3, 1, '数据结构（C语言版）', '9787302210810', '严蔚敏', '清华大学出版社', '第2版', '数据结构', '计算机学院', '/img/book-placeholder.svg', 49.80, 22.00, 'GOOD', '有少量笔记，无缺页无破损', '大二上学期用的，书页完整，课后习题答案已整理在书内。', 'PICKUP', '东区 3 号宿舍楼', '13800000001', 0, 1, 156, 'APPROVED', NULL, 1, '2026-09-03 10:00:00', '2026-09-02 10:00:00'),
(2, 4, 1, '操作系统（第四版）', '9787563331533', '汤小丹', '西安电子科技大学出版社', '第4版', '操作系统', '计算机学院', '/img/book-placeholder.svg', 65.00, 25.00, 'ALMOST_NEW', '几乎全新，只翻过前三章', '考研也用得上，配套课后习题讲解很全。', 'PICKUP', '西区 5 号宿舍楼', '13800000002', 0, 1, 203, 'APPROVED', NULL, 1, '2026-09-04 11:20:00', '2026-09-03 11:20:00'),
(3, 5, 1, '计算机网络（第8版）', '9787121411748', '谢希仁', '电子工业出版社', '第8版', '计算机网络', '计算机学院', '/img/book-placeholder.svg', 59.00, 32.00, 'GOOD', '封面有轻微磨损，内页完好', '配套视频课一起上的，书上标注了重点。', 'PICKUP', '东区 1 号宿舍楼', '13800000003', 0, 1, 288, 'APPROVED', NULL, 1, '2026-09-05 09:30:00', '2026-09-04 09:30:00'),
(4, 6, 1, 'Java 核心技术（卷I）', '9787111616286', '凯S.霍斯特曼', '机械工业出版社', '第12版', 'Java 程序设计', '软件学院', '/img/book-placeholder.svg', 139.00, 79.00, 'ALMOST_NEW', '塑封已拆，正文无任何划线', 'Java 基础教材，讲得比课程老师清楚。', 'PICKUP', '南区 2 号宿舍楼', '13800000004', 1, 0, 412, 'APPROVED', NULL, 1, '2026-09-06 14:00:00', '2026-09-05 14:00:00'),
(5, 7, 1, '数据库系统概论（第5版）', '9787040541146', '王珊', '高等教育出版社', '第5版', '数据库系统原理', '软件学院', '/img/book-placeholder.svg', 59.00, 39.00, 'GOOD', '部分章节有荧光笔标注', '数据库实验报告可以参考，代码很全。', 'PICKUP', '西区 8 号宿舍楼', '13800000005', 1, 0, 176, 'APPROVED', NULL, 1, '2026-09-07 10:45:00', '2026-09-06 10:45:00'),
(6, 8, 1, '编译原理（第2版）', '9787563208048', '陈火旺', '国防工业出版社', '第2版', '编译原理', '计算机学院', '/img/book-placeholder.svg', 46.00, 28.00, 'FAIR', '封面有折痕，第三章有水渍', '书页有水渍但不影响阅读，已标注。', 'PICKUP', '东区 4 号宿舍楼', '13800000006', 0, 1, 134, 'APPROVED', NULL, 1, '2026-09-08 15:30:00', '2026-09-07 15:30:00'),
(7, 9, 1, '算法导论（第3版）', '9787111407010', 'Thomas H. Cormen', '机械工业出版社', '第3版', '算法设计与分析', '计算机学院', '/img/book-placeholder.svg', 128.00, 85.00, 'GOOD', '书角有磨损，内容完整', '算法部分讲得比教材清楚，配习题册一起出。', 'PICKUP', '西区 3 号宿舍楼', '13800000007', 1, 0, 521, 'APPROVED', NULL, 1, '2026-09-09 16:00:00', '2026-09-08 16:00:00'),
(8, 10, 1, '深入理解 Java 虚拟机（第3版）', '9787111641247', '周志明', '机械工业出版社', '第3版', 'JVM 与性能调优', '软件学院', '/img/book-placeholder.svg', 129.00, 68.00, 'ALMOST_NEW', '几乎全新，附带书签', 'JVM 调优那章值回票价。', 'EXPRESS', NULL, '13800000008', 0, 1, 398, 'APPROVED', NULL, 1, '2026-09-10 09:15:00', '2026-09-09 09:15:00'),
(9, 11, 1, 'Spring 实战（第5版）', '9787115546081', 'Craig Walls', '人民邮电出版社', '第5版', 'Java 企业级框架', '软件学院', '/img/book-placeholder.svg', 99.00, 59.00, 'GOOD', '有划线但不影响阅读', '做毕业设计时一直在用的书。', 'PICKUP', '南区 6 号宿舍楼', '13800000009', 1, 0, 244, 'APPROVED', NULL, 1, '2026-09-11 11:00:00', '2026-09-10 11:00:00'),
(10, 12, 1, '深入浅出 MySQL', '9787115191117', '唐汉明', '人民邮电出版社', NULL, 'MySQL 数据库', '软件学院', '/img/book-placeholder.svg', 79.00, 45.00, 'GOOD', '书脊完好，内部干净', 'SQL 优化那章反复看了好几遍。', 'PICKUP', '东区 2 号宿舍楼', '13800000010', 1, 0, 189, 'APPROVED', NULL, 1, '2026-09-12 13:20:00', '2026-09-11 13:20:00'),
(11, 3, 1, 'Linux 内核设计与实现', '9787111462518', 'Robert Love', '机械工业出版社', NULL, 'Linux 内核', '计算机学院', '/img/book-placeholder.svg', 89.00, 55.00, 'GOOD', '有少量批注', '讲内核机制很到位，Linux 课程参考书。', 'PICKUP', '东区 3 号宿舍楼', '13800000001', 1, 0, 142, 'APPROVED', NULL, 1, '2026-09-13 10:00:00', '2026-09-12 10:00:00'),
(12, 4, 1, '鸟哥的 Linux 私房菜（第4版）', '9787115468266', '鸟哥', '人民邮电出版社', '第4版', 'Linux 操作系统', '计算机学院', '/img/book-placeholder.svg', 128.00, 75.00, 'ALMOST_NEW', '有塑封残留，其余全新', '入门首选，通俗易懂。', 'PICKUP', '西区 5 号宿舍楼', '13800000002', 1, 0, 305, 'APPROVED', NULL, 1, '2026-09-14 14:40:00', '2026-09-13 14:40:00'),
(13, 5, 1, '计算机图形学', '9787302515862', '郑洪', '清华大学出版社', NULL, '计算机图形学', '计算机学院', '/img/book-placeholder.svg', 68.00, 36.00, 'GOOD', '有笔记，无缺页', '图形学部分配的实验指导书一起用。', 'PICKUP', '东区 1 号宿舍楼', '13800000003', 1, 0, 98, 'APPROVED', NULL, 1, '2026-09-15 09:50:00', '2026-09-14 09:50:00'),
(14, 6, 1, '数字电路（第5版）', '9787040395203', '康华光', '高等教育出版社', '第5版', '数字电路', '电子信息学院', '/img/book-placeholder.svg', 79.00, 42.00, 'GOOD', '实验报告用得上的版本', '和实验课教材是同一版。', 'PICKUP', '南区 2 号宿舍楼', '13800000004', 1, 0, 121, 'APPROVED', NULL, 1, '2026-09-16 16:30:00', '2026-09-15 16:30:00'),
(15, 7, 1, '模拟电子技术基础（第5版）', '9787040364047', '童诗白', '高等教育出版社', '第5版', '模拟电子技术', '电子信息学院', '/img/book-placeholder.svg', 76.00, 41.00, 'GOOD', '内页干净', '电路分析部分标注很全。', 'PICKUP', '西区 8 号宿舍楼', '13800000005', 1, 0, 110, 'APPROVED', NULL, 1, '2026-09-17 10:20:00', '2026-09-16 10:20:00'),
(16, 8, 1, '电路分析基础（第5版）', '9787040364370', '邱关源', '高等教育出版社', '第5版', '电路分析', '电子信息学院', '/img/book-placeholder.svg', 62.00, 38.00, 'FAIR', '有水渍，不影响阅读', '习题答案另有一本，可以一起谈。', 'PICKUP', '东区 4 号宿舍楼', '13800000006', 0, 1, 87, 'APPROVED', NULL, 1, '2026-09-18 11:40:00', '2026-09-17 11:40:00'),
(17, 9, 1, '概率论与数理统计（第4版）', '9787040535243', '盛骤', '高等教育出版社', '第4版', '概率论与数理统计', '数学学院', '/img/book-placeholder.svg', 52.00, 26.00, 'GOOD', '有笔记', '下半学期要用的书，早点出。', 'PICKUP', '西区 3 号宿舍楼', '13800000007', 1, 0, 163, 'APPROVED', NULL, 1, '2026-09-19 15:00:00', '2026-09-18 15:00:00'),
(18, 10, 1, '高等数学（同济第7版）', '9787040535168', '同济大学数学系', '高等教育出版社', '第7版', '高等数学', '数学学院', '/img/book-placeholder.svg', 78.00, 42.00, 'GOOD', '上下册都有，配套答案一起送', '上下册两本，高数上册。', 'PICKUP', '南区 6 号宿舍楼', '13800000008', 1, 0, 277, 'APPROVED', NULL, 1, '2026-09-20 09:25:00', '2026-09-19 09:25:00'),
(19, 11, 1, '线性代数（同济第6版）', '9787040546164', '同济大学数学系', '高等教育出版社', '第6版', '线性代数', '数学学院', '/img/book-placeholder.svg', 46.00, 24.00, 'ALMOST_NEW', '全新未使用', '几乎全新，低价出。', 'PICKUP', '西区 8 号宿舍楼', '13800000009', 1, 0, 194, 'APPROVED', NULL, 1, '2026-09-21 10:30:00', '2026-09-20 10:30:00'),
(20, 12, 1, '大学英语综合教程（第3版）', '9787544634707', '外研社', '外语教学与研究出版社', '第3版', '大学英语', '外国语学院', '/img/book-placeholder.svg', 56.00, 30.00, 'GOOD', '有录音光盘一起给', '综合教程 1-4 册齐全。', 'PICKUP', '东区 2 号宿舍楼', '13800000010', 1, 0, 158, 'APPROVED', NULL, 1, '2026-09-22 14:10:00', '2026-09-21 14:10:00'),
(21, 3, 2, '考研数学复习全书（张宇）', '9787111728407', '张宇', '北京理工大学出版社', '基础30讲', '考研数学', '数学学院', '/img/book-placeholder.svg', 79.80, 45.00, 'ALMOST_NEW', '几乎全新', '基础阶段用，讲得清楚。', 'PICKUP', '东区 3 号宿舍楼', '13800000001', 0, 1, 480, 'APPROVED', NULL, 1, '2026-09-23 09:30:00', '2026-09-22 09:30:00'),
(22, 4, 2, '考研英语真题解析（黄皮书）', '9787111662034', '何凯文', '世界图书出版公司', '2018版', '考研英语', '外国语学院', '/img/book-placeholder.svg', 89.00, 55.00, 'GOOD', '有少量铅笔标注', '英语真题，必刷。', 'PICKUP', '西区 5 号宿舍楼', '13800000002', 0, 1, 366, 'APPROVED', NULL, 1, '2026-09-24 11:50:00', '2026-09-23 11:50:00'),
(23, 5, 2, '考研政治精讲精练', '9787115462119', '肖秀荣', '中国石化出版社', NULL, '考研政治', '经济学院', '/img/book-placeholder.svg', 68.00, 39.00, 'GOOD', '有笔记', '搭配背诵手册一起出。', 'PICKUP', '东区 1 号宿舍楼', '13800000003', 0, 1, 209, 'APPROVED', NULL, 1, '2026-09-25 13:00:00', '2026-09-24 13:00:00'),
(24, 6, 2, '408 计算机统考辅导（王道）', '9787111715829', '王南茜', '机械工业出版社', '2023版', '考研 408', '计算机学院', '/img/book-placeholder.svg', 108.00, 68.00, 'GOOD', '有划线', '数据结构 + 操作系统 + 网络 + 组成原理四本。', 'PICKUP', '南区 2 号宿舍楼', '13800000004', 0, 1, 431, 'APPROVED', NULL, 1, '2026-09-26 15:40:00', '2026-09-25 15:40:00'),
(25, 7, 3, '算法竞赛入门经典（第2版）', '9787115292823', '刘汝佳', '机械工业出版社', '第2版', '算法竞赛', '软件学院', '/img/book-placeholder.svg', 65.00, 35.00, 'ALMOST_NEW', '几乎全新', 'ICPC 入门经典，值得收藏。', 'PICKUP', '西区 8 号宿舍楼', '13800000005', 0, 1, 252, 'APPROVED', NULL, 1, '2026-09-27 10:10:00', '2026-09-26 10:10:00'),
(26, 8, 3, 'ACM 程序设计竞赛', '9787302426821', '李春葆', '清华大学出版社', NULL, '算法竞赛', '软件学院', '/img/book-placeholder.svg', 58.00, 29.00, 'GOOD', '有习题答案的划线', '经典教材，例题丰富。', 'PICKUP', '东区 4 号宿舍楼', '13800000006', 1, 0, 91, 'REJECTED', '图片缺失，请补拍封面与内页后再提交', 1, '2026-09-28 11:20:00', '2026-09-27 11:20:00'),
(27, 9, 3, '算法设计与分析基础', '9787111425168', 'Alfred V. Aho', '人民邮电出版社', '第3版', '算法设计与分析', '计算机学院', '/img/book-placeholder.svg', 89.00, 48.00, 'GOOD', '完好', '英文原版，参考书。', 'PICKUP', '西区 3 号宿舍楼', '13800000007', 1, 0, 76, 'REJECTED', 'ISBN 与出版信息填写有误，请核对后重新提交', 1, '2026-09-29 14:00:00', '2026-09-28 14:00:00'),
(28, 10, 4, 'Python 编程：从入门到实践（第3版）', '9787115546081', '埃里克·马瑟斯', '人民邮电出版社', '第3版', 'Python 程序设计', '外国语学院', '/img/book-placeholder.svg', 89.00, 52.00, 'ALMOST_NEW', '几乎全新', '入门首选，上机课在用。', 'PICKUP', '南区 6 号宿舍楼', '13800000008', 1, 0, 22, 'PENDING', NULL, NULL, NULL, '2026-09-29 09:30:00'),
(29, 11, 4, '机器学习（西瓜书）', '9787302423287', '周志华', '清华大学出版社', NULL, '机器学习', '数学学院', '/img/book-placeholder.svg', 88.00, 58.00, 'GOOD', '有笔记', '经典教材，适合自学。', 'PICKUP', '西区 8 号宿舍楼', '13800000009', 1, 0, 35, 'PENDING', NULL, NULL, NULL, '2026-09-30 10:50:00'),
(30, 12, 5, '深入理解计算机系统（第3版）', '9787111544937', 'Randal E. Bryant', '机械工业出版社', '第3版', '计算机系统基础', '计算机学院', '/img/book-placeholder.svg', 139.00, 78.00, 'GOOD', '有少量划线', 'CSAPP，经典中的经典。', 'PICKUP', '东区 2 号宿舍楼', '13800000010', 1, 0, 48, 'PENDING', NULL, NULL, NULL, '2026-10-01 16:00:00')
;

-- ---------- 教材图片（每本 2 张，sort_order=0 为封面） ----------
INSERT INTO `textbook_image` (`textbook_id`, `image_url`, `sort_order`)
SELECT `id`, '/img/book-placeholder.svg', 0 FROM `textbook`;
INSERT INTO `textbook_image` (`textbook_id`, `image_url`, `sort_order`)
SELECT `id`, '/img/book-placeholder.svg', 1 FROM `textbook`;

-- ---------- 订单（25 条，覆盖全部 9 种状态） ----------
INSERT INTO `orders`
(`id`, `order_no`, `textbook_id`, `buyer_id`, `seller_id`, `quantity`, `unit_price`, `total_amount`,
 `trade_method`, `receiver_name`, `receiver_phone`, `address`, `remark`, `status`, `cancel_reason`, `refund_reason`,
 `paid_at`, `completed_at`, `created_at`) VALUES
(1,  'TB20260915100001', 4,  3,  6,  1, 79.00, 79.00, 'PICKUP',  '张明远', '13910000001', '东区 3 号宿舍楼',  '开学前联系',       'PENDING_CONFIRM', NULL, NULL, NULL, NULL, '2026-09-15 10:00:01'),
(2,  'TB20260915100002', 5,  4,  7,  1, 39.00, 39.00, 'PICKUP',  '李思远', '13910000002', '西区 5 号宿舍楼',  '周三下午可以吗',   'PENDING_PAYMENT',  NULL, NULL, '2026-09-16 09:10:00', NULL, '2026-09-15 10:05:02'),
(3,  'TB20260916100003', 7,  5,  9,  1, 85.00, 85.00, 'PICKUP',  '王雨欣', '13910000003', '东区 1 号宿舍楼',  '晚自习前来取',     'PENDING_DELIVER',  NULL, NULL, '2026-09-17 14:20:00', NULL, '2026-09-16 10:03:03'),
(4,  'TB20260917100004', 9,  6,  11, 1, 59.00, 59.00, 'PICKUP',  '陈子轩', '13910000004', '南区 2 号宿舍楼',  '急用，谢谢',       'PENDING_REVIEW',   NULL, NULL, '2026-09-18 10:00:00', NULL, '2026-09-17 11:11:04'),
(5,  'TB20260910100005', 1,  4,  3,  1, 22.00, 22.00, 'PICKUP',  '李思远', '13910000002', '东区 3 号宿舍楼',  NULL, 'COMPLETED',      NULL, NULL, '2026-09-11 09:00:00', '2026-09-13 19:30:00', '2026-09-10 10:20:05'),
(6,  'TB20260911100006', 2,  5,  4,  1, 25.00, 25.00, 'PICKUP',  '王雨欣', '13910000003', '西区 5 号宿舍楼',  NULL, 'COMPLETED',      NULL, NULL, '2026-09-12 10:00:00', '2026-09-14 18:00:00', '2026-09-11 11:22:06'),
(7,  'TB20260912100007', 3,  6,  5,  1, 32.00, 32.00, 'PICKUP',  '陈子轩', '13910000004', '东区 1 号宿舍楼',  NULL, 'COMPLETED',      NULL, NULL, '2026-09-13 10:00:00', '2026-09-15 20:10:00', '2026-09-12 12:31:07'),
(8,  'TB20260913100008', 10, 7,  12, 1, 45.00, 45.00, 'PICKUP',  '刘梦琪', '13910000005', '西区 8 号宿舍楼',  '先留着，不急',     'CANCELLED',       '临时不需要了', NULL, NULL, NULL, '2026-09-13 14:02:08'),
(9,  'TB20260914100009', 11, 8,  3,  1, 55.00, 55.00, 'PICKUP',  '赵一鸣', '13910000006', '东区 4 号宿舍楼',  NULL, 'CANCELLED',       '已从其他渠道买到', NULL, NULL, NULL, '2026-09-14 15:33:09'),
(10, 'TB20260918100010', 12, 9,  4,  1, 75.00, 75.00, 'PICKUP',  '孙博文', '13910000007', '西区 3 号宿舍楼',  NULL, 'REJECTED',       '书已答应转给同学', NULL, NULL, NULL, '2026-09-18 16:04:10'),
(11, 'TB20260919100011', 13, 10, 5,  1, 36.00, 36.00, 'PICKUP',  '周雅琴', '13910000008', '东区 1 号宿舍楼',  NULL, 'REJECTED',       '抱歉，已被预订', NULL, NULL, NULL, '2026-09-19 09:05:11'),
(12, 'TB20260920100012', 14, 11, 6,  1, 42.00, 42.00, 'PICKUP',  '吴昊天', '13910000009', '南区 2 号宿舍楼',  '书有缺页，申请退款', 'REFUNDING',    NULL, '书中有 3 页缺页', NULL, NULL, '2026-09-20 10:36:12'),
(13, 'TB20260921100013', 15, 12, 7,  1, 41.00, 41.00, 'PICKUP',  '郑小满', '13910000010', '西区 8 号宿舍楼',  '和描述不符',       'REFUNDING',        NULL, '成色与描述严重不符', NULL, NULL, '2026-09-21 11:47:13'),
(14, 'TB20260922100014', 16, 3,  8,  1, 38.00, 38.00, 'PICKUP',  '张明远', '13910000001', '东区 4 号宿舍楼',  NULL, 'REFUNDED',        NULL, '卖家同意退款', NULL, NULL, '2026-09-22 13:18:14'),
(15, 'TB20260923100015', 17, 4,  9,  1, 26.00, 26.00, 'PICKUP',  '李思远', '13910000002', '西区 3 号宿舍楼',  NULL, 'REFUNDED',        NULL, '双方协商一致', NULL, NULL, '2026-09-23 14:29:15'),
(16, 'TB20260924100016', 18, 5,  10, 1, 42.00, 42.00, 'PICKUP',  '王雨欣', '13910000003', '南区 6 号宿舍楼',  '想要上下册',       'PENDING_CONFIRM', NULL, NULL, NULL, NULL, '2026-09-24 15:40:16'),
(17, 'TB20260925100017', 19, 6,  11, 1, 24.00, 24.00, 'PICKUP',  '陈子轩', '13910000004', '西区 8 号宿舍楼',  NULL, 'PENDING_PAYMENT',  NULL, NULL, NULL, NULL, '2026-09-25 16:51:17'),
(18, 'TB20260926100018', 20, 7,  12, 1, 30.00, 30.00, 'PICKUP',  '刘梦琪', '13910000005', '东区 2 号宿舍楼',  '希望有光盘',       'PENDING_DELIVER',  NULL, NULL, '2026-09-27 10:00:00', NULL, '2026-09-26 09:02:18'),
(19, 'TB20260927100019', 6,  3,  8,  1, 28.00, 28.00, 'PICKUP',  '张明远', '13910000001', '东区 4 号宿舍楼',  NULL, 'COMPLETED',      NULL, NULL, '2026-09-28 11:00:00', '2026-09-30 19:00:00', '2026-09-27 10:13:19'),
(20, 'TB20260928100020', 8,  4,  10, 1, 68.00, 68.00, 'EXPRESS', '李思远', '13910000002', '江苏省南京市玄武区某街道 1 号', NULL, 'COMPLETED', NULL, NULL, '2026-09-29 12:00:00', '2026-10-02 20:00:00', '2026-09-28 11:24:20'),
(21, 'TB20260929100021', 21, 5,  3,  1, 45.00, 45.00, 'PICKUP',  '王雨欣', '13910000003', '东区 3 号宿舍楼',  NULL, 'COMPLETED',      NULL, NULL, '2026-09-30 09:30:00', '2026-10-03 18:00:00', '2026-09-29 12:35:21'),
(22, 'TB20260930100022', 22, 6,  4,  1, 55.00, 55.00, 'PICKUP',  '陈子轩', '13910000004', '西区 5 号宿舍楼',  NULL, 'COMPLETED',      NULL, NULL, '2026-10-01 10:00:00', '2026-10-04 19:30:00', '2026-09-30 13:46:22'),
(23, 'TB20261001100023', 23, 7,  5,  1, 39.00, 39.00, 'PICKUP',  '刘梦琪', '13910000005', '东区 1 号宿舍楼',  NULL, 'COMPLETED',      NULL, NULL, '2026-10-02 11:00:00', '2026-10-05 17:20:00', '2026-10-01 09:57:23'),
(24, 'TB20261002100024', 24, 8,  6,  1, 68.00, 68.00, 'PICKUP',  '赵一鸣', '13910000006', '南区 2 号宿舍楼',  NULL, 'COMPLETED',      NULL, NULL, '2026-10-03 14:00:00', '2026-10-06 20:00:00', '2026-10-02 11:08:24'),
(25, 'TB20261003100025', 25, 9,  7,  1, 35.00, 35.00, 'PICKUP',  '孙博文', '13910000007', '西区 8 号宿舍楼',  NULL, 'COMPLETED',      NULL, NULL, '2026-10-04 15:00:00', '2026-10-07 18:40:00', '2026-10-03 12:19:25');

-- ---------- 评价（20 条，覆盖 10 笔已完成订单的双向评价） ----------
INSERT INTO `review` (`order_id`, `textbook_id`, `reviewer_id`, `reviewee_id`, `rating`, `content`, `is_anonymous`, `created_at`) VALUES
(5,  1,  4,  3,  5, '书保存得很好，笔记还帮了我不少忙，价格也实惠，推荐！', 0, '2026-09-13 20:00:00'),
(5,  1,  3,  4,  5, '买家很守时，当面交接很顺利。', 0, '2026-09-13 20:05:00'),
(6,  2,  5,  4,  4, '书基本全新，和描述一致，就是快递有点慢。', 0, '2026-09-14 18:30:00'),
(6,  2,  4,  5,  5, '沟通顺畅，交易愉快。', 0, '2026-09-14 18:35:00'),
(7,  3,  6,  5,  5, '重点标注得很全，比借图书馆的还方便。', 0, '2026-09-15 20:20:00'),
(7,  3,  5,  6,  5, '爽快买家，直接付款。', 0, '2026-09-15 20:25:00'),
(19, 6,  3,  8,  3, '有水渍那几页其实有点影响阅读，其余都还行。', 0, '2026-09-30 19:10:00'),
(19, 6,  8,  3,  4, '沟通及时，书已交付。', 0, '2026-09-30 19:15:00'),
(20, 8,  4,  10, 5, '几乎全新，附带书签，下次还会来买。', 0, '2026-10-02 20:10:00'),
(20, 8,  10, 4,  5, '买家很nice，付款很快。', 0, '2026-10-02 20:15:00'),
(21, 21, 5,  3,  5, '考研数学讲得比老师清楚，基础阶段强烈推荐。', 0, '2026-10-03 18:10:00'),
(21, 21, 3,  5,  4, '很顺利，成交。', 0, '2026-10-03 18:15:00'),
(22, 22, 6,  4,  4, '真题解析很详细，答案解析尤其好。', 1, '2026-10-04 19:40:00'),
(22, 22, 4,  6,  5, '守时的好买家。', 0, '2026-10-04 19:45:00'),
(23, 23, 7,  5,  5, '背诵手册一起给了，价格很划算。', 0, '2026-10-05 17:30:00'),
(23, 23, 5,  7,  5, '很干脆的一笔交易。', 0, '2026-10-05 17:35:00'),
(24, 24, 8,  6,  4, '王道四本一起买很划算，个别书有划线但不影响。', 0, '2026-10-06 20:10:00'),
(24, 24, 6,  8,  5, '买家很爽快。', 0, '2026-10-06 20:15:00'),
(25, 25, 9,  7,  5, '算法竞赛入门经典，示例代码都能跑。', 0, '2026-10-07 18:50:00'),
(25, 25, 7,  9,  5, '很愉快的交易。', 0, '2026-10-07 18:55:00');

-- ---------- 收藏（15 条） ----------
INSERT INTO `favorite` (`user_id`, `textbook_id`, `created_at`) VALUES
(3,  7,  '2026-09-09 10:00:00'), (3,  9,  '2026-09-10 10:00:00'), (3,  24, '2026-09-26 10:00:00'),
(4,  3,  '2026-09-12 11:00:00'), (4,  21, '2026-09-23 11:00:00'), (4,  25, '2026-09-27 11:00:00'),
(5,  1,  '2026-09-11 12:00:00'), (5,  17, '2026-09-19 12:00:00'), (5,  24, '2026-09-26 12:00:00'),
(6,  5,  '2026-09-13 13:00:00'), (6,  22, '2026-09-24 13:00:00'), (6,  30, '2026-10-02 13:00:00'),
(7,  4,  '2026-09-14 14:00:00'), (7,  19, '2026-09-21 14:00:00'),
(8,  2,  '2026-09-15 15:00:00');

-- ---------- 站内消息（12 条） ----------
INSERT INTO `message` (`receiver_id`, `sender_id`, `type`, `title`, `content`, `ref_type`, `ref_id`, `is_read`, `created_at`) VALUES
(6,  3,  'ORDER', '您有新的订单',   '张明远 拍下了《Java 核心技术（卷I）》，请及时确认。', 'ORDER',   1, 0, '2026-09-15 10:00:02'),
(3,  NULL,'ORDER', '订单已被卖家接受', '卖家已接受您的订单，请在 24 小时内完成支付。', 'ORDER',  1, 0, '2026-09-15 11:00:00'),
(7,  4,  'ORDER', '您有新的订单',   '李思远 拍下了《数据库系统概论（第5版）》。', 'ORDER',  2, 1, '2026-09-15 10:05:03'),
(9,  5,  'ORDER', '请确认发货',     '买家已完成付款，请尽快安排交付。', 'ORDER',   3, 0, '2026-09-17 14:20:01'),
(4,  NULL,'ORDER', '请及时支付',     '您的订单已等待付款，请尽快完成支付以免超时取消。', 'ORDER', 2, 0, '2026-09-16 09:10:02'),
(8,  10, 'AUDIT', '教材审核通过',   '您发布的《深入理解 Java 虚拟机（第3版）》已通过审核，已在教材广场展示。', 'TEXTBOOK', 8, 1, '2026-09-09 09:16:00'),
(8,  9,  'AUDIT', '教材审核未通过', '您发布的《算法设计与分析基础》被驳回：ISBN 与出版信息填写有误。', 'TEXTBOOK', 27, 0, '2026-09-28 14:00:02'),
(3,  4,  'REVIEW', '您收到一条评价', '买家给您留下了 5 星好评。', 'REVIEW',  5, 0, '2026-09-13 20:05:01'),
(10, 9,  'SYSTEM', '教材降价提醒',  '您收藏的《编译原理（第2版）》价格有变动，快去看看吧。', 'TEXTBOOK', 6, 0, '2026-09-20 10:00:00'),
(3,  NULL,'SYSTEM', '欢迎使用校园二手教材交易系统', '发布你的闲置教材，让它找到下一位主人。', NULL, NULL, 1, '2026-08-05 10:12:00'),
(5,  NULL,'REPORT', '举报已受理',     '管理员已处理你提交的举报，感谢你的反馈。', 'REPORT',  1, 0, '2026-09-22 09:30:00'),
(9,  NULL,'ORDER', '订单已完成',     '交易已完成，快去评价一下吧。', 'ORDER',   7, 0, '2026-09-15 20:10:02');

-- ---------- 举报（5 条） ----------
INSERT INTO `report` (`reporter_id`, `target_type`, `target_id`, `reason`, `content`, `status`, `handler_id`, `handle_remark`, `created_at`, `handled_at`) VALUES
(3,  'TEXTBOOK', 26, '图片缺失',   '该教材没有上传实拍图，怀疑是翻新书。', 'PENDING',  NULL, NULL, '2026-09-28 12:00:00', NULL),
(4,  'TEXTBOOK', 30, '信息存疑',   'ISBN 与实际版本对不上。',           'PENDING',  NULL, NULL, '2026-10-02 09:30:00', NULL),
(5,  'REVIEW',   19, '恶意评价',   '与实际交易情况不符。',               'HANDLED',  1,   '已删除该评价', '2026-09-29 10:00:00', '2026-09-29 15:00:00'),
(6,  'USER',     9,  '虚假信息',   '该用户发布的教材描述多次不符。',     'HANDLED',  2,   '已下架相关教材并警告用户', '2026-09-25 11:00:00', '2026-09-26 10:00:00'),
(7,  'TEXTBOOK', 13, '价格异常',   '定价明显低于市场价，疑似引流。',     'IGNORED',  1,   '核实后确为正常二手价，举报不成立', '2026-09-20 14:00:00', '2026-09-21 09:00:00');

-- ---------- 管理操作日志（6 条） ----------
INSERT INTO `admin_log` (`admin_id`, `action`, `target_type`, `target_id`, `detail`, `ip`, `created_at`) VALUES
(1, 'BOOK_AUDIT',  'TEXTBOOK', 26, '审核教材《ACM 程序设计竞赛》并驳回：图片缺失', '127.0.0.1', '2026-09-27 11:20:05'),
(1, 'BOOK_AUDIT',  'TEXTBOOK', 27, '审核教材《算法设计与分析基础》并驳回：ISBN 有误', '127.0.0.1', '2026-09-28 14:00:05'),
(2, 'REVIEW_DELETE','REVIEW',   19, '删除违规评价', '127.0.0.1', '2026-09-29 15:00:05'),
(2, 'USER_WARN',   'USER',      9,  '警告用户并下架相关教材', '127.0.0.1', '2026-09-26 10:00:05'),
(1, 'REPORT_HANDLE','REPORT',   5,  '处理举报：核实后不成立', '127.0.0.1', '2026-09-21 09:00:05'),
(1, 'CATEGORY_ADD', 'CATEGORY', 5,  '新增类别：其他闲置', '127.0.0.1', '2026-08-05 09:00:05');
