-- =====================================================================
-- 出库审核（库存管理 / 出库审核）初始化脚本
-- 菜单范围：2220 ~ 2229（出库审核；库存管理父目录 2200 由入库审核脚本创建）
-- =====================================================================

-- ---------- 主表：出库单 ----------
DROP TABLE IF EXISTS sys_outbound;
CREATE TABLE sys_outbound (
  outbound_id      bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '出库单ID',
  outbound_no      varchar(32)   NOT NULL COMMENT '出库单号（CK/XS/DB + yyyyMMddHHmmss + 4位顺序号）',
  biz_type         char(1)       NOT NULL COMMENT '业务类型（1采购退货 2销售出库 3调拨出库）',
  warehouse_id     bigint(20)    NOT NULL COMMENT '仓库ID',
  warehouse_no     varchar(16)   NOT NULL COMMENT '仓库编号（冗余）',
  warehouse_name   varchar(32)   NOT NULL COMMENT '仓库名称（冗余）',
  kind_count       int           NOT NULL DEFAULT 0 COMMENT '商品种类数',
  status           char(1)       NOT NULL DEFAULT '1' COMMENT '审核状态（1待审核 2审核通过 3审核拒绝）',
  create_by        varchar(64)   NOT NULL DEFAULT '' COMMENT '发起人用户名',
  create_by_name   varchar(64)   NOT NULL DEFAULT '' COMMENT '发起人昵称（冗余）',
  create_time      datetime      DEFAULT NULL COMMENT '操作时间（提交时间）',
  update_by        varchar(64)   DEFAULT '' COMMENT '最近修改人',
  update_time      datetime      DEFAULT NULL COMMENT '最近修改时间',
  audit_by         varchar(64)   DEFAULT '' COMMENT '审核人用户名',
  audit_by_name    varchar(64)   DEFAULT '' COMMENT '审核人昵称（冗余）',
  audit_time       datetime      DEFAULT NULL COMMENT '审核时间',
  remark           varchar(500)  DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (outbound_id),
  UNIQUE KEY uk_outbound_no (outbound_no),
  KEY idx_warehouse (warehouse_id),
  KEY idx_status (status),
  KEY idx_biz_type (biz_type),
  KEY idx_create_by (create_by)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='出库单主表';

-- ---------- 明细表：出库单商品 ----------
DROP TABLE IF EXISTS sys_outbound_item;
CREATE TABLE sys_outbound_item (
  item_id          bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  outbound_id      bigint(20)    NOT NULL COMMENT '出库单ID',
  product_id       bigint(20)    NOT NULL COMMENT '商品ID',
  product_no       varchar(32)   NOT NULL COMMENT '商品编号（冗余）',
  product_name     varchar(64)   NOT NULL COMMENT '商品名称（冗余）',
  category_name    varchar(32)   DEFAULT '' COMMENT '商品分类名称（冗余）',
  brand_name       varchar(32)   DEFAULT '' COMMENT '商品品牌名称（冗余）',
  unit_name        varchar(16)   DEFAULT '' COMMENT '商品单位名称（冗余）',
  available_qty    decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT '可用库存数量（提交时快照）',
  out_qty          decimal(18,2) NOT NULL COMMENT '出库数量',
  remark           varchar(500)  DEFAULT '' COMMENT '备注（仅调拨出库使用）',
  sort             int           NOT NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (item_id),
  KEY idx_outbound_id (outbound_id),
  KEY idx_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库单明细表';

-- ---------- 操作记录表 ----------
DROP TABLE IF EXISTS sys_outbound_log;
CREATE TABLE sys_outbound_log (
  log_id           bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  outbound_id      bigint(20)    NOT NULL COMMENT '出库单ID',
  action           varchar(16)   NOT NULL COMMENT '动作：submit/approve/reject',
  action_text      varchar(32)   NOT NULL COMMENT '动作展示文本：提交/审核通过/审核拒绝',
  reason           varchar(500)  DEFAULT '' COMMENT '拒绝原因',
  operator         varchar(64)   NOT NULL COMMENT '操作人用户名',
  operator_name    varchar(64)   DEFAULT '' COMMENT '操作人昵称（冗余）',
  create_time      datetime      NOT NULL COMMENT '操作时间',
  PRIMARY KEY (log_id),
  KEY idx_outbound_id (outbound_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库单操作记录表';

-- ---------- 菜单 2220-2229 ----------
-- 只清理出库审核段，避免误删入库审核菜单（2210-2213）
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 2220 AND 2229;
DELETE FROM sys_menu      WHERE menu_id BETWEEN 2220 AND 2229;

-- 库存管理父目录（由入库审核脚本创建，此处若已存在则跳过）
INSERT IGNORE INTO sys_menu VALUES
(2200, '库存管理',         0,    3, 'inventory', NULL,                                 '', '', 1, 0, 'M', '0', '0', '',                             'chart',    'admin', NOW(), '', NULL, '库存管理目录');

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
--       is_frame, is_cache, menu_type, visible, status, perms, icon,
--       create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
-- 出库审核（挂在 2200 库存管理下，order_num=2 排在入库审核之后）
(2220, '出库审核',         2200, 2, 'outaudit',  'inventory/outaudit/index',           '', '', 1, 0, 'C', '0', '0', 'basic:outbound:list',          'validCode','admin', NOW(), '', NULL, '出库审核菜单'),
(2221, '出库审核查询',     2220, 1, '',          NULL,                                 '', '', 1, 0, 'F', '0', '0', 'basic:outbound:query',         '#',        'admin', NOW(), '', NULL, ''),
(2222, '出库审核操作',     2220, 2, '',          NULL,                                 '', '', 1, 0, 'F', '0', '0', 'basic:outbound:audit',         '#',        'admin', NOW(), '', NULL, ''),
(2223, '出库审核全部数据', 2220, 3, '',          NULL,                                 '', '', 1, 0, 'F', '0', '0', 'basic:outbound:viewAll',       '#',        'admin', NOW(), '', NULL, '拥有此权限可查看全部仓库的出库单据，否则仅可查看本人负责仓库的数据');

-- ---------- 角色授权（使用入库审核脚本创建的 warehouseManager / warehouseKeeper 角色） ----------
-- 仓库主管：查看全部数据（list + query + viewAll）
INSERT INTO sys_role_menu
SELECT r.role_id, m.menu_id
  FROM sys_role r
 CROSS JOIN (SELECT 2220 AS menu_id UNION SELECT 2221 UNION SELECT 2223) m
 WHERE r.role_key = 'warehouseManager';

-- 仓库专员：查看 + 审核（list + query + audit，按 sys_warehouse.keeper_user_id 隔离）
INSERT INTO sys_role_menu
SELECT r.role_id, m.menu_id
  FROM sys_role r
 CROSS JOIN (SELECT 2220 AS menu_id UNION SELECT 2221 UNION SELECT 2222) m
 WHERE r.role_key = 'warehouseKeeper';

-- ---------- 示例数据（用于验收，三种业务类型 × 两条） ----------
-- 说明：使用 sys_warehouse / sys_product 中已有数据关联；不存在时请忽略或先执行对应 _init 脚本。
-- 选取仓库：取前两个可用仓库；商品：取前三个可用商品。

SET @w1 := (SELECT warehouse_id FROM sys_warehouse ORDER BY warehouse_id LIMIT 0, 1);
SET @w1_no := (SELECT warehouse_no FROM sys_warehouse WHERE warehouse_id = @w1);
SET @w1_name := (SELECT warehouse_name FROM sys_warehouse WHERE warehouse_id = @w1);
SET @w2 := (SELECT warehouse_id FROM sys_warehouse ORDER BY warehouse_id LIMIT 1, 1);
SET @w2_no := (SELECT warehouse_no FROM sys_warehouse WHERE warehouse_id = @w2);
SET @w2_name := (SELECT warehouse_name FROM sys_warehouse WHERE warehouse_id = @w2);

SET @p1 := (SELECT product_id FROM sys_product ORDER BY product_id LIMIT 0, 1);
SET @p1_no := (SELECT product_no FROM sys_product WHERE product_id = @p1);
SET @p1_name := (SELECT product_name FROM sys_product WHERE product_id = @p1);
SET @p2 := (SELECT product_id FROM sys_product ORDER BY product_id LIMIT 1, 1);
SET @p2_no := (SELECT product_no FROM sys_product WHERE product_id = @p2);
SET @p2_name := (SELECT product_name FROM sys_product WHERE product_id = @p2);
SET @p3 := (SELECT product_id FROM sys_product ORDER BY product_id LIMIT 2, 1);
SET @p3_no := (SELECT product_no FROM sys_product WHERE product_id = @p3);
SET @p3_name := (SELECT product_name FROM sys_product WHERE product_id = @p3);

-- 1) 待审核 · 采购退货
INSERT INTO sys_outbound (outbound_no, biz_type, warehouse_id, warehouse_no, warehouse_name, kind_count, status,
                          create_by, create_by_name, create_time, update_by, update_time)
VALUES ('CK20260419000001', '1', @w1, @w1_no, @w1_name, 2, '1',
        'admin', '若依', DATE_SUB(NOW(), INTERVAL 2 HOUR), 'admin', DATE_SUB(NOW(), INTERVAL 2 HOUR));
SET @o1 := LAST_INSERT_ID();
INSERT INTO sys_outbound_item (outbound_id, product_id, product_no, product_name, category_name, brand_name, unit_name, available_qty, out_qty, remark, sort)
VALUES (@o1, @p1, @p1_no, @p1_name, '', '', '个', 100, 5, '', 1),
       (@o1, @p2, @p2_no, @p2_name, '', '', '个', 200, 8, '', 2);
INSERT INTO sys_outbound_log (outbound_id, action, action_text, reason, operator, operator_name, create_time)
VALUES (@o1, 'submit', '提交', '', 'admin', '若依', DATE_SUB(NOW(), INTERVAL 2 HOUR));

-- 2) 审核通过 · 采购退货
INSERT INTO sys_outbound (outbound_no, biz_type, warehouse_id, warehouse_no, warehouse_name, kind_count, status,
                          create_by, create_by_name, create_time, update_by, update_time,
                          audit_by, audit_by_name, audit_time)
VALUES ('CK20260418000002', '1', @w2, @w2_no, @w2_name, 1, '2',
        'admin', '若依', DATE_SUB(NOW(), INTERVAL 1 DAY), 'admin', DATE_SUB(NOW(), INTERVAL 23 HOUR),
        'admin', '若依', DATE_SUB(NOW(), INTERVAL 23 HOUR));
SET @o2 := LAST_INSERT_ID();
INSERT INTO sys_outbound_item (outbound_id, product_id, product_no, product_name, category_name, brand_name, unit_name, available_qty, out_qty, remark, sort)
VALUES (@o2, @p3, @p3_no, @p3_name, '', '', '个', 50, 3, '', 1);
INSERT INTO sys_outbound_log (outbound_id, action, action_text, reason, operator, operator_name, create_time)
VALUES (@o2, 'submit', '提交', '', 'admin', '若依', DATE_SUB(NOW(), INTERVAL 1 DAY)),
       (@o2, 'approve', '审核通过', '', 'admin', '若依', DATE_SUB(NOW(), INTERVAL 23 HOUR));

-- 3) 待审核 · 销售出库
INSERT INTO sys_outbound (outbound_no, biz_type, warehouse_id, warehouse_no, warehouse_name, kind_count, status,
                          create_by, create_by_name, create_time, update_by, update_time)
VALUES ('XS20260419000001', '2', @w1, @w1_no, @w1_name, 2, '1',
        'admin', '若依', DATE_SUB(NOW(), INTERVAL 1 HOUR), 'admin', DATE_SUB(NOW(), INTERVAL 1 HOUR));
SET @o3 := LAST_INSERT_ID();
INSERT INTO sys_outbound_item (outbound_id, product_id, product_no, product_name, category_name, brand_name, unit_name, available_qty, out_qty, remark, sort)
VALUES (@o3, @p1, @p1_no, @p1_name, '', '', '个', 95, 10, '', 1),
       (@o3, @p2, @p2_no, @p2_name, '', '', '个', 192, 6, '', 2);
INSERT INTO sys_outbound_log (outbound_id, action, action_text, reason, operator, operator_name, create_time)
VALUES (@o3, 'submit', '提交', '', 'admin', '若依', DATE_SUB(NOW(), INTERVAL 1 HOUR));

-- 4) 审核拒绝 · 销售出库
INSERT INTO sys_outbound (outbound_no, biz_type, warehouse_id, warehouse_no, warehouse_name, kind_count, status,
                          create_by, create_by_name, create_time, update_by, update_time,
                          audit_by, audit_by_name, audit_time)
