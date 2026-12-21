-- ============================================================
--  warehouse 仓库管理系统 —— 初始数据（角色 / 账号 / 菜单权限 / 字典）
--  前置：已执行 01_schema.sql
--  密码统一 123456，算法 password = MD5(salt + 明文)（32 位小写）
-- ============================================================

USE warehouse;
SET NAMES utf8mb4;

-- ------------------------------------------------------------
-- 1. 角色
-- ------------------------------------------------------------
INSERT INTO `role` (id, role_name, role_code, remark, create_time) VALUES
(1, '超级管理员', 'admin',  '全部权限',                          '2026-12-21 09:00:00'),
(2, '仓库管理员', 'keeper', '出入库查询、库存查询、商品查看',    '2026-12-21 09:00:00'),
(3, '采购员',     'buyer',  '基础资料维护、入库单',              '2026-12-21 09:00:00'),
(4, '销售员',     'seller', '出库单、库存查询',                  '2026-12-21 09:00:00');

-- ------------------------------------------------------------
-- 2. 账号（admin / keeper / buyer / seller，密码均 123456）
-- ------------------------------------------------------------
INSERT INTO `user` (id, username, password, salt, real_name, phone, status, deleted, create_time, update_time) VALUES
(1, 'admin',  'e85f225e62d65bba4f03e6aaf7dd7c9c', '3f9a1c7b5d2e48a691b0c3d5e7f20814', '徐培博', '13800000001', 1, 0, '2026-12-21 09:00:00', '2026-12-21 09:00:00'),
(2, 'keeper', '44e57f9da2470aad290018b3ce93241f', '7c2b9e4d6a1f3b058d7e2c4a9f6b1d83', '佟文祺', '13800000002', 1, 0, '2026-12-21 09:00:00', '2026-12-21 09:00:00'),
(3, 'buyer',  '65b9805b529b9617c65c0f631357de16', '1d5e8f3a7b2c49061e5d8a3b7c9f2046', '朱栗坤', '13800000003', 1, 0, '2026-12-21 09:00:00', '2026-12-21 09:00:00'),
(4, 'seller', 'f7a8fbbc95ccbd726297b07287052fcf', '9b4c7e2a5d8f30164c7b9e2d5a8f3107', '刘子铭', '13800000004', 1, 0, '2026-12-21 09:00:00', '2026-12-21 09:00:00');

INSERT INTO user_role (user_id, role_id) VALUES (1, 1), (2, 2), (3, 3), (4, 4);

