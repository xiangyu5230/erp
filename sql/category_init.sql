-- 商品分类表
DROP TABLE IF EXISTS sys_category;
CREATE TABLE sys_category (
  category_id    bigint(20)   NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  category_name  varchar(32)  NOT NULL COMMENT '分类名称',
  status         char(1)      DEFAULT '0' COMMENT '状态（0启用 1禁用）',
  create_by      varchar(64)  DEFAULT '' COMMENT '创建者',
  create_time    datetime     DEFAULT NULL COMMENT '创建时间',
  update_by      varchar(64)  DEFAULT '' COMMENT '更新者',
  update_time    datetime     DEFAULT NULL COMMENT '更新时间',
  remark         varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (category_id),
  UNIQUE KEY uk_category_name (category_name)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 菜单数据（2030 段，仅清理自己）
DELETE FROM sys_menu WHERE menu_id BETWEEN 2030 AND 2039;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
(2030, '商品分类',     2010, 2, 'category', 'basic/goods/category/index', '', '', 1, 0, 'C', '0', '0', 'basic:category:list',         'tree',     'admin', NOW(), '', NULL, '商品分类菜单'),
(2031, '商品分类查询',     2030, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:category:query',        '#', 'admin', NOW(), '', NULL, ''),
(2032, '商品分类新增',     2030, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:category:add',          '#', 'admin', NOW(), '', NULL, ''),
(2033, '商品分类修改',     2030, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:category:edit',         '#', 'admin', NOW(), '', NULL, ''),
(2034, '商品分类状态修改', 2030, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:category:changeStatus', '#', 'admin', NOW(), '', NULL, '');
