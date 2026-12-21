-- ============================================================
--  warehouse 仓库管理系统（精简版）—— 演示数据
--  前置：已执行 01_schema.sql、02_init_data.sql
--  库存由单据实时汇总：已审核入库 - 已审核出库
-- ============================================================

USE warehouse;
SET NAMES utf8mb4;

-- 商品
INSERT INTO goods (id, goods_no, goods_name, spec, unit, unit_price, safety_qty, status, remark, create_time, update_time) VALUES
(1, 'SPU-1001', '无线鼠标',     '2.4G 黑色',     '1',  59.90,  20.00, 1, NULL,       '2026-12-21 09:20:00', '2026-12-21 09:20:00'),
(2, 'SPU-1002', '机械键盘',     '87 键 青轴',    '1', 219.00,  10.00, 1, NULL,       '2026-12-21 09:20:00', '2026-12-21 09:20:00'),
(3, 'SPU-1003', '24 寸显示器',  '1080P IPS',     '1', 799.00,   5.00, 1, '含支架',   '2026-12-21 09:20:00', '2026-12-21 09:20:00'),
(4, 'SPU-1004', 'A4 复印纸',    '70g 500张/包',  '2',  22.50,  50.00, 1, NULL,       '2026-12-21 09:20:00', '2026-12-21 09:20:00'),
(5, 'SPU-1005', '中性笔',       '0.5mm 黑色',    '2',   1.50, 200.00, 1, '按箱销售', '2026-12-21 09:20:00', '2026-12-21 09:20:00');

-- 入库单（1 已审核、1 待审核）
INSERT INTO inbound_order (id, order_no, in_type, total_qty, total_amt, status, remark, create_by, create_time, audit_by, audit_time) VALUES
(1, 'RK202612210001', '1', 120.00, 10370.00, 2, '首批采购入库', 'admin', '2026-12-21 09:40:00', 'admin', '2026-12-21 10:00:00'),
(2, 'RK202612210002', '1', 500.00, 11250.00, 1, '待审核测试单据', 'admin', '2026-12-21 09:45:00', NULL, NULL);

INSERT INTO inbound_order_item (order_id, goods_id, in_qty, unit_price, total_amt, remark) VALUES
(1, 1, 100.00,  59.90, 5990.00, NULL),
(1, 2,  20.00, 219.00, 4380.00, NULL),
(2, 4, 500.00,  22.50, 11250.00, NULL);

-- 出库单（已审核）
INSERT INTO outbound_order (id, order_no, customer_name, out_type, total_qty, total_amt, status, remark, create_by, create_time, audit_by, audit_time) VALUES
(1, 'CK202612210001', '天津天狮学院信息与人工智能学院', '1', 5.00, 299.50, 2, '实训室领用', 'admin', '2026-12-21 10:30:00', 'admin', '2026-12-21 11:00:00');

INSERT INTO outbound_order_item (order_id, goods_id, out_qty, unit_price, total_amt, remark) VALUES
(1, 1, 5.00, 59.90, 299.50, NULL);

-- 汇总后的库存（预期）：
-- 无线鼠标 100-5=95（安全 20，正常）
-- 机械键盘 20（安全 10，正常）
-- 显示器 0（安全 5，低于安全库存）
-- 复印纸 0（500 在待审核单里不算，低于安全库存）
-- 中性笔 0（低于安全库存）
