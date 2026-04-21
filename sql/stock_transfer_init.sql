-- =====================================================================
-- 库存调拨 初始化脚本
-- 菜单范围：2120 ~ 2139（库存管理 2100 / 库存调拨 2120）
-- =====================================================================

-- ---------- 主表：库存调拨单 ----------
DROP TABLE IF EXISTS sys_stock_transfer;
CREATE TABLE sys_stock_transfer (
  transfer_id        bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '库存调拨单ID',
  transfer_no        varchar(32)   NOT NULL COMMENT '库存调拨单号（KD+YYYYMMDDHHMMSS+4位顺序号）',
  out_warehouse_id   bigint(20)    NOT NULL COMMENT '调出仓库ID',
  out_warehouse_no   varchar(16)   NOT NULL COMMENT '调出仓库编号（冗余）',
  out_warehouse_name varchar(32)   NOT NULL COMMENT '调出仓库名称（冗余）',
  in_warehouse_id    bigint(20)    NOT NULL COMMENT '调入仓库ID',
  in_warehouse_no    varchar(16)   NOT NULL COMMENT '调入仓库编号（冗余）',
  in_warehouse_name  varchar(32)   NOT NULL COMMENT '调入仓库名称（冗余）',
  kind_count         int           NOT NULL DEFAULT 0 COMMENT '商品种类数',
  status             char(1)       NOT NULL DEFAULT '0' COMMENT '审核状态（0未调拨 1待调拨 2已调拨 3无法调拨）',
  create_by          varchar(64)   NOT NULL DEFAULT '' COMMENT '发起人用户名',
  create_by_name     varchar(64)   NOT NULL DEFAULT '' COMMENT '发起人昵称（冗余）',
  create_time        datetime      DEFAULT NULL COMMENT '操作时间（创建）',
  update_by          varchar(64)   DEFAULT '' COMMENT '最近修改人',
  update_time        datetime      DEFAULT NULL COMMENT '操作时间（最近修改）',
  audit_by           varchar(64)   DEFAULT '' COMMENT '审核人用户名',
  audit_by_name      varchar(64)   DEFAULT '' COMMENT '审核人昵称（冗余）',
  audit_time         datetime      DEFAULT NULL COMMENT '审核时间',
  remark             varchar(500)  DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (transfer_id),
  UNIQUE KEY uk_transfer_no (transfer_no),
  KEY idx_out_warehouse (out_warehouse_id),
  KEY idx_in_warehouse (in_warehouse_id),
  KEY idx_create_by (create_by),
  KEY idx_status (status)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='库存调拨单主表';

-- ---------- 明细表：库存调拨商品 ----------
DROP TABLE IF EXISTS sys_stock_transfer_item;
CREATE TABLE sys_stock_transfer_item (
  item_id          bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  transfer_id      bigint(20)    NOT NULL COMMENT '库存调拨单ID',
  product_id       bigint(20)    NOT NULL COMMENT '商品ID',
  product_no       varchar(32)   NOT NULL COMMENT '商品编号（冗余）',
  product_name     varchar(64)   NOT NULL COMMENT '商品名称（冗余）',
  category_name    varchar(32)   DEFAULT '' COMMENT '商品分类名称（冗余）',
  brand_name       varchar(32)   DEFAULT '' COMMENT '商品品牌名称（冗余）',
  unit_name        varchar(16)   DEFAULT '' COMMENT '商品单位名称（冗余）',
  out_qty          decimal(18,2) NOT NULL COMMENT '调出数量',
  in_qty           decimal(18,2) NOT NULL COMMENT '调入数量（= 调出数量）',
  remark           varchar(200)  DEFAULT '' COMMENT '备注',
  sort             int           NOT NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (item_id),
  KEY idx_transfer_id (transfer_id),
  KEY idx_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存调拨单明细表';

-- ---------- 操作记录表 ----------
DROP TABLE IF EXISTS sys_stock_transfer_log;
CREATE TABLE sys_stock_transfer_log (
  log_id           bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  transfer_id      bigint(20)    NOT NULL COMMENT '库存调拨单ID',
  action           varchar(16)   NOT NULL COMMENT '动作：submit/approve/reject',
  action_text      varchar(32)   NOT NULL COMMENT '动作展示文本：提交/审核通过/审核拒绝',
  reason           varchar(500)  DEFAULT '' COMMENT '拒绝原因',
  operator         varchar(64)   NOT NULL COMMENT '操作人用户名',
  operator_name    varchar(64)   DEFAULT '' COMMENT '操作人昵称（冗余）',
  create_time      datetime      NOT NULL COMMENT '操作时间',
  PRIMARY KEY (log_id),
  KEY idx_transfer_id (transfer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存调拨单操作记录表';

-- ---------- 菜单 2120-2139 ----------
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 2120 AND 2139;
DELETE FROM sys_menu      WHERE menu_id BETWEEN 2120 AND 2139;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
--       is_frame, is_cache, menu_type, visible, status, perms, icon,
--       create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
-- 库存调拨
(2120, '库存调拨',         2100, 2, 'stocktransfer', 'stock/stocktransfer/index', '', '', 1, 0, 'C', '0', '0', 'basic:stocktransfer:list',    'swap',  'admin', NOW(), '', NULL, '库存调拨菜单'),
(2121, '库存调拨查询',     2120, 1, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:stocktransfer:query',   '#',     'admin', NOW(), '', NULL, ''),
(2122, '库存调拨新增',     2120, 2, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:stocktransfer:add',     '#',     'admin', NOW(), '', NULL, ''),
(2123, '库存调拨修改',     2120, 3, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:stocktransfer:edit',    '#',     'admin', NOW(), '', NULL, ''),
(2124, '库存调拨删除',     2120, 4, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:stocktransfer:remove',  '#',     'admin', NOW(), '', NULL, ''),
(2125, '库存调拨提交',     2120, 5, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:stocktransfer:submit',  '#',     'admin', NOW(), '', NULL, ''),
(2126, '库存调拨审核',     2120, 6, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:stocktransfer:audit',   '#',     'admin', NOW(), '', NULL, ''),
(2127, '库存调拨全部数据', 2120, 7, '', NULL,                                     '', '', 1, 0, 'F', '0', '0', 'basic:stocktransfer:viewAll', '#',     'admin', NOW(), '', NULL, '拥有此权限可查看全部发起人的数据，否则仅可查看本人数据');
