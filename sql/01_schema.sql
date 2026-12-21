-- ============================================================
--  warehouse 仓库管理系统 —— 建库 + 建表
--  执行顺序：01_schema.sql → 02_init_data.sql → 03_demo_data.sql
--  规范：见 docs/命名规范.md
--
--  兼容性说明（重要）：
--    仓库 README 约定库字符集 utf8mb4 + utf8mb4_0900_ai_ci（MySQL 8.0+ 独有）。
--    为了让大家本机 MySQL 5.7 / 8.x 都能导入，这里统一写 utf8mb4 + utf8mb4_general_ci。
--    若你本机确认是 MySQL 8.x，可全局替换为 utf8mb4_0900_ai_ci，不影响表结构。
--
--  时间字段：全部 DATETIME，由 Java（new Date() / LocalDateTime）写入，
--            不用 DEFAULT CURRENT_TIMESTAMP（MySQL 5.5 不支持多列自动时间戳）。
-- ============================================================

DROP DATABASE IF EXISTS warehouse;
CREATE DATABASE warehouse DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE warehouse;

SET NAMES utf8mb4;

-- ============================================================
--  一、系统与权限模块（徐培博）
-- ============================================================

-- 用户
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  username    VARCHAR(50)  NOT NULL                COMMENT '登录名，唯一',
  password    VARCHAR(64)  NOT NULL                COMMENT 'MD5(salt+明文)，32位小写',
  salt        VARCHAR(32)  NOT NULL                COMMENT '每用户随机盐',
  real_name   VARCHAR(50)  DEFAULT NULL            COMMENT '真实姓名',
  phone       VARCHAR(20)  DEFAULT NULL            COMMENT '手机号',
  status      TINYINT      NOT NULL DEFAULT 1      COMMENT '1启用 0禁用',
  deleted     TINYINT      NOT NULL DEFAULT 0      COMMENT '0正常 1已删除',
  create_time DATETIME     DEFAULT NULL            COMMENT '创建时间',
  update_time DATETIME     DEFAULT NULL            COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_username (username),
  KEY idx_user_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';

