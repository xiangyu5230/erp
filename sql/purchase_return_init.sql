-- =====================================================================
-- 采购退货 初始化脚本
-- 菜单范围：2120 ~ 2139（采购管理 2100 / 采购退货 2120）
-- =====================================================================

-- ---------- 主表：采购退货单 ----------
DROP TABLE IF EXISTS sys_purchase_return;
CREATE TABLE sys_purchase_return (
  return_id          bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '采购退货单ID',
  return_no          varchar(32)   NOT NULL COMMENT '采购退货单号（CT+YYYYMMDDHHMMSS+4位顺序号）',
  in_id              bigint(20)    NOT NULL COMMENT '关联采购入库单ID',
  in_no              varchar(32)   NOT NULL COMMENT '关联采购入库单号（冗余）',
  warehouse_id       bigint(20)    NOT NULL COMMENT '仓库ID',
  warehouse_no       varchar(16)   NOT NULL COMMENT '仓库编号（冗余）',
  warehouse_name     varchar(32)   NOT NULL COMMENT '仓库名称（冗余）',
  supplier_id        bigint(20)    NOT NULL COMMENT '供应商ID',
  supplier_no        varchar(32)   NOT NULL COMMENT '供应商编号（冗余）',
  supplier_name      varchar(32)   NOT NULL COMMENT '供应商名称（冗余）',
  kind_count         int           NOT NULL DEFAULT 0 COMMENT '商品种类数',
  total_return_amount decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT '采退总金额（元）',
  status             char(1)       NOT NULL DEFAULT '0' COMMENT '审核状态（0待提交 1待审核 2审核通过 3审核拒绝）',
  create_by          varchar(64)   NOT NULL DEFAULT '' COMMENT '发起人用户名',
  create_by_name     varchar(64)   NOT NULL DEFAULT '' COMMENT '发起人昵称（冗余）',
  create_time        datetime      DEFAULT NULL COMMENT '操作时间（创建）',
  update_by          varchar(64)   DEFAULT '' COMMENT '最近修改人',
  update_time        datetime      DEFAULT NULL COMMENT '操作时间（最近修改）',
  audit_by           varchar(64)   DEFAULT '' COMMENT '审核人用户名',
  audit_by_name      varchar(64)   DEFAULT '' COMMENT '审核人昵称（冗余）',
  audit_time         datetime      DEFAULT NULL COMMENT '审核时间',
  remark             varchar(500)  DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (return_id),
  UNIQUE KEY uk_return_no (return_no),
  KEY idx_in_id (in_id),
  KEY idx_in_no (in_no),
  KEY idx_create_by (create_by),
  KEY idx_status (status),
  KEY idx_warehouse (warehouse_id),
  KEY idx_supplier (supplier_id)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='采购退货单主表';

-- ---------- 明细表：采购退货商品 ----------
DROP TABLE IF EXISTS sys_purchase_return_item;
CREATE TABLE sys_purchase_return_item (
  item_id          bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  return_id        bigint(20)    NOT NULL COMMENT '采购退货单ID',
  in_item_id       bigint(20)    NOT NULL COMMENT '关联采购入库明细ID',
  product_id       bigint(20)    NOT NULL COMMENT '商品ID',
  product_no       varchar(32)   NOT NULL COMMENT '商品编号（冗余）',
  product_name     varchar(64)   NOT NULL COMMENT '商品名称（冗余）',
  category_name    varchar(32)   DEFAULT '' COMMENT '商品分类名称（冗余）',
  brand_name       varchar(32)   DEFAULT '' COMMENT '商品品牌名称（冗余）',
  unit_name        varchar(16)   DEFAULT '' COMMENT '商品单位名称（冗余）',
  in_qty           decimal(18,2) NOT NULL COMMENT '原采购入库数量（冗余）',
  actual_price     decimal(18,2) NOT NULL COMMENT '实际采购价（元，冗余）',
  purchase_amount  decimal(18,2) NOT NULL COMMENT '原采购结算金额（元，冗余）',
  return_qty       decimal(18,2) NOT NULL COMMENT '采退数量',
  return_amount    decimal(18,2) NOT NULL COMMENT '采退金额（元）= return_qty * actual_price',
  sort             int           NOT NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (item_id),
  KEY idx_return_id (return_id),
  KEY idx_in_item_id (in_item_id),
  KEY idx_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购退货单明细表';

-- ---------- 操作记录表 ----------
DROP TABLE IF EXISTS sys_purchase_return_log;
CREATE TABLE sys_purchase_return_log (
  log_id           bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  return_id        bigint(20)    NOT NULL COMMENT '采购退货单ID',
  action           varchar(16)   NOT NULL COMMENT '动作：submit/approve/reject',
  action_text      varchar(32)   NOT NULL COMMENT '动作展示文本：提交/审核通过/审核拒绝',
  reason           varchar(500)  DEFAULT '' COMMENT '拒绝原因',
  operator         varchar(64)   NOT NULL COMMENT '操作人用户名',
  operator_name    varchar(64)   DEFAULT '' COMMENT '操作人昵称（冗余）',
  create_time      datetime      NOT NULL COMMENT '操作时间',
  PRIMARY KEY (log_id),
  KEY idx_return_id (return_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购退货单操作记录表';

-- ---------- 菜单 2120-2139 ----------
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 2120 AND 2139;
DELETE FROM sys_menu      WHERE menu_id BETWEEN 2120 AND 2139;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
--       is_frame, is_cache, menu_type, visible, status, perms, icon,
--       create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
-- 采购退货
(2120, '采购退货',         2100, 2, 'purchasereturn', 'purchase/purchasereturn/index', '', '', 1, 0, 'C', '0', '0', 'basic:purchasereturn:list',    'refund',   'admin', NOW(), '', NULL, '采购退货菜单'),
(2121, '采购退货查询',     2120, 1, '', NULL,                                          '', '', 1, 0, 'F', '0', '0', 'basic:purchasereturn:query',   '#',        'admin', NOW(), '', NULL, ''),
(2122, '采购退货新增',     2120, 2, '', NULL,                                          '', '', 1, 0, 'F', '0', '0', 'basic:purchasereturn:add',     '#',        'admin', NOW(), '', NULL, ''),
(2123, '采购退货修改',     2120, 3, '', NULL,                                          '', '', 1, 0, 'F', '0', '0', 'basic:purchasereturn:edit',    '#',        'admin', NOW(), '', NULL, ''),
(2124, '采购退货删除',     2120, 4, '', NULL,                                          '', '', 1, 0, 'F', '0', '0', 'basic:purchasereturn:remove',  '#',        'admin', NOW(), '', NULL, ''),
(2125, '采购退货提交',     2120, 5, '', NULL,                                          '', '', 1, 0, 'F', '0', '0', 'basic:purchasereturn:submit',  '#',        'admin', NOW(), '', NULL, ''),
(2126, '采购退货审核',     2120, 6, '', NULL,                                          '', '', 1, 0, 'F', '0', '0', 'basic:purchasereturn:audit',   '#',        'admin', NOW(), '', NULL, ''),
(2127, '采购退货全部数据', 2120, 7, '', NULL,                                          '', '', 1, 0, 'F', '0', '0', 'basic:purchasereturn:viewAll', '#',        'admin', NOW(), '', NULL, '拥有此权限可查看全部发起人的数据，否则仅可查看本人数据');
