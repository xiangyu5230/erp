-- =====================================================================
-- 采购入库 初始化脚本
-- 菜单范围：2100 ~ 2119（采购管理 2100 / 采购入库 2110）
-- =====================================================================

-- ---------- 主表：采购入库单 ----------
DROP TABLE IF EXISTS sys_purchase_in;
CREATE TABLE sys_purchase_in (
  in_id            bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '采购入库单ID',
  in_no            varchar(32)   NOT NULL COMMENT '采购入库单号（CR+YYYYMMDDHHMMSS+4位顺序号）',
  warehouse_id     bigint(20)    NOT NULL COMMENT '仓库ID',
  warehouse_no     varchar(16)   NOT NULL COMMENT '仓库编号（冗余）',
  warehouse_name   varchar(32)   NOT NULL COMMENT '仓库名称（冗余）',
  supplier_id      bigint(20)    NOT NULL COMMENT '供应商ID',
  supplier_no      varchar(32)   NOT NULL COMMENT '供应商编号（冗余）',
  supplier_name    varchar(32)   NOT NULL COMMENT '供应商名称（冗余）',
  kind_count       int           NOT NULL DEFAULT 0 COMMENT '商品种类数',
  total_amount     decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT '采购结算总金额（元）',
  status           char(1)       NOT NULL DEFAULT '0' COMMENT '审核状态（0待提交 1待审核 2审核通过 3审核拒绝）',
  create_by        varchar(64)   NOT NULL DEFAULT '' COMMENT '发起人用户名',
  create_by_name   varchar(64)   NOT NULL DEFAULT '' COMMENT '发起人昵称（冗余）',
  create_time      datetime      DEFAULT NULL COMMENT '操作时间（创建）',
  update_by        varchar(64)   DEFAULT '' COMMENT '最近修改人',
  update_time      datetime      DEFAULT NULL COMMENT '操作时间（最近修改）',
  audit_by         varchar(64)   DEFAULT '' COMMENT '审核人用户名',
  audit_by_name    varchar(64)   DEFAULT '' COMMENT '审核人昵称（冗余）',
  audit_time       datetime      DEFAULT NULL COMMENT '审核时间',
  remark           varchar(500)  DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (in_id),
  UNIQUE KEY uk_in_no (in_no),
  KEY idx_create_by (create_by),
  KEY idx_status (status),
  KEY idx_warehouse (warehouse_id),
  KEY idx_supplier (supplier_id)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='采购入库单主表';

-- ---------- 明细表：采购入库商品 ----------
DROP TABLE IF EXISTS sys_purchase_in_item;
CREATE TABLE sys_purchase_in_item (
  item_id          bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  in_id            bigint(20)    NOT NULL COMMENT '采购入库单ID',
  product_id       bigint(20)    NOT NULL COMMENT '商品ID',
  product_no       varchar(32)   NOT NULL COMMENT '商品编号（冗余）',
  product_name     varchar(64)   NOT NULL COMMENT '商品名称（冗余）',
  category_name    varchar(32)   DEFAULT '' COMMENT '商品分类名称（冗余）',
  brand_name       varchar(32)   DEFAULT '' COMMENT '商品品牌名称（冗余）',
  unit_name        varchar(16)   DEFAULT '' COMMENT '商品单位名称（冗余）',
  qty              decimal(18,2) NOT NULL COMMENT '采购入库数量',
  purchase_price   decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT '建议采购价（元，冗余）',
  actual_price     decimal(18,2) NOT NULL COMMENT '实际采购价（元）',
  amount           decimal(18,2) NOT NULL COMMENT '采购结算金额（元）= qty * actual_price',
  sort             int           NOT NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (item_id),
  KEY idx_in_id (in_id),
  KEY idx_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购入库单明细表';

-- ---------- 操作记录表 ----------
DROP TABLE IF EXISTS sys_purchase_in_log;
CREATE TABLE sys_purchase_in_log (
  log_id           bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  in_id            bigint(20)    NOT NULL COMMENT '采购入库单ID',
  action           varchar(16)   NOT NULL COMMENT '动作：submit/approve/reject',
  action_text      varchar(32)   NOT NULL COMMENT '动作展示文本：提交/审核通过/审核拒绝',
  reason           varchar(500)  DEFAULT '' COMMENT '拒绝原因',
  operator         varchar(64)   NOT NULL COMMENT '操作人用户名',
  operator_name    varchar(64)   DEFAULT '' COMMENT '操作人昵称（冗余）',
  create_time      datetime      NOT NULL COMMENT '操作时间',
  PRIMARY KEY (log_id),
  KEY idx_in_id (in_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购入库单操作记录表';

-- ---------- 菜单 2100-2119 ----------
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 2100 AND 2119;
DELETE FROM sys_menu      WHERE menu_id BETWEEN 2100 AND 2119;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
--       is_frame, is_cache, menu_type, visible, status, perms, icon,
--       create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
-- 父级目录
(2100, '采购管理',         0,    2, 'purchase', NULL,                              '', '', 1, 0, 'M', '0', '0', '',                              'shopping', 'admin', NOW(), '', NULL, '采购管理目录'),
-- 采购入库
(2110, '采购入库',         2100, 1, 'purchasein', 'purchase/purchasein/index',     '', '', 1, 0, 'C', '0', '0', 'basic:purchasein:list',         'edit',     'admin', NOW(), '', NULL, '采购入库菜单'),
(2111, '采购入库查询',     2110, 1, '', NULL,                                      '', '', 1, 0, 'F', '0', '0', 'basic:purchasein:query',        '#',        'admin', NOW(), '', NULL, ''),
(2112, '采购入库新增',     2110, 2, '', NULL,                                      '', '', 1, 0, 'F', '0', '0', 'basic:purchasein:add',          '#',        'admin', NOW(), '', NULL, ''),
(2113, '采购入库修改',     2110, 3, '', NULL,                                      '', '', 1, 0, 'F', '0', '0', 'basic:purchasein:edit',         '#',        'admin', NOW(), '', NULL, ''),
(2114, '采购入库删除',     2110, 4, '', NULL,                                      '', '', 1, 0, 'F', '0', '0', 'basic:purchasein:remove',       '#',        'admin', NOW(), '', NULL, ''),
(2115, '采购入库提交',     2110, 5, '', NULL,                                      '', '', 1, 0, 'F', '0', '0', 'basic:purchasein:submit',       '#',        'admin', NOW(), '', NULL, ''),
(2116, '采购入库审核',     2110, 6, '', NULL,                                      '', '', 1, 0, 'F', '0', '0', 'basic:purchasein:audit',        '#',        'admin', NOW(), '', NULL, ''),
(2117, '采购入库全部数据', 2110, 7, '', NULL,                                      '', '', 1, 0, 'F', '0', '0', 'basic:purchasein:viewAll',      '#',        'admin', NOW(), '', NULL, '拥有此权限可查看全部发起人的数据，否则仅可查看本人数据');
