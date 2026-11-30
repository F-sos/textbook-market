-- =============================================================================
--  开发期一键重建数据库
--  用法（MySQL 命令行）：
--    mysql -uroot -p < sql/reset.sql
--  注意：SOURCE 路径需使用 / 分隔符，且为绝对路径
-- =============================================================================

DROP DATABASE IF EXISTS `textbook_market`;
SOURCE C:/Users/lenovo/textbook-market/sql/init.sql;

SELECT '数据库已重建完成' AS result;
