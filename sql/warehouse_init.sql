-- 仓库信息表
DROP TABLE IF EXISTS sys_warehouse;
CREATE TABLE sys_warehouse (
  warehouse_id     bigint(20)   NOT NULL AUTO_INCREMENT COMMENT '仓库ID',
  warehouse_no     varchar(16)  NOT NULL COMMENT '仓库编号（CK+3位顺序号）',
  warehouse_name   varchar(32)  NOT NULL COMMENT '仓库名称',
  keeper_user_id   bigint(20)   NOT NULL COMMENT '仓库专员用户ID（关联 sys_user.user_id）',
  contact_phone    varchar(11)  NOT NULL COMMENT '联系电话',
  address          varchar(64)  NOT NULL COMMENT '地址',
  seq_num          int          NOT NULL COMMENT '顺序号（终身不变，用于编号后缀）',
  status           char(1)      DEFAULT '0' COMMENT '状态（0启用 1禁用）',
  create_by        varchar(64)  DEFAULT '' COMMENT '创建者',
  create_time      datetime     DEFAULT NULL COMMENT '创建时间',
  update_by        varchar(64)  DEFAULT '' COMMENT '更新者',
  update_time      datetime     DEFAULT NULL COMMENT '更新时间',
  remark           varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (warehouse_id),
  UNIQUE KEY uk_warehouse_no (warehouse_no),
  UNIQUE KEY uk_warehouse_name (warehouse_name),
  UNIQUE KEY uk_keeper_user_id (keeper_user_id)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='仓库信息表';

-- 菜单数据（2070 段避开已有 ID）
DELETE FROM sys_menu WHERE menu_id BETWEEN 2070 AND 2079;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
(2070, '仓库信息',         2000, 3, 'warehouse', 'basic/warehouse/index', '', '', 1, 0, 'C', '0', '0', 'basic:warehouse:list',         'build',   'admin', NOW(), '', NULL, '仓库信息菜单'),
(2071, '仓库信息查询',     2070, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:warehouse:query',        '#', 'admin', NOW(), '', NULL, ''),
(2072, '仓库信息新增',     2070, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:warehouse:add',          '#', 'admin', NOW(), '', NULL, ''),
(2073, '仓库信息修改',     2070, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:warehouse:edit',         '#', 'admin', NOW(), '', NULL, ''),
(2074, '仓库信息状态修改', 2070, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:warehouse:changeStatus', '#', 'admin', NOW(), '', NULL, '');
