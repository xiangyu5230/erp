-- =====================================================================
-- 销售退货 初始化脚本
-- 菜单范围：2220 ~ 2239（销售管理 2200 / 销售退货 2220）
-- =====================================================================

-- ---------- 主表：销售退货单 ----------
DROP TABLE IF EXISTS sys_sale_return;
CREATE TABLE sys_sale_return (
  return_id          bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '销售退货单ID',
  return_no          varchar(32)   NOT NULL COMMENT '销售退货单号（XT+YYYYMMDDHHMMSS+4位顺序号）',
  out_id             bigint(20)    NOT NULL COMMENT '关联销售出库单ID',
  out_no             varchar(32)   NOT NULL COMMENT '关联销售出库单号（冗余）',
  warehouse_id       bigint(20)    NOT NULL COMMENT '仓库ID',
  warehouse_no       varchar(16)   NOT NULL COMMENT '仓库编号（冗余）',
  warehouse_name     varchar(32)   NOT NULL COMMENT '仓库名称（冗余）',
  customer_id        bigint(20)    NOT NULL COMMENT '客户ID',
  customer_no        varchar(32)   NOT NULL COMMENT '客户编号（冗余）',
  customer_name      varchar(32)   NOT NULL COMMENT '客户名称（冗余）',
  kind_count         int           NOT NULL DEFAULT 0 COMMENT '商品种类数',
  total_return_amount decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT '销退总金额（元）',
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
  KEY idx_out_id (out_id),
  KEY idx_out_no (out_no),
  KEY idx_create_by (create_by),
  KEY idx_status (status),
  KEY idx_warehouse (warehouse_id),
  KEY idx_customer (customer_id)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='销售退货单主表';

-- ---------- 明细表：销售退货商品 ----------
DROP TABLE IF EXISTS sys_sale_return_item;
CREATE TABLE sys_sale_return_item (
  item_id          bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  return_id        bigint(20)    NOT NULL COMMENT '销售退货单ID',
  out_item_id      bigint(20)    NOT NULL COMMENT '关联销售出库明细ID',
  product_id       bigint(20)    NOT NULL COMMENT '商品ID',
  product_no       varchar(32)   NOT NULL COMMENT '商品编号（冗余）',
  product_name     varchar(64)   NOT NULL COMMENT '商品名称（冗余）',
  category_name    varchar(32)   DEFAULT '' COMMENT '商品分类名称（冗余）',
  brand_name       varchar(32)   DEFAULT '' COMMENT '商品品牌名称（冗余）',
  unit_name        varchar(16)   DEFAULT '' COMMENT '商品单位名称（冗余）',
  sale_qty         decimal(18,2) NOT NULL COMMENT '原销售出库数量（冗余）',
  actual_price     decimal(18,2) NOT NULL COMMENT '实际销售价（元，冗余）',
  sale_amount      decimal(18,2) NOT NULL COMMENT '原销售结算金额（元，冗余）',
  return_qty       decimal(18,2) NOT NULL COMMENT '销退数量',
  return_amount    decimal(18,2) NOT NULL COMMENT '销退金额（元）= return_qty * actual_price',
  sort             int           NOT NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (item_id),
  KEY idx_return_id (return_id),
  KEY idx_out_item_id (out_item_id),
  KEY idx_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售退货单明细表';

-- ---------- 操作记录表 ----------
DROP TABLE IF EXISTS sys_sale_return_log;
CREATE TABLE sys_sale_return_log (
  log_id           bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  return_id        bigint(20)    NOT NULL COMMENT '销售退货单ID',
  action           varchar(16)   NOT NULL COMMENT '动作：submit/approve/reject',
  action_text      varchar(32)   NOT NULL COMMENT '动作展示文本：提交/审核通过/审核拒绝',
  reason           varchar(500)  DEFAULT '' COMMENT '拒绝原因',
  operator         varchar(64)   NOT NULL COMMENT '操作人用户名',
  operator_name    varchar(64)   DEFAULT '' COMMENT '操作人昵称（冗余）',
  create_time      datetime      NOT NULL COMMENT '操作时间',
  PRIMARY KEY (log_id),
  KEY idx_return_id (return_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售退货单操作记录表';

-- ---------- 菜单 2220-2239 ----------
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 2220 AND 2239;
DELETE FROM sys_menu      WHERE menu_id BETWEEN 2220 AND 2239;

INSERT INTO sys_menu VALUES
-- 销售退货
(2220, '销售退货',         2200, 2, 'salereturn', 'sale/salereturn/index',        '', '', 1, 0, 'C', '0', '0', 'basic:salereturn:list',       'refund',   'admin', NOW(), '', NULL, '销售退货菜单'),
(2221, '销售退货查询',     2220, 1, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:salereturn:query',      '#',        'admin', NOW(), '', NULL, ''),
(2222, '销售退货新增',     2220, 2, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:salereturn:add',        '#',        'admin', NOW(), '', NULL, ''),
(2223, '销售退货修改',     2220, 3, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:salereturn:edit',       '#',        'admin', NOW(), '', NULL, ''),
(2224, '销售退货删除',     2220, 4, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:salereturn:remove',     '#',        'admin', NOW(), '', NULL, ''),
(2225, '销售退货提交',     2220, 5, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:salereturn:submit',     '#',        'admin', NOW(), '', NULL, ''),
(2226, '销售退货审核',     2220, 6, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:salereturn:audit',      '#',        'admin', NOW(), '', NULL, ''),
(2227, '销售退货全部数据', 2220, 7, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:salereturn:viewAll',    '#',        'admin', NOW(), '', NULL, '拥有此权限可查看全部发起人的数据，否则仅可查看本人数据');