VALUES ('XS20260418000002', '2', @w2, @w2_no, @w2_name, 1, '3',
        'admin', '若依', DATE_SUB(NOW(), INTERVAL 2 DAY), 'admin', DATE_SUB(NOW(), INTERVAL 46 HOUR),
        'admin', '若依', DATE_SUB(NOW(), INTERVAL 46 HOUR));
SET @o4 := LAST_INSERT_ID();
INSERT INTO sys_outbound_item (outbound_id, product_id, product_no, product_name, category_name, brand_name, unit_name, available_qty, out_qty, remark, sort)
VALUES (@o4, @p3, @p3_no, @p3_name, '', '', '个', 47, 20, '', 1);
INSERT INTO sys_outbound_log (outbound_id, action, action_text, reason, operator, operator_name, create_time)
VALUES (@o4, 'submit', '提交', '', 'admin', '若依', DATE_SUB(NOW(), INTERVAL 2 DAY)),
       (@o4, 'reject', '审核拒绝', '出库数量超过可用库存，请核实后重新发起。', 'admin', '若依', DATE_SUB(NOW(), INTERVAL 46 HOUR));

-- 5) 待审核 · 调拨出库（含备注）
INSERT INTO sys_outbound (outbound_no, biz_type, warehouse_id, warehouse_no, warehouse_name, kind_count, status,
                          create_by, create_by_name, create_time, update_by, update_time)
