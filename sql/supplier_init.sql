-- 供应商信息表
DROP TABLE IF EXISTS sys_supplier;
CREATE TABLE sys_supplier (
  supplier_id     bigint(20)   NOT NULL AUTO_INCREMENT COMMENT '供应商ID',
  supplier_no     varchar(16)  NOT NULL COMMENT '供应商编号（GYS + 3位顺序）',
  supplier_name   varchar(32)  NOT NULL COMMENT '供应商名称',
  contact_name    varchar(32)  NOT NULL COMMENT '联系人',
  contact_phone   varchar(16)  NOT NULL COMMENT '联系电话',
  address         varchar(64)  NOT NULL COMMENT '地址',
  pay_type        varchar(16)  DEFAULT '货到付款' COMMENT '结账方式',
  seq_num         int          NOT NULL COMMENT '顺序号（终身不变，用于编号后缀）',
  status          char(1)      DEFAULT '0' COMMENT '状态（0启用 1禁用）',
  create_by       varchar(64)  DEFAULT '' COMMENT '创建者',
  create_time     datetime     DEFAULT NULL COMMENT '创建时间',
  update_by       varchar(64)  DEFAULT '' COMMENT '更新者',
  update_time     datetime     DEFAULT NULL COMMENT '更新时间',
  remark          varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (supplier_id),
  UNIQUE KEY uk_supplier_no (supplier_no),
  UNIQUE KEY uk_supplier_name (supplier_name)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='供应商信息表';

-- 菜单数据（2080 段，避开 customer 2060 段）
DELETE FROM sys_menu WHERE menu_id BETWEEN 2080 AND 2089;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
(2080, '供应商信息',         2000, 4, 'supplier', 'basic/supplier/index', '', '', 1, 0, 'C', '0', '0', 'basic:supplier:list',         'tree', 'admin', NOW(), '', NULL, '供应商信息菜单'),
(2081, '供应商信息查询',     2080, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:supplier:query',        '#', 'admin', NOW(), '', NULL, ''),
(2082, '供应商信息新增',     2080, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:supplier:add',          '#', 'admin', NOW(), '', NULL, ''),
(2083, '供应商信息修改',     2080, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:supplier:edit',         '#', 'admin', NOW(), '', NULL, ''),
(2084, '供应商信息状态修改', 2080, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:supplier:changeStatus', '#', 'admin', NOW(), '', NULL, '');