-- ------------------------------------------------------------
-- 3. 菜单树：M目录 / C菜单 / F按钮（perms 码见 docs/命名规范.md §6）
-- ------------------------------------------------------------
INSERT INTO `menu` (id, parent_id, menu_name, menu_type, path, perms, icon, sort, visible) VALUES
-- 一级目录
(1,  0, '系统管理',   'M', '#',        NULL, 'Setting',        90, 1),
(2,  0, '基础资料',   'M', '#',        NULL, 'Files',          20, 1),
(3,  0, '出入库业务', 'M', '#',        NULL, 'Sort',           30, 1),
(4,  0, '库存管理',   'M', '#',        NULL, 'Box',            40, 1),
-- 系统管理
(10, 1, '用户管理',   'C', '/user',    NULL, 'User',           10, 1),
(11, 1, '角色管理',   'C', '/role',    NULL, 'Lock',           20, 1),
(12, 1, '菜单管理',   'C', '/menu',    NULL, 'Menu',           30, 1),
(13, 1, '数据字典',   'C', '/dict',    NULL, 'Notebook',       40, 1),
(14, 1, '操作日志',   'C', '/log',     NULL, 'Tickets',        50, 1),
(1001, 10, '用户查询', 'F', NULL, 'user:list',   NULL, 10, 1),
(1002, 10, '用户新增', 'F', NULL, 'user:add',    NULL, 20, 1),
(1003, 10, '用户修改', 'F', NULL, 'user:edit',   NULL, 30, 1),
(1004, 10, '用户删除', 'F', NULL, 'user:delete', NULL, 40, 1),
(1005, 10, '重置密码', 'F', NULL, 'user:reset',  NULL, 50, 1),
(1006, 10, '分配角色', 'F', NULL, 'user:role',   NULL, 60, 1),
(1101, 11, '角色查询', 'F', NULL, 'role:list',   NULL, 10, 1),
(1102, 11, '角色新增', 'F', NULL, 'role:add',    NULL, 20, 1),
(1103, 11, '角色修改', 'F', NULL, 'role:edit',   NULL, 30, 1),
(1104, 11, '角色删除', 'F', NULL, 'role:delete', NULL, 40, 1),
(1105, 11, '分配菜单', 'F', NULL, 'role:auth',   NULL, 50, 1),
(1201, 12, '菜单查询', 'F', NULL, 'menu:list',   NULL, 10, 1),
(1202, 12, '菜单新增', 'F', NULL, 'menu:add',    NULL, 20, 1),
(1203, 12, '菜单修改', 'F', NULL, 'menu:edit',   NULL, 30, 1),
(1204, 12, '菜单删除', 'F', NULL, 'menu:delete', NULL, 40, 1),
(1301, 13, '字典查询', 'F', NULL, 'dict:list',   NULL, 10, 1),
(1302, 13, '字典新增', 'F', NULL, 'dict:add',    NULL, 20, 1),
(1303, 13, '字典修改', 'F', NULL, 'dict:edit',   NULL, 30, 1),
(1304, 13, '字典删除', 'F', NULL, 'dict:delete', NULL, 40, 1),
(1401, 14, '日志查询', 'F', NULL, 'log:list',    NULL, 10, 1),
(1402, 14, '日志删除', 'F', NULL, 'log:delete',  NULL, 20, 1),
-- 基础资料
(20, 2, '商品分类',   'C', '/category', NULL, 'PriceTag',      10, 1),
(21, 2, '商品信息',   'C', '/goods',    NULL, 'Goods',         20, 1),
(22, 2, '供应商管理', 'C', '/supplier', NULL, 'OfficeBuilding',30, 1),
(2001, 20, '分类查询', 'F', NULL, 'category:list',   NULL, 10, 1),
(2002, 20, '分类新增', 'F', NULL, 'category:add',    NULL, 20, 1),
(2003, 20, '分类修改', 'F', NULL, 'category:edit',   NULL, 30, 1),
(2004, 20, '分类删除', 'F', NULL, 'category:delete', NULL, 40, 1),
(2101, 21, '商品查询', 'F', NULL, 'goods:list',      NULL, 10, 1),
(2102, 21, '商品新增', 'F', NULL, 'goods:add',       NULL, 20, 1),
(2103, 21, '商品修改', 'F', NULL, 'goods:edit',      NULL, 30, 1),
(2104, 21, '商品删除', 'F', NULL, 'goods:delete',    NULL, 40, 1),
(2201, 22, '供应商查询', 'F', NULL, 'supplier:list',   NULL, 10, 1),
(2202, 22, '供应商新增', 'F', NULL, 'supplier:add',    NULL, 20, 1),
(2203, 22, '供应商修改', 'F', NULL, 'supplier:edit',   NULL, 30, 1),
(2204, 22, '供应商删除', 'F', NULL, 'supplier:delete', NULL, 40, 1),
-- 出入库业务
(30, 3, '入库单管理', 'C', '/inbound',  NULL, 'Download',       10, 1),
(31, 3, '出库单管理', 'C', '/outbound', NULL, 'Upload',         20, 1),
(3001, 30, '入库查询', 'F', NULL, 'inbound:list',   NULL, 10, 1),
(3002, 30, '入库新增', 'F', NULL, 'inbound:add',    NULL, 20, 1),
(3003, 30, '入库修改', 'F', NULL, 'inbound:edit',   NULL, 30, 1),
(3004, 30, '入库删除', 'F', NULL, 'inbound:delete', NULL, 40, 1),
(3005, 30, '入库审核', 'F', NULL, 'inbound:audit',  NULL, 50, 1),
(3101, 31, '出库查询', 'F', NULL, 'outbound:list',   NULL, 10, 1),
(3102, 31, '出库新增', 'F', NULL, 'outbound:add',    NULL, 20, 1),
(3103, 31, '出库修改', 'F', NULL, 'outbound:edit',   NULL, 30, 1),
(3104, 31, '出库删除', 'F', NULL, 'outbound:delete', NULL, 40, 1),
(3105, 31, '出库审核', 'F', NULL, 'outbound:audit',  NULL, 50, 1),
-- 库存管理
(40, 4, '库存查询', 'C', '/inventory', NULL, 'DataLine',       10, 1),
(4001, 40, '库存列表', 'F', NULL, 'inventory:list',   NULL, 10, 1),
(4002, 40, '库存详情', 'F', NULL, 'inventory:detail', NULL, 20, 1);

