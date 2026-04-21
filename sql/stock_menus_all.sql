-- =====================================================================
-- 库存管理 - 菜单初始化脚本
-- 菜单范围：2100 ~ 2199
-- 模块分配：
--   2100        库存管理（M - 目录）
--   2110-2119   库存分布 distribution
--   （预留 2120-2199 给后续库存调拨、入/出库单等）
-- =====================================================================

-- 清理库存管理相关菜单（一次性清理整个 2100-2199 段）
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 2100 AND 2199;
DELETE FROM sys_menu      WHERE menu_id BETWEEN 2100 AND 2199;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
--       is_frame, is_cache, menu_type, visible, status, perms, icon,
--       create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
-- ============ 父级目录 ============
(2100, '库存管理', 0, 5, 'stock', NULL, '', '', 1, 0, 'M', '0', '0', '', 'chart', 'admin', NOW(), '', NULL, '库存管理目录'),

-- ============ 库存分布 2110-2119 ============
(2110, '库存分布',     2100, 1, 'distribution', 'stock/distribution/index', '', '', 1, 0, 'C', '0', '0', 'stock:distribution:list',  'list',  'admin', NOW(), '', NULL, '库存分布菜单'),
(2111, '库存分布查询', 2110, 1, '',              NULL,                       '', '', 1, 0, 'F', '0', '0', 'stock:distribution:query', '#',     'admin', NOW(), '', NULL, '');
