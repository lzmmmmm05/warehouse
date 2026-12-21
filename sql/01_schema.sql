-- ============================================================
--  warehouse 仓库管理系统（精简版）—— 建库 + 建表
--  执行顺序：01_schema.sql → 02_init_data.sql → 03_demo_data.sql
--
--  只保留 7 张表：user / goods / inbound_order / inbound_order_item /
--                outbound_order / outbound_order_item / oper_log
--  库存不再单独建表：库存数量 = 全部入库明细合计 - 全部出库明细合计（单据新增即生效）
--
--  兼容 MySQL 5.7 / 8.x：字符集统一 utf8mb4 + utf8mb4_general_ci
--  时间字段全部 DATETIME，由 Java 写入
-- ============================================================

DROP DATABASE IF EXISTS warehouse;
CREATE DATABASE warehouse DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE warehouse;

SET NAMES utf8mb4;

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
  UNIQUE KEY uk_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';

-- 商品
DROP TABLE IF EXISTS goods;
CREATE TABLE goods (
  id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  goods_no    VARCHAR(50)   NOT NULL                COMMENT '商品编号',
  goods_name  VARCHAR(100)  NOT NULL                COMMENT '商品名称',
  spec        VARCHAR(50)   DEFAULT NULL            COMMENT '规格',
  unit        VARCHAR(20)   DEFAULT NULL            COMMENT '单位：1件 2箱 3千克 4米',
  unit_price  DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '单价',
  safety_qty  DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '安全库存',
  image_url   VARCHAR(255)  DEFAULT NULL            COMMENT '商品图片路径',
  status      TINYINT       NOT NULL DEFAULT 1      COMMENT '1启用 0停用',
  remark      VARCHAR(255)  DEFAULT NULL            COMMENT '备注',
  create_time DATETIME      DEFAULT NULL            COMMENT '创建时间',
  update_time DATETIME      DEFAULT NULL            COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_goods_goods_no (goods_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品';

-- 入库单（主表）
DROP TABLE IF EXISTS inbound_order;
CREATE TABLE inbound_order (
  id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_no    VARCHAR(32)   NOT NULL                COMMENT '单据号 RK+yyyyMMdd+4位流水',
  in_type     VARCHAR(20)   DEFAULT '1'             COMMENT '入库类型：1采购 2退货 3调拨',
  total_qty   DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '总数量',
  total_amt   DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '总金额',
  status      TINYINT       NOT NULL DEFAULT 1      COMMENT '1待审核 2已完成 3已作废',
  remark      VARCHAR(255)  DEFAULT NULL            COMMENT '备注',
  create_by   VARCHAR(50)   DEFAULT NULL            COMMENT '制单人 username',
  create_time DATETIME      DEFAULT NULL            COMMENT '制单时间',
  audit_by    VARCHAR(50)   DEFAULT NULL            COMMENT '审核人 username',
  audit_time  DATETIME      DEFAULT NULL            COMMENT '审核时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_inbound_order_order_no (order_no),
  KEY idx_inbound_order_status (status)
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
  KEY idx_inbound_item_order_id (order_id),
  KEY idx_inbound_item_goods_id (goods_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库单明细';

-- 出库单（主表）
DROP TABLE IF EXISTS outbound_order;
CREATE TABLE outbound_order (
  id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_no      VARCHAR(32)   NOT NULL                COMMENT '单据号 CK+yyyyMMdd+4位流水',
  customer_name VARCHAR(100)  DEFAULT NULL            COMMENT '客户名称',
  out_type      VARCHAR(20)   DEFAULT '1'             COMMENT '出库类型：1销售 2领用 3调拨',
  total_qty     DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '总数量',
  total_amt     DECIMAL(12,2) NOT NULL DEFAULT 0.00   COMMENT '总金额',
  status        TINYINT       NOT NULL DEFAULT 1      COMMENT '1待审核 2已完成 3已作废',
  remark        VARCHAR(255)  DEFAULT NULL            COMMENT '备注',
  create_by     VARCHAR(50)   DEFAULT NULL            COMMENT '制单人 username',
  create_time   DATETIME      DEFAULT NULL            COMMENT '制单时间',
  audit_by      VARCHAR(50)   DEFAULT NULL            COMMENT '审核人 username',
  audit_time    DATETIME      DEFAULT NULL            COMMENT '审核时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_outbound_order_order_no (order_no),
  KEY idx_outbound_order_status (status)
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
  KEY idx_outbound_item_order_id (order_id),
  KEY idx_outbound_item_goods_id (goods_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库单明细';

-- 操作日志（内部记录，不提供管理页面）
DROP TABLE IF EXISTS oper_log;
CREATE TABLE oper_log (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  username    VARCHAR(50)  DEFAULT NULL            COMMENT '操作人',
  module      VARCHAR(50)  DEFAULT NULL            COMMENT '模块：auth/goods/inbound/outbound',
  operation   VARCHAR(100) DEFAULT NULL            COMMENT '动作：登录/新增/修改/删除/审核',
  ip          VARCHAR(50)  DEFAULT NULL            COMMENT '客户端IP',
  create_time DATETIME     DEFAULT NULL            COMMENT '操作时间',
  PRIMARY KEY (id),
  KEY idx_oper_log_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';
