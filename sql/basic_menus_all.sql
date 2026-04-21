-- =====================================================================
-- 基础信息管理 - 全部菜单初始化脚本（统一版）
-- 菜单范围：2000 ~ 2099
-- 模块分配：
--   2000        基础信息管理（M - 目录）
--   2010        商品信息（M - 目录，挂在 2000 下）
--   2020-2029   商品品牌 brand
--   2030-2039   商品分类 category
--   2040-2049   商品单位 unit
--   2050-2059   商品管理 product
--   2060-2069   客户信息 customer
--   2070-2079   仓库信息 warehouse
--   2080-2089   供应商信息 supplier
-- =====================================================================

-- 清理基础信息管理相关菜单（一次性清理整个 2000-2099 段）
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 2000 AND 2099;
DELETE FROM sys_menu      WHERE menu_id BETWEEN 2000 AND 2099;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
--       is_frame, is_cache, menu_type, visible, status, perms, icon,
--       create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
-- ============ 父级目录 ============
(2000, '基础信息管理', 0,    1, 'basic', NULL,         '', '', 1, 0, 'M', '0', '0', '', 'nested',    'admin', NOW(), '', NULL, '基础信息管理目录'),
(2010, '商品信息',     2000, 1, 'goods', 'ParentView', '', '', 1, 0, 'M', '0', '0', '', 'component', 'admin', NOW(), '', NULL, '商品信息目录'),

-- ============ 商品品牌 2020-2029 ============
(2020, '商品品牌',         2010, 1, 'brand', 'basic/goods/brand/index', '', '', 1, 0, 'C', '0', '0', 'basic:brand:list',         'star', 'admin', NOW(), '', NULL, '商品品牌菜单'),
(2021, '商品品牌查询',     2020, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:brand:query',        '#', 'admin', NOW(), '', NULL, ''),
(2022, '商品品牌新增',     2020, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:brand:add',          '#', 'admin', NOW(), '', NULL, ''),
(2023, '商品品牌修改',     2020, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:brand:edit',         '#', 'admin', NOW(), '', NULL, ''),
(2024, '商品品牌状态修改', 2020, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:brand:changeStatus', '#', 'admin', NOW(), '', NULL, ''),

-- ============ 商品分类 2030-2039 ============
(2030, '商品分类',         2010, 2, 'category', 'basic/goods/category/index', '', '', 1, 0, 'C', '0', '0', 'basic:category:list',         'tree', 'admin', NOW(), '', NULL, '商品分类菜单'),
(2031, '商品分类查询',     2030, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:category:query',        '#', 'admin', NOW(), '', NULL, ''),
(2032, '商品分类新增',     2030, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:category:add',          '#', 'admin', NOW(), '', NULL, ''),
(2033, '商品分类修改',     2030, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:category:edit',         '#', 'admin', NOW(), '', NULL, ''),
(2034, '商品分类状态修改', 2030, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:category:changeStatus', '#', 'admin', NOW(), '', NULL, ''),

-- ============ 商品单位 2040-2049 ============
(2040, '商品单位',         2010, 3, 'unit', 'basic/goods/unit/index', '', '', 1, 0, 'C', '0', '0', 'basic:unit:list',         'rate', 'admin', NOW(), '', NULL, '商品单位菜单'),
(2041, '商品单位查询',     2040, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:unit:query',        '#', 'admin', NOW(), '', NULL, ''),
(2042, '商品单位新增',     2040, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:unit:add',          '#', 'admin', NOW(), '', NULL, ''),
(2043, '商品单位修改',     2040, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:unit:edit',         '#', 'admin', NOW(), '', NULL, ''),
(2044, '商品单位状态修改', 2040, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:unit:changeStatus', '#', 'admin', NOW(), '', NULL, ''),

-- ============ 商品管理 2050-2059 ============
(2050, '商品管理',         2010, 4, 'product', 'basic/goods/product/index', '', '', 1, 0, 'C', '0', '0', 'basic:product:list',         'goods', 'admin', NOW(), '', NULL, '商品管理菜单'),
(2051, '商品管理查询',     2050, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:product:query',        '#', 'admin', NOW(), '', NULL, ''),
(2052, '商品管理新增',     2050, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:product:add',          '#', 'admin', NOW(), '', NULL, ''),
(2053, '商品管理修改',     2050, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:product:edit',         '#', 'admin', NOW(), '', NULL, ''),
(2054, '商品管理状态修改', 2050, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:product:changeStatus', '#', 'admin', NOW(), '', NULL, ''),
(2055, '商品管理导入',     2050, 5, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:product:import',       '#', 'admin', NOW(), '', NULL, ''),

-- ============ 客户信息 2060-2069 ============
(2060, '客户信息',         2000, 2, 'customer', 'basic/customer/index', '', '', 1, 0, 'C', '0', '0', 'basic:customer:list',         'peoples', 'admin', NOW(), '', NULL, '客户信息菜单'),
(2061, '客户信息查询',     2060, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:customer:query',        '#', 'admin', NOW(), '', NULL, ''),
(2062, '客户信息新增',     2060, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:customer:add',          '#', 'admin', NOW(), '', NULL, ''),
(2063, '客户信息修改',     2060, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:customer:edit',         '#', 'admin', NOW(), '', NULL, ''),
(2064, '客户信息状态修改', 2060, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:customer:changeStatus', '#', 'admin', NOW(), '', NULL, ''),

-- ============ 仓库信息 2070-2079 ============
(2070, '仓库信息',         2000, 3, 'warehouse', 'basic/warehouse/index', '', '', 1, 0, 'C', '0', '0', 'basic:warehouse:list',         'build', 'admin', NOW(), '', NULL, '仓库信息菜单'),
(2071, '仓库信息查询',     2070, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:warehouse:query',        '#', 'admin', NOW(), '', NULL, ''),
(2072, '仓库信息新增',     2070, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:warehouse:add',          '#', 'admin', NOW(), '', NULL, ''),
(2073, '仓库信息修改',     2070, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:warehouse:edit',         '#', 'admin', NOW(), '', NULL, ''),
(2074, '仓库信息状态修改', 2070, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:warehouse:changeStatus', '#', 'admin', NOW(), '', NULL, ''),

-- ============ 供应商信息 2080-2089 ============
(2080, '供应商信息',         2000, 4, 'supplier', 'basic/supplier/index', '', '', 1, 0, 'C', '0', '0', 'basic:supplier:list',         'tree', 'admin', NOW(), '', NULL, '供应商信息菜单'),
(2081, '供应商信息查询',     2080, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:supplier:query',        '#', 'admin', NOW(), '', NULL, ''),
(2082, '供应商信息新增',     2080, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:supplier:add',          '#', 'admin', NOW(), '', NULL, ''),
(2083, '供应商信息修改',     2080, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:supplier:edit',         '#', 'admin', NOW(), '', NULL, ''),
(2084, '供应商信息状态修改', 2080, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:supplier:changeStatus', '#', 'admin', NOW(), '', NULL, '');
