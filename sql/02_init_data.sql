-- ============================================================
--  warehouse 仓库管理系统（精简版）—— 初始数据
--  前置：已执行 01_schema.sql
--  测试账号：admin / 123456
--  密码算法：password = MD5(salt + 明文)（32 位小写）
-- ============================================================

USE warehouse;
SET NAMES utf8mb4;

INSERT INTO `user` (id, username, password, salt, real_name, phone, status, deleted, create_time, update_time) VALUES
(1, 'admin', 'e85f225e62d65bba4f03e6aaf7dd7c9c', '3f9a1c7b5d2e48a691b0c3d5e7f20814', '管理员', '13800000001', 1, 0, '2026-12-21 09:00:00', '2026-12-21 09:00:00');