-- ------------------------------------------------------------
-- 4. 角色授权
-- ------------------------------------------------------------
-- admin：全部
INSERT INTO role_menu (role_id, menu_id) SELECT 1, id FROM `menu`;
-- keeper：库存 + 出入库查询 + 商品查看
INSERT INTO role_menu (role_id, menu_id) VALUES
(2, 2), (2, 21), (2, 2101),
(2, 3), (2, 30), (2, 31), (2, 3001), (2, 3101),
(2, 4), (2, 40), (2, 4001), (2, 4002);
-- buyer：基础资料维护 + 入库单
INSERT INTO role_menu (role_id, menu_id) VALUES
(3, 2), (3, 20), (3, 21), (3, 22),
(3, 2001), (3, 2101), (3, 2102), (3, 2103), (3, 2201), (3, 2202), (3, 2203),
(3, 3), (3, 30), (3, 3001), (3, 3002), (3, 3003),
(3, 4), (3, 40), (3, 4001);
-- seller：出库单 + 库存查询 + 商品查看
INSERT INTO role_menu (role_id, menu_id) VALUES
(4, 2), (4, 21), (4, 2101),
(4, 3), (4, 31), (4, 3101), (4, 3102), (4, 3103),
(4, 4), (4, 40), (4, 4001), (4, 4002);

-- ------------------------------------------------------------
-- 5. 字典（页面下拉统一从 dict_item 取，禁止写死 <option>）
-- ------------------------------------------------------------
INSERT INTO dict_type (id, dict_name, dict_code, remark) VALUES
(1, '计量单位',     'goods_unit',        '商品单位'),
(2, '供应商类型',   'supplier_type',     '供应商分类'),
(3, '入库类型',     'inbound_type',      '入库单类型'),
(4, '出库类型',     'outbound_type',     '出库单类型'),
(5, '库存状态',     'stock_status',      '库存健康度'),
(6, '库存变动类型', 'stock_change_type', '库存流水类型');

INSERT INTO dict_item (dict_code, item_text, item_value, sort, status) VALUES
('goods_unit', '件',   '1', 10, 1),
('goods_unit', '箱',   '2', 20, 1),
('goods_unit', '千克', '3', 30, 1),
('goods_unit', '米',   '4', 40, 1),
('supplier_type', '生产厂家', '1', 10, 1),
('supplier_type', '经销商',   '2', 20, 1),
('supplier_type', '代理商',   '3', 30, 1),
('inbound_type', '采购入库', '1', 10, 1),
('inbound_type', '退货入库', '2', 20, 1),
('inbound_type', '调拨入库', '3', 30, 1),
('outbound_type', '销售出库', '1', 10, 1),
('outbound_type', '领用出库', '2', 20, 1),
('outbound_type', '调拨出库', '3', 30, 1),
('stock_status', '正常',         '1', 10, 1),
('stock_status', '低于安全库存', '2', 20, 1),
('stock_status', '呆滞',         '3', 30, 1),
('stock_change_type', '入库',     '1', 10, 1),
('stock_change_type', '出库',     '2', 20, 1),
('stock_change_type', '盘点调整', '3', 30, 1);

-- ------------------------------------------------------------
-- 6. 一条示例日志
-- ------------------------------------------------------------
INSERT INTO oper_log (username, module, operation, ip, create_time) VALUES
('admin', 'auth', '登录', '127.0.0.1', '2026-12-21 09:00:00');