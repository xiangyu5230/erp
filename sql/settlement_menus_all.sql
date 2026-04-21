-- =====================================================================
-- 结算管理 - 菜单初始化脚本
-- 菜单范围：2400 ~ 2499
-- 模块分配：
--   2400        结算管理（M - 目录）
--   2410-2419   收入结算 income
--   2420-2429   支出结算 paymentsettle
--   （预留 2430-2499 给后续结算类模块）
-- =====================================================================

-- 清理结算管理相关菜单（一次性清理整个 2400-2499 段）
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 2400 AND 2499;
DELETE FROM sys_menu      WHERE menu_id BETWEEN 2400 AND 2499;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
--       is_frame, is_cache, menu_type, visible, status, perms, icon,
--       create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
-- ============ 父级目录 ============
(2400, '结算管理', 0, 7, 'settlement', NULL, '', '', 1, 0, 'M', '0', '0', '', 'money', 'admin', NOW(), '', NULL, '结算管理目录');
