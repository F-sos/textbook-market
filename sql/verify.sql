-- =============================================================================
--  数据库自检脚本：验证表结构、种子数据与外键一致性
--  用法：mysql -uroot -p textbook_market < sql/verify.sql
-- =============================================================================

SELECT '=== 1. 表清单 ===' AS '';
SELECT TABLE_NAME AS `表名`, TABLE_COMMENT AS `说明`, TABLE_ROWS AS `估算行数`
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'textbook_market'
ORDER BY TABLE_NAME;

SELECT '=== 2. 各表实际行数 ===' AS '';
SELECT 'user' AS t, COUNT(*) AS n FROM user
UNION ALL SELECT 'category', COUNT(*) FROM category
UNION ALL SELECT 'textbook', COUNT(*) FROM textbook
UNION ALL SELECT 'textbook_image', COUNT(*) FROM textbook_image
UNION ALL SELECT 'orders', COUNT(*) FROM orders
UNION ALL SELECT 'review', COUNT(*) FROM review
UNION ALL SELECT 'favorite', COUNT(*) FROM favorite
UNION ALL SELECT 'message', COUNT(*) FROM message
UNION ALL SELECT 'report', COUNT(*) FROM report
UNION ALL SELECT 'admin_log', COUNT(*) FROM admin_log;

SELECT '=== 3. 教材审核状态分布（应为 APPROVED 25 / REJECTED 2 / PENDING 3）===' AS '';
SELECT audit_status, COUNT(*) AS n FROM textbook GROUP BY audit_status ORDER BY n DESC;

SELECT '=== 4. 订单状态分布（应覆盖 9 种状态）===' AS '';
SELECT status, COUNT(*) AS n FROM orders GROUP BY status ORDER BY n DESC;

SELECT '=== 5. 教材库存/销量分布 ===' AS '';
SELECT
    SUM(CASE WHEN stock = 0 THEN 1 ELSE 0 END)                            AS `售罄`,
    SUM(CASE WHEN stock > 0 AND audit_status = 'APPROVED' THEN 1 ELSE 0 END) AS `在售`,
    SUM(sales)                                                            AS `总成交量`
FROM textbook;

SELECT '=== 6. 中文内容完整性抽查（前 5 本教材）===' AS '';
SELECT id, title, author, publisher, condition_level, price, audit_status
FROM textbook ORDER BY id LIMIT 5;

SELECT '=== 7. 评价聚合抽查（教材 1、7、24）===' AS '';
SELECT textbook_id,
       ROUND(AVG(rating), 2) AS `平均分`,
       COUNT(*)              AS `评价数`,
       SUM(CASE WHEN rating >= 4 THEN 1 ELSE 0 END) AS `好评数`
FROM review
WHERE textbook_id IN (1, 7, 24)
GROUP BY textbook_id;

SELECT '=== 8. 外键一致性检查（应全部为 0）===' AS '';
SELECT '订单指向不存在的教材' AS `检查项`, COUNT(*) AS `异常数` FROM orders o LEFT JOIN textbook t ON o.textbook_id = t.id WHERE t.id IS NULL
UNION ALL SELECT '订单指向不存在的用户', COUNT(*) FROM orders o LEFT JOIN user u ON o.buyer_id = u.id WHERE u.id IS NULL
UNION ALL SELECT '评价指向不存在的订单', COUNT(*) FROM review r LEFT JOIN orders o ON r.order_id = o.id WHERE o.id IS NULL
UNION ALL SELECT '评价重复（同订单同评价人）', COUNT(*) FROM (SELECT order_id, reviewer_id FROM review GROUP BY order_id, reviewer_id HAVING COUNT(*) > 1) x
UNION ALL SELECT '卖家与教材卖家不一致', COUNT(*) FROM orders o JOIN textbook t ON o.textbook_id = t.id WHERE o.seller_id <> t.seller_id
UNION ALL SELECT '买家等于卖家（自购）', COUNT(*) FROM orders WHERE buyer_id = seller_id
UNION ALL SELECT '非已完成订单产生了评价', COUNT(*) FROM review r JOIN orders o ON r.order_id = o.id WHERE o.status <> 'COMPLETED';

SELECT '=== 9. 订单状态 × 教材审核状态交叉校验 ===' AS '';
SELECT o.status, t.audit_status, COUNT(*) AS n
FROM orders o JOIN textbook t ON o.textbook_id = t.id
GROUP BY o.status, t.audit_status ORDER BY o.status;

SELECT '=== 10. 后台看板核心指标 ===' AS '';
SELECT
    (SELECT COUNT(*) FROM textbook WHERE is_deleted = 0)                                   AS `教材总数`,
    (SELECT COUNT(*) FROM textbook WHERE audit_status = 'APPROVED' AND stock > 0)          AS `在售教材`,
    (SELECT COUNT(*) FROM textbook WHERE audit_status = 'PENDING')                          AS `待审核教材`,
    (SELECT COUNT(*) FROM orders)                                                           AS `订单总数`,
    (SELECT COUNT(*) FROM orders WHERE status = 'COMPLETED')                                AS `已完成订单`,
    (SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status = 'COMPLETED')         AS `成交额GMV`,
    (SELECT COUNT(*) FROM user WHERE role = 'STUDENT')                                      AS `学生数`,
    (SELECT COUNT(*) FROM review)                                                           AS `评价总数`,
    (SELECT ROUND(AVG(rating), 2) FROM review)                                             AS `平均评分`;

SELECT '=== 11. 热门教材 Top5 ===' AS '';
SELECT t.id, t.title, COUNT(o.id) AS `订单数`
FROM orders o JOIN textbook t ON o.textbook_id = t.id
WHERE o.status = 'COMPLETED'
GROUP BY t.id, t.title ORDER BY `订单数` DESC, t.id LIMIT 5;
