-- 商品单位表
DROP TABLE IF EXISTS sys_unit;
CREATE TABLE sys_unit (
  unit_id     bigint(20)   NOT NULL AUTO_INCREMENT COMMENT '单位ID',
  unit_name   varchar(32)  NOT NULL COMMENT '单位名称',
  status      char(1)      DEFAULT '0' COMMENT '状态（0启用 1禁用）',
  create_by   varchar(64)  DEFAULT '' COMMENT '创建者',
  create_time datetime     DEFAULT NULL COMMENT '创建时间',
  update_by   varchar(64)  DEFAULT '' COMMENT '更新者',
  update_time datetime     DEFAULT NULL COMMENT '更新时间',
  remark      varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (unit_id),
  UNIQUE KEY uk_unit_name (unit_name)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='商品单位表';

-- 菜单数据（2040 段避开已有 ID）
DELETE FROM sys_menu WHERE menu_id BETWEEN 2040 AND 2049;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
(2040, '商品单位',     2010, 3, 'unit', 'basic/goods/unit/index', '', '', 1, 0, 'C', '0', '0', 'basic:unit:list',         'rate',     'admin', NOW(), '', NULL, '商品单位菜单'),
(2041, '商品单位查询',     2040, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:unit:query',        '#', 'admin', NOW(), '', NULL, ''),
(2042, '商品单位新增',     2040, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:unit:add',          '#', 'admin', NOW(), '', NULL, ''),
(2043, '商品单位修改',     2040, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:unit:edit',         '#', 'admin', NOW(), '', NULL, ''),
(2044, '商品单位状态修改', 2040, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:unit:changeStatus', '#', 'admin', NOW(), '', NULL, '');
