-- =====================================================================
-- 入库审核 初始化脚本
-- 菜单范围：2200 ~ 2219（库存管理 2200 / 入库审核 2210）
-- =====================================================================

-- ---------- 菜单 2200-2219 ----------
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 2200 AND 2219;
DELETE FROM sys_menu      WHERE menu_id BETWEEN 2200 AND 2219;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
--       is_frame, is_cache, menu_type, visible, status, perms, icon,
--       create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
-- 父级目录：库存管理
(2200, '库存管理',           0,    3, 'inventory',    NULL,                              '', '', 1, 0, 'M', '0', '0', '',                              'chart',     'admin', NOW(), '', NULL, '库存管理目录'),
-- 入库审核
(2210, '入库审核',           2200, 1, 'inboundaudit', 'inventory/inboundaudit/index',    '', '', 1, 0, 'C', '0', '0', 'basic:inboundaudit:list',       'validCode', 'admin', NOW(), '', NULL, '入库审核菜单'),
(2211, '入库审核查询',       2210, 1, '', NULL,                                          '', '', 1, 0, 'F', '0', '0', 'basic:inboundaudit:query',      '#',         'admin', NOW(), '', NULL, ''),
(2212, '入库审核操作',       2210, 2, '', NULL,                                          '', '', 1, 0, 'F', '0', '0', 'basic:inboundaudit:audit',      '#',         'admin', NOW(), '', NULL, ''),
(2213, '入库审核全部数据',   2210, 3, '', NULL,                                          '', '', 1, 0, 'F', '0', '0', 'basic:inboundaudit:viewAll',    '#',         'admin', NOW(), '', NULL, '拥有此权限可查看所有仓库数据（仓库主管），否则按本人任职仓库过滤');

-- ---------- 角色：仓库主管 / 仓库专员 ----------
DELETE FROM sys_role_menu WHERE role_id IN (SELECT role_id FROM sys_role WHERE role_key IN ('warehouseManager','warehouseKeeper'));
DELETE FROM sys_role      WHERE role_key IN ('warehouseManager','warehouseKeeper');

-- 14 列：role_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly,
--       status, del_flag, create_by, create_time, update_by, update_time, remark
INSERT INTO sys_role VALUES (100, '仓库主管', 'warehouseManager', 3, '1', 1, 1, '0', '0', 'admin', NOW(), '', NULL, '仓库主管：可查看所有仓库入库审核数据（只读）');
INSERT INTO sys_role VALUES (101, '仓库专员', 'warehouseKeeper',  4, '1', 1, 1, '0', '0', 'admin', NOW(), '', NULL, '仓库专员：审核本人任职仓库的入库单据');

-- 仓库主管：仅查看全部数据（list + query + viewAll）
INSERT INTO sys_role_menu VALUES
 (100, 2200), (100, 2210), (100, 2211), (100, 2213);

-- 仓库专员：查看 + 审核（list + query + audit，没有 viewAll，按 sys_warehouse.keeper_user_id 隔离）
INSERT INTO sys_role_menu VALUES
 (101, 2200), (101, 2210), (101, 2211), (101, 2212);
