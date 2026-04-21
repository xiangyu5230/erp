-- 商品品牌表
DROP TABLE IF EXISTS sys_brand;
CREATE TABLE sys_brand (
  brand_id    bigint(20)   NOT NULL AUTO_INCREMENT COMMENT '品牌ID',
  brand_name  varchar(32)  NOT NULL COMMENT '品牌名称',
  status      char(1)      DEFAULT '0' COMMENT '状态（0启用 1禁用）',
  create_by   varchar(64)  DEFAULT '' COMMENT '创建者',
  create_time datetime     DEFAULT NULL COMMENT '创建时间',
  update_by   varchar(64)  DEFAULT '' COMMENT '更新者',
  update_time datetime     DEFAULT NULL COMMENT '更新时间',
  remark      varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (brand_id),
  UNIQUE KEY uk_brand_name (brand_name)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='商品品牌表';

-- 菜单数据（2000/2010 父目录 + 2020 段品牌菜单）
DELETE FROM sys_menu WHERE menu_id BETWEEN 2020 AND 2029;
DELETE FROM sys_menu WHERE menu_id IN (2000, 2010);

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
(2000, '基础信息管理', 0,    1, 'basic', NULL,         '', '', 1, 0, 'M', '0', '0', '',                        'nested',    'admin', NOW(), '', NULL, '基础信息管理目录'),
(2010, '商品信息',     2000, 1, 'goods', 'ParentView', '', '', 1, 0, 'M', '0', '0', '',                        'component', 'admin', NOW(), '', NULL, '商品信息目录'),
(2020, '商品品牌',     2010, 1, 'brand', 'basic/goods/brand/index', '', '', 1, 0, 'C', '0', '0', 'basic:brand:list',         'star',     'admin', NOW(), '', NULL, '商品品牌菜单'),
(2021, '商品品牌查询',     2020, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:brand:query',        '#', 'admin', NOW(), '', NULL, ''),
(2022, '商品品牌新增',     2020, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:brand:add',          '#', 'admin', NOW(), '', NULL, ''),
(2023, '商品品牌修改',     2020, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:brand:edit',         '#', 'admin', NOW(), '', NULL, ''),
(2024, '商品品牌状态修改', 2020, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:brand:changeStatus', '#', 'admin', NOW(), '', NULL, '');
