-- =====================================================================
-- 销售出库 初始化脚本
-- 菜单范围：2200 ~ 2219（销售管理 2200 / 销售出库 2210）
-- =====================================================================

-- ---------- 主表：销售出库单 ----------
DROP TABLE IF EXISTS sys_sale_out;
CREATE TABLE sys_sale_out (
  out_id           bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '销售出库单ID',
  out_no           varchar(32)   NOT NULL COMMENT '销售出库单号（XC+YYYYMMDDHHMMSS+4位顺序号）',
  warehouse_id     bigint(20)    NOT NULL COMMENT '仓库ID',
  warehouse_no     varchar(16)   NOT NULL COMMENT '仓库编号（冗余）',
  warehouse_name   varchar(32)   NOT NULL COMMENT '仓库名称（冗余）',
  customer_id      bigint(20)    NOT NULL COMMENT '客户ID',
  customer_no      varchar(32)   NOT NULL COMMENT '客户编号（冗余）',
  customer_name    varchar(32)   NOT NULL COMMENT '客户名称（冗余）',
  kind_count       int           NOT NULL DEFAULT 0 COMMENT '商品种类数',
  total_amount     decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT '销售结算总金额（元）',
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
  PRIMARY KEY (out_id),
  UNIQUE KEY uk_out_no (out_no),
  KEY idx_create_by (create_by),
  KEY idx_status (status),
  KEY idx_warehouse (warehouse_id),
  KEY idx_customer (customer_id)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='销售出库单主表';

-- ---------- 明细表：销售出库商品 ----------
DROP TABLE IF EXISTS sys_sale_out_item;
CREATE TABLE sys_sale_out_item (
  item_id          bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  out_id           bigint(20)    NOT NULL COMMENT '销售出库单ID',
  product_id       bigint(20)    NOT NULL COMMENT '商品ID',
  product_no       varchar(32)   NOT NULL COMMENT '商品编号（冗余）',
  product_name     varchar(64)   NOT NULL COMMENT '商品名称（冗余）',
  category_name    varchar(32)   DEFAULT '' COMMENT '商品分类名称（冗余）',
  brand_name       varchar(32)   DEFAULT '' COMMENT '商品品牌名称（冗余）',
  unit_name        varchar(16)   DEFAULT '' COMMENT '商品单位名称（冗余）',
  qty              decimal(18,2) NOT NULL COMMENT '销售出库数量',
  sale_price       decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT '建议销售价（元，冗余）',
  actual_price     decimal(18,2) NOT NULL COMMENT '实际销售价（元）',
  amount           decimal(18,2) NOT NULL COMMENT '销售结算金额（元）= qty * actual_price',
  sort             int           NOT NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (item_id),
  KEY idx_out_id (out_id),
  KEY idx_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售出库单明细表';

-- ---------- 操作记录表 ----------
DROP TABLE IF EXISTS sys_sale_out_log;
CREATE TABLE sys_sale_out_log (
  log_id           bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  out_id           bigint(20)    NOT NULL COMMENT '销售出库单ID',
  action           varchar(16)   NOT NULL COMMENT '动作：submit/approve/reject',
  action_text      varchar(32)   NOT NULL COMMENT '动作展示文本：提交/审核通过/审核拒绝',
  reason           varchar(500)  DEFAULT '' COMMENT '拒绝原因',
  operator         varchar(64)   NOT NULL COMMENT '操作人用户名',
  operator_name    varchar(64)   DEFAULT '' COMMENT '操作人昵称（冗余）',
  create_time      datetime      NOT NULL COMMENT '操作时间',
  PRIMARY KEY (log_id),
  KEY idx_out_id (out_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售出库单操作记录表';

-- ---------- 菜单 2200-2219 ----------
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 2200 AND 2219;
DELETE FROM sys_menu      WHERE menu_id BETWEEN 2200 AND 2219;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
--       is_frame, is_cache, menu_type, visible, status, perms, icon,
--       create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
-- 父级目录
(2200, '销售管理',         0,    3, 'sale',      NULL,                            '', '', 1, 0, 'M', '0', '0', '',                            'shopping', 'admin', NOW(), '', NULL, '销售管理目录'),
-- 销售出库
(2210, '销售出库',         2200, 1, 'saleout',   'sale/saleout/index',            '', '', 1, 0, 'C', '0', '0', 'basic:saleout:list',          'edit',     'admin', NOW(), '', NULL, '销售出库菜单'),
(2211, '销售出库查询',     2210, 1, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:saleout:query',         '#',        'admin', NOW(), '', NULL, ''),
(2212, '销售出库新增',     2210, 2, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:saleout:add',           '#',        'admin', NOW(), '', NULL, ''),
(2213, '销售出库修改',     2210, 3, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:saleout:edit',          '#',        'admin', NOW(), '', NULL, ''),
(2214, '销售出库删除',     2210, 4, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:saleout:remove',        '#',        'admin', NOW(), '', NULL, ''),
(2215, '销售出库提交',     2210, 5, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:saleout:submit',        '#',        'admin', NOW(), '', NULL, ''),
(2216, '销售出库审核',     2210, 6, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:saleout:audit',         '#',        'admin', NOW(), '', NULL, ''),
(2217, '销售出库全部数据', 2210, 7, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:saleout:viewAll',       '#',        'admin', NOW(), '', NULL, '拥有此权限可查看全部发起人的数据，否则仅可查看本人数据');
