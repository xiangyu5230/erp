-- 商品表
DROP TABLE IF EXISTS sys_product;
CREATE TABLE sys_product (
  product_id      bigint(20)     NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  product_no      varchar(32)    NOT NULL COMMENT '商品编号',
  product_name    varchar(64)    NOT NULL COMMENT '商品名称',
  category_id     bigint(20)     NOT NULL COMMENT '分类ID',
  brand_id        bigint(20)     NOT NULL COMMENT '品牌ID',
  unit_id         bigint(20)     NOT NULL COMMENT '单位ID',
  purchase_price  decimal(18,2)  NOT NULL COMMENT '建议采购价',
  sale_price      decimal(18,2)  NOT NULL COMMENT '建议销售价',
  image_url       varchar(500)   DEFAULT NULL COMMENT '商品图片URL',
  seq_num         int            NOT NULL COMMENT '顺序号（终身不变，用于编号后缀）',
  status          char(1)        DEFAULT '0' COMMENT '状态（0启用 1禁用）',
  create_by       varchar(64)    DEFAULT '' COMMENT '创建者',
  create_time     datetime       DEFAULT NULL COMMENT '创建时间',
  update_by       varchar(64)    DEFAULT '' COMMENT '更新者',
  update_time     datetime       DEFAULT NULL COMMENT '更新时间',
  remark          varchar(500)   DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (product_id),
  UNIQUE KEY uk_product_name (product_name),
  UNIQUE KEY uk_product_no (product_no),
  KEY idx_category (category_id),
  KEY idx_brand (brand_id)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 菜单数据（2050 段避开已有 ID）
DELETE FROM sys_menu WHERE menu_id BETWEEN 2050 AND 2059;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
(2050, '商品管理',         2010, 4, 'product', 'basic/goods/product/index', '', '', 1, 0, 'C', '0', '0', 'basic:product:list',         'goods', 'admin', NOW(), '', NULL, '商品管理菜单'),
(2051, '商品管理查询',     2050, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:product:query',        '#', 'admin', NOW(), '', NULL, ''),
(2052, '商品管理新增',     2050, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:product:add',          '#', 'admin', NOW(), '', NULL, ''),
(2053, '商品管理修改',     2050, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:product:edit',         '#', 'admin', NOW(), '', NULL, ''),
(2054, '商品管理状态修改', 2050, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:product:changeStatus', '#', 'admin', NOW(), '', NULL, ''),
(2055, '商品管理导入',     2050, 5, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:product:import',       '#', 'admin', NOW(), '', NULL, '');