VALUES ('DB20260419000001', '3', @w1, @w1_no, @w1_name, 2, '1',
        'admin', '若依', DATE_SUB(NOW(), INTERVAL 30 MINUTE), 'admin', DATE_SUB(NOW(), INTERVAL 30 MINUTE));
SET @o5 := LAST_INSERT_ID();
INSERT INTO sys_outbound_item (outbound_id, product_id, product_no, product_name, category_name, brand_name, unit_name, available_qty, out_qty, remark, sort)
VALUES (@o5, @p1, @p1_no, @p1_name, '', '', '个', 85, 10, '调拨至二号仓紧急补货', 1),
       (@o5, @p2, @p2_no, @p2_name, '', '', '个', 186, 20, '调拨至二号仓补货', 2);
INSERT INTO sys_outbound_log (outbound_id, action, action_text, reason, operator, operator_name, create_time)
VALUES (@o5, 'submit', '提交', '', 'admin', '若依', DATE_SUB(NOW(), INTERVAL 30 MINUTE));

-- 6) 审核通过 · 调拨出库
INSERT INTO sys_outbound (outbound_no, biz_type, warehouse_id, warehouse_no, warehouse_name, kind_count, status,
                          create_by, create_by_name, create_time, update_by, update_time,
                          audit_by, audit_by_name, audit_time)
VALUES ('DB20260417000001', '3', @w2, @w2_no, @w2_name, 1, '2',
        'admin', '若依', DATE_SUB(NOW(), INTERVAL 3 DAY), 'admin', DATE_SUB(NOW(), INTERVAL 70 HOUR),
        'admin', '若依', DATE_SUB(NOW(), INTERVAL 70 HOUR));
SET @o6 := LAST_INSERT_ID();
INSERT INTO sys_outbound_item (outbound_id, product_id, product_no, product_name, category_name, brand_name, unit_name, available_qty, out_qty, remark, sort)
VALUES (@o6, @p3, @p3_no, @p3_name, '', '', '个', 44, 4, '调拨至一号仓', 1);
INSERT INTO sys_outbound_log (outbound_id, action, action_text, reason, operator, operator_name, create_time)
VALUES (@o6, 'submit', '提交', '', 'admin', '若依', DATE_SUB(NOW(), INTERVAL 3 DAY)),
       (@o6, 'approve', '审核通过', '', 'admin', '若依', DATE_SUB(NOW(), INTERVAL 70 HOUR));
