-- =====================================================================
-- 支出结算 初始化脚本
-- 菜单范围：2420 ~ 2429（结算管理 2400 由 settlement_menus_all.sql 建立）
-- 执行前置：先执行 settlement_menus_all.sql 生成结算管理父目录
-- =====================================================================

-- ---------- 主表：支出结算单 ----------
DROP TABLE IF EXISTS sys_payment_settle;
CREATE TABLE sys_payment_settle (
  settle_id        bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '支出结算单ID',
  settle_no        varchar(32)   NOT NULL COMMENT '支出结算单号（OM+YYYYMMDDHHMMSS+4位顺序号）',
  doc_type         char(1)       NOT NULL COMMENT '单据类型（0采入支出 1销退支出 2其他支出）',
  amount           decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT '涉及金额（元）',
  source_doc_id    bigint(20)    DEFAULT NULL COMMENT '关联单据ID',
  source_doc_no    varchar(32)   DEFAULT NULL COMMENT '关联单据号（冗余）',
  create_by        varchar(64)   NOT NULL DEFAULT '' COMMENT '创建人用户名',
  create_by_name   varchar(64)   NOT NULL DEFAULT '' COMMENT '创建人昵称（冗余）',
  create_time      datetime      DEFAULT NULL COMMENT '生成时间',
  remark           varchar(500)  DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (settle_id),
  UNIQUE KEY uk_settle_no (settle_no),
  KEY idx_doc_type (doc_type),
  KEY idx_source (source_doc_id, doc_type)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='支出结算单';

-- ---------- 菜单 2420-2429 ----------
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 2420 AND 2429;
DELETE FROM sys_menu      WHERE menu_id BETWEEN 2420 AND 2429;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
--       is_frame, is_cache, menu_type, visible, status, perms, icon,
--       create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
-- 支出结算
(2420, '支出结算',         2400, 2, 'paymentsettle', 'settlement/paymentsettle/index',        '', '', 1, 0, 'C', '0', '0', 'settlement:paymentsettle:list',      'form',  'admin', NOW(), '', NULL, '支出结算菜单'),
(2421, '支出结算查询',     2420, 1, '',              NULL,                                    '', '', 1, 0, 'F', '0', '0', 'settlement:paymentsettle:query',     '#',     'admin', NOW(), '', NULL, '');