-- 角色
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role` (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  role_name   VARCHAR(50)  NOT NULL                COMMENT '角色名称',
  role_code   VARCHAR(50)  NOT NULL                COMMENT 'admin/keeper/buyer/seller',
  remark      VARCHAR(255) DEFAULT NULL            COMMENT '备注',
  create_time DATETIME     DEFAULT NULL            COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_role_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色';

-- 用户-角色
DROP TABLE IF EXISTS user_role;
CREATE TABLE user_role (
  user_id BIGINT NOT NULL COMMENT '用户id',
  role_id BIGINT NOT NULL COMMENT '角色id',
  PRIMARY KEY (user_id, role_id),
  KEY idx_user_role_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联';

-- 菜单与权限点
DROP TABLE IF EXISTS `menu`;
CREATE TABLE `menu` (
  id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  parent_id BIGINT       NOT NULL DEFAULT 0      COMMENT '父级id，顶层0',
  menu_name VARCHAR(50)  NOT NULL                COMMENT '名称',
  menu_type CHAR(1)      NOT NULL                COMMENT 'M目录 C菜单 F按钮',
  path      VARCHAR(100) DEFAULT NULL            COMMENT '前端路由path，M类型填#',
  perms     VARCHAR(100) DEFAULT NULL            COMMENT '权限码，仅F类型，如 user:add',
  icon      VARCHAR(50)  DEFAULT NULL            COMMENT '图标名',
  sort      INT          NOT NULL DEFAULT 0      COMMENT '排序，步长10',
  visible   TINYINT      NOT NULL DEFAULT 1      COMMENT '1显示 0隐藏',
  PRIMARY KEY (id),
  KEY idx_menu_parent_id (parent_id),
  KEY idx_menu_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单与权限点';

-- 角色-菜单
DROP TABLE IF EXISTS role_menu;
CREATE TABLE role_menu (
  role_id BIGINT NOT NULL COMMENT '角色id',
  menu_id BIGINT NOT NULL COMMENT '菜单id',
  PRIMARY KEY (role_id, menu_id),
  KEY idx_role_menu_menu_id (menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联';

-- 字典类型
DROP TABLE IF EXISTS dict_type;
CREATE TABLE dict_type (
  id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  dict_name VARCHAR(50)  NOT NULL                COMMENT '中文名，如 计量单位',
  dict_code VARCHAR(50)  NOT NULL                COMMENT '编码，如 goods_unit',
  remark    VARCHAR(255) DEFAULT NULL            COMMENT '备注',
  PRIMARY KEY (id),
  UNIQUE KEY uk_dict_type_dict_code (dict_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典类型';

-- 字典项
DROP TABLE IF EXISTS dict_item;
CREATE TABLE dict_item (
  id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  dict_code  VARCHAR(50)  NOT NULL                COMMENT '所属字典类型编码',
  item_text  VARCHAR(50)  NOT NULL                COMMENT '显示文本',
  item_value VARCHAR(50)  NOT NULL                COMMENT '存储值',
  sort       INT          NOT NULL DEFAULT 0      COMMENT '排序，步长10',
  status     TINYINT      NOT NULL DEFAULT 1      COMMENT '1启用 0停用',
  PRIMARY KEY (id),
  KEY idx_dict_item_dict_code (dict_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典项';

-- 操作日志
DROP TABLE IF EXISTS oper_log;
CREATE TABLE oper_log (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  username    VARCHAR(50)  DEFAULT NULL            COMMENT '操作人',
  module      VARCHAR(50)  DEFAULT NULL            COMMENT '模块：auth/user/goods/inbound...',
  operation   VARCHAR(100) DEFAULT NULL            COMMENT '动作：登录/新增/修改/删除',
  ip          VARCHAR(50)  DEFAULT NULL            COMMENT '客户端IP',
  create_time DATETIME     DEFAULT NULL            COMMENT '操作时间',
  PRIMARY KEY (id),
  KEY idx_oper_log_username (username),
  KEY idx_oper_log_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';

-- ============================================================
--  二、基础资料模块（朱栗坤）
-- ============================================================

-- 商品分类
DROP TABLE IF EXISTS category;
CREATE TABLE category (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  category_code VARCHAR(50)  NOT NULL                COMMENT '分类编码',
  category_name VARCHAR(50)  NOT NULL                COMMENT '分类名称',
  parent_id     BIGINT       NOT NULL DEFAULT 0      COMMENT '父分类id，顶层0',
  sort          INT          NOT NULL DEFAULT 0      COMMENT '排序，步长10',
  status        TINYINT      NOT NULL DEFAULT 1      COMMENT '1启用 0停用',
  remark        VARCHAR(255) DEFAULT NULL            COMMENT '备注',
  create_time   DATETIME     DEFAULT NULL            COMMENT '创建时间',
  update_time   DATETIME     DEFAULT NULL            COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_category_category_code (category_code),
  KEY idx_category_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类';

-- 供应商
DROP TABLE IF EXISTS supplier;
CREATE TABLE supplier (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  supplier_code VARCHAR(50)  NOT NULL                COMMENT '供应商编码',
  supplier_name VARCHAR(100) NOT NULL                COMMENT '供应商名称',
  contact_name  VARCHAR(50)  DEFAULT NULL            COMMENT '联系人',
  phone         VARCHAR(20)  DEFAULT NULL            COMMENT '联系电话',
  address       VARCHAR(255) DEFAULT NULL            COMMENT '地址',
  supplier_type VARCHAR(50)  DEFAULT NULL            COMMENT '字典 supplier_type',
  status        TINYINT      NOT NULL DEFAULT 1      COMMENT '1启用 0停用',
  remark        VARCHAR(255) DEFAULT NULL            COMMENT '备注',
  create_time   DATETIME     DEFAULT NULL            COMMENT '创建时间',
  update_time   DATETIME     DEFAULT NULL            COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_supplier_supplier_code (supplier_code),
  KEY idx_supplier_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商';

-- 商品
DROP TABLE IF EXISTS goods;
CREATE TABLE goods (
  id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  goods_no    VARCHAR(50)   NOT NULL                COMMENT '商品编号',
  goods_name  VARCHAR(100)  NOT NULL                COMMENT '商品名称',
  category_id BIGINT        DEFAULT NULL            COMMENT '分类id',
  spec        VARCHAR(50)   DEFAULT NULL            COMMENT '规格',
  unit        VARCHAR(50)   DEFAULT NULL            COMMENT '字典 goods_unit',
  unit_price  DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '单价',
  safety_qty  DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '安全库存',
  supplier_id BIGINT        DEFAULT NULL            COMMENT '默认供应商id',
  image_url   VARCHAR(255)  DEFAULT NULL            COMMENT '商品图片路径',
  status      TINYINT       NOT NULL DEFAULT 1      COMMENT '1启用 0停用',
  remark      VARCHAR(255)  DEFAULT NULL            COMMENT '备注',
  create_time DATETIME      DEFAULT NULL            COMMENT '创建时间',
  update_time DATETIME      DEFAULT NULL            COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_goods_goods_no (goods_no),
  KEY idx_goods_category_id (category_id),
  KEY idx_goods_supplier_id (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品';

-- ============================================================
--  三、出入库业务模块（刘子铭）
-- ============================================================

-- 入库单（主表）
DROP TABLE IF EXISTS inbound_order;
CREATE TABLE inbound_order (
  id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_no    VARCHAR(32)   NOT NULL                COMMENT '单据号 RK+yyyyMMdd+4位流水',
  supplier_id BIGINT        DEFAULT NULL            COMMENT '供应商id',
  in_type     VARCHAR(50)   DEFAULT NULL            COMMENT '字典 inbound_type',
  total_qty   DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '总数量',
  total_amt   DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '总金额',
  status      TINYINT       NOT NULL DEFAULT 0      COMMENT '0草稿 1待审核 2已入库 3已作废',
  remark      VARCHAR(255)  DEFAULT NULL            COMMENT '备注',
  create_by   VARCHAR(50)   DEFAULT NULL            COMMENT '制单人 username',
  create_time DATETIME      DEFAULT NULL            COMMENT '制单时间',
  audit_by    VARCHAR(50)   DEFAULT NULL            COMMENT '审核人 username',
  audit_time  DATETIME      DEFAULT NULL            COMMENT '审核时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_inbound_order_order_no (order_no),
  KEY idx_inbound_order_supplier_id (supplier_id),
  KEY idx_inbound_order_status (status),
  KEY idx_inbound_order_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库单';

-- 入库单明细
DROP TABLE IF EXISTS inbound_order_item;
CREATE TABLE inbound_order_item (
  id         BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_id   BIGINT        NOT NULL                COMMENT '入库单id',
  goods_id   BIGINT        NOT NULL                COMMENT '商品id',
  in_qty     DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '入库数量',
  unit_price DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '单价',
  total_amt  DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '小计金额',
  remark     VARCHAR(255)  DEFAULT NULL            COMMENT '备注',
  PRIMARY KEY (id),
  KEY idx_inbound_order_item_order_id (order_id),
  KEY idx_inbound_order_item_goods_id (goods_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库单明细';

-- 出库单（主表）
DROP TABLE IF EXISTS outbound_order;
CREATE TABLE outbound_order (
  id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_no      VARCHAR(32)   NOT NULL                COMMENT '单据号 CK+yyyyMMdd+4位流水',
  customer_name VARCHAR(100)  DEFAULT NULL            COMMENT '客户名称',
  out_type      VARCHAR(50)   DEFAULT NULL            COMMENT '字典 outbound_type',
  total_qty     DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '总数量',
  total_amt     DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '总金额',
  status        TINYINT       NOT NULL DEFAULT 0      COMMENT '0草稿 1待审核 2已出库 3已作废',
  remark        VARCHAR(255)  DEFAULT NULL            COMMENT '备注',
  create_by     VARCHAR(50)   DEFAULT NULL            COMMENT '制单人 username',
  create_time   DATETIME      DEFAULT NULL            COMMENT '制单时间',
  audit_by      VARCHAR(50)   DEFAULT NULL            COMMENT '审核人 username',
  audit_time    DATETIME      DEFAULT NULL            COMMENT '审核时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_outbound_order_order_no (order_no),
  KEY idx_outbound_order_status (status),
  KEY idx_outbound_order_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库单';

-- 出库单明细
DROP TABLE IF EXISTS outbound_order_item;
CREATE TABLE outbound_order_item (
  id         BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_id   BIGINT        NOT NULL                COMMENT '出库单id',
  goods_id   BIGINT        NOT NULL                COMMENT '商品id',
  out_qty    DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '出库数量',
  unit_price DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '单价',
  total_amt  DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '小计金额',
  remark     VARCHAR(255)  DEFAULT NULL            COMMENT '备注',
  PRIMARY KEY (id),
  KEY idx_outbound_order_item_order_id (order_id),
  KEY idx_outbound_order_item_goods_id (goods_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库单明细';

-- ============================================================
--  四、库存模块（佟文祺）
-- ============================================================

-- 库存台账（一个商品一行）
DROP TABLE IF EXISTS inventory;
CREATE TABLE inventory (
  id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  goods_id      BIGINT        NOT NULL                COMMENT '商品id',
  stock_qty     DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '库存总量',
  frozen_qty    DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '冻结数量',
  available_qty DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '可用数量',
  last_in_time  DATETIME      DEFAULT NULL            COMMENT '最近入库时间',
  last_out_time DATETIME      DEFAULT NULL            COMMENT '最近出库时间',
  update_time   DATETIME      DEFAULT NULL            COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_inventory_goods_id (goods_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存台账';

-- 库存流水
DROP TABLE IF EXISTS inventory_log;
CREATE TABLE inventory_log (
  id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  goods_id    BIGINT        NOT NULL                COMMENT '商品id',
  change_type VARCHAR(50)   DEFAULT NULL            COMMENT '字典 stock_change_type',
  change_qty  DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '变动数量，入库正/出库负',
  before_qty  DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '变动前库存',
  after_qty   DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '变动后库存',
  biz_no      VARCHAR(32)   DEFAULT NULL            COMMENT '来源单据号',
  create_by   VARCHAR(50)   DEFAULT NULL            COMMENT '操作人 username',
  create_time DATETIME      DEFAULT NULL            COMMENT '操作时间',
  PRIMARY KEY (id),
  KEY idx_inventory_log_goods_id (goods_id),
  KEY idx_inventory_log_biz_no (biz_no),
  KEY idx_inventory_log_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存流水';