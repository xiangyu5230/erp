-- =====================================================================
-- 收入结算 初始化脚本
-- 菜单范围：2410 ~ 2419（结算管理 2400 由 settlement_menus_all.sql 建立）
-- 执行前置：先执行 settlement_menus_all.sql 生成结算管理父目录
-- =====================================================================

-- ---------- 收入结算单主表 ----------
DROP TABLE IF EXISTS sys_income_settlement;
CREATE TABLE sys_income_settlement (
  settlement_id    bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '收入结算单ID',
  settlement_no    varchar(32)   NOT NULL COMMENT '收入结算单号（IM+YYYYMMDDHHMMSS+4位顺序号）',
  bill_type        varchar(20)   NOT NULL COMMENT '单据类型：sales_out 销出收入 / purchase_return 采退收入',
  amount           decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT '涉及金额（元）',
  related_bill_id  bigint(20)    NOT NULL COMMENT '关联单据ID（销售出库单ID / 采购退货单ID）',
  related_bill_no  varchar(32)   NOT NULL COMMENT '关联单据号（冗余）',
  create_by        varchar(64)   DEFAULT '' COMMENT '创建人',
  create_time      datetime      DEFAULT NULL COMMENT '创建时间',
  update_by        varchar(64)   DEFAULT '' COMMENT '更新人',
  update_time      datetime      DEFAULT NULL COMMENT '更新时间',
  remark           varchar(500)  DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (settlement_id),
  UNIQUE KEY uk_settlement_no (settlement_no),
  UNIQUE KEY uk_type_bill (bill_type, related_bill_id),
  KEY idx_bill_type (bill_type),
  KEY idx_related_bill (related_bill_id),
  KEY idx_create_time (create_time)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='收入结算单';

-- ---------- 菜单 2410-2419 ----------
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 2410 AND 2419;
DELETE FROM sys_menu      WHERE menu_id BETWEEN 2410 AND 2419;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
--       is_frame, is_cache, menu_type, visible, status, perms, icon,
--       create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
-- 收入结算
(2410, '收入结算',         2400, 1, 'income', 'settlement/income/index',           '', '', 1, 0, 'C', '0', '0', 'settlement:income:list',    'tool',  'admin', NOW(), '', NULL, '收入结算菜单'),
(2411, '收入结算查询',     2410, 1, '', NULL,                                      '', '', 1, 0, 'F', '0', '0', 'settlement:income:query',   '#',     'admin', NOW(), '', NULL, '');
