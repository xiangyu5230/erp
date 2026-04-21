-- =====================================================================
-- 菜单重组：修复采购/库存/销售三大目录冲突
-- 采购管理 (2100)：采购入库 (2110) + 采购退货 (2130)
-- 库存管理 (2200)：入库审核 (2210) + 出库审核 (2220) + 库存分布 (2230) + 库存调拨 (2240)
-- 销售管理 (2300)：销售出库 (2310) + 销售退货 (2320)
-- =====================================================================

-- 清理所有业务菜单 2100-2399 (保留 2400 结算管理)
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 2100 AND 2399;
DELETE FROM sys_menu      WHERE menu_id BETWEEN 2100 AND 2399;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
--       is_frame, is_cache, menu_type, visible, status, perms, icon,
--       create_by, create_time, update_by, update_time, remark

-- =============== 采购管理 2100 ===============
INSERT INTO sys_menu VALUES
(2100, '采购管理',             0,    4, 'purchase',       NULL,                            '', '', 1, 0, 'M', '0', '0', '',                              'shopping', 'admin', NOW(), '', NULL, '采购管理目录'),

-- 采购入库 2110
(2110, '采购入库',             2100, 1, 'purchasein',     'purchase/purchasein/index',     '', '', 1, 0, 'C', '0', '0', 'basic:purchasein:list',         'edit',     'admin', NOW(), '', NULL, '采购入库菜单'),
(2111, '采购入库查询',         2110, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:purchasein:query',     '#', 'admin', NOW(), '', NULL, ''),
(2112, '采购入库新增',         2110, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:purchasein:add',       '#', 'admin', NOW(), '', NULL, ''),
(2113, '采购入库修改',         2110, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:purchasein:edit',      '#', 'admin', NOW(), '', NULL, ''),
(2114, '采购入库删除',         2110, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:purchasein:remove',    '#', 'admin', NOW(), '', NULL, ''),
(2115, '采购入库提交',         2110, 5, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:purchasein:submit',    '#', 'admin', NOW(), '', NULL, ''),
(2116, '采购入库审核',         2110, 6, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:purchasein:audit',     '#', 'admin', NOW(), '', NULL, ''),
(2117, '采购入库全部数据',     2110, 7, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:purchasein:viewAll',   '#', 'admin', NOW(), '', NULL, ''),

-- 采购退货 2130
(2130, '采购退货',             2100, 2, 'purchasereturn', 'purchase/purchasereturn/index', '', '', 1, 0, 'C', '0', '0', 'basic:purchasereturn:list',     'refund',   'admin', NOW(), '', NULL, '采购退货菜单'),
(2131, '采购退货查询',         2130, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:purchasereturn:query', '#', 'admin', NOW(), '', NULL, ''),
(2132, '采购退货新增',         2130, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:purchasereturn:add',   '#', 'admin', NOW(), '', NULL, ''),
(2133, '采购退货修改',         2130, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:purchasereturn:edit',  '#', 'admin', NOW(), '', NULL, ''),
(2134, '采购退货删除',         2130, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:purchasereturn:remove','#', 'admin', NOW(), '', NULL, ''),
(2135, '采购退货提交',         2130, 5, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:purchasereturn:submit','#', 'admin', NOW(), '', NULL, ''),
(2136, '采购退货审核',         2130, 6, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:purchasereturn:audit', '#', 'admin', NOW(), '', NULL, ''),
(2137, '采购退货全部数据',     2130, 7, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:purchasereturn:viewAll','#', 'admin', NOW(), '', NULL, '');

-- =============== 库存管理 2200 ===============
INSERT INTO sys_menu VALUES
(2200, '库存管理',             0,    5, 'inventory',      NULL,                             '', '', 1, 0, 'M', '0', '0', '',                              'chart',     'admin', NOW(), '', NULL, '库存管理目录'),

-- 入库审核 2210
(2210, '入库审核',             2200, 1, 'inboundaudit',   'inventory/inboundaudit/index',   '', '', 1, 0, 'C', '0', '0', 'basic:inboundaudit:list',       'validCode', 'admin', NOW(), '', NULL, '入库审核菜单'),
(2211, '入库审核查询',         2210, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:inboundaudit:query',   '#', 'admin', NOW(), '', NULL, ''),
(2212, '入库审核操作',         2210, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:inboundaudit:audit',   '#', 'admin', NOW(), '', NULL, ''),
(2213, '入库审核全部数据',     2210, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:inboundaudit:viewAll', '#', 'admin', NOW(), '', NULL, ''),

-- 出库审核 2220
(2220, '出库审核',             2200, 2, 'outaudit',       'inventory/outaudit/index',       '', '', 1, 0, 'C', '0', '0', 'basic:outbound:list',           'validCode', 'admin', NOW(), '', NULL, '出库审核菜单'),
(2221, '出库审核查询',         2220, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:outbound:query',       '#', 'admin', NOW(), '', NULL, ''),
(2222, '出库审核操作',         2220, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:outbound:audit',       '#', 'admin', NOW(), '', NULL, ''),
(2223, '出库审核全部数据',     2220, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:outbound:viewAll',     '#', 'admin', NOW(), '', NULL, ''),

-- 库存分布 2230
(2230, '库存分布',             2200, 3, 'distribution',   'stock/distribution/index',       '', '', 1, 0, 'C', '0', '0', 'stock:distribution:list',       'list',      'admin', NOW(), '', NULL, '库存分布菜单'),
(2231, '库存分布查询',         2230, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'stock:distribution:query',   '#', 'admin', NOW(), '', NULL, ''),

-- 库存调拨 2240
(2240, '库存调拨',             2200, 4, 'stocktransfer',  'stock/stocktransfer/index',      '', '', 1, 0, 'C', '0', '0', 'basic:stocktransfer:list',      'swap',      'admin', NOW(), '', NULL, '库存调拨菜单'),
(2241, '库存调拨查询',         2240, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:stocktransfer:query',  '#', 'admin', NOW(), '', NULL, ''),
(2242, '库存调拨新增',         2240, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:stocktransfer:add',    '#', 'admin', NOW(), '', NULL, ''),
(2243, '库存调拨修改',         2240, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:stocktransfer:edit',   '#', 'admin', NOW(), '', NULL, ''),
(2244, '库存调拨删除',         2240, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:stocktransfer:remove', '#', 'admin', NOW(), '', NULL, ''),
(2245, '库存调拨提交',         2240, 5, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:stocktransfer:submit', '#', 'admin', NOW(), '', NULL, ''),
(2246, '库存调拨审核',         2240, 6, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:stocktransfer:audit',  '#', 'admin', NOW(), '', NULL, ''),
(2247, '库存调拨全部数据',     2240, 7, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:stocktransfer:viewAll','#', 'admin', NOW(), '', NULL, '');

-- =============== 销售管理 2300 ===============
INSERT INTO sys_menu VALUES
(2300, '销售管理',             0,    6, 'sale',           NULL,                             '', '', 1, 0, 'M', '0', '0', '',                              'shopping',  'admin', NOW(), '', NULL, '销售管理目录'),

-- 销售出库 2310
(2310, '销售出库',             2300, 1, 'saleout',        'sale/saleout/index',             '', '', 1, 0, 'C', '0', '0', 'basic:saleout:list',            'edit',      'admin', NOW(), '', NULL, '销售出库菜单'),
(2311, '销售出库查询',         2310, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:saleout:query',        '#', 'admin', NOW(), '', NULL, ''),
(2312, '销售出库新增',         2310, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:saleout:add',          '#', 'admin', NOW(), '', NULL, ''),
(2313, '销售出库修改',         2310, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:saleout:edit',         '#', 'admin', NOW(), '', NULL, ''),
(2314, '销售出库删除',         2310, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:saleout:remove',       '#', 'admin', NOW(), '', NULL, ''),
(2315, '销售出库提交',         2310, 5, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:saleout:submit',       '#', 'admin', NOW(), '', NULL, ''),
(2316, '销售出库审核',         2310, 6, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:saleout:audit',        '#', 'admin', NOW(), '', NULL, ''),
(2317, '销售出库全部数据',     2310, 7, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:saleout:viewAll',      '#', 'admin', NOW(), '', NULL, ''),

-- 销售退货 2320
(2320, '销售退货',             2300, 2, 'salereturn',     'sale/salereturn/index',          '', '', 1, 0, 'C', '0', '0', 'basic:salereturn:list',         'refund',    'admin', NOW(), '', NULL, '销售退货菜单'),
(2321, '销售退货查询',         2320, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:salereturn:query',     '#', 'admin', NOW(), '', NULL, ''),
(2322, '销售退货新增',         2320, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:salereturn:add',       '#', 'admin', NOW(), '', NULL, ''),
(2323, '销售退货修改',         2320, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:salereturn:edit',      '#', 'admin', NOW(), '', NULL, ''),
(2324, '销售退货删除',         2320, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:salereturn:remove',    '#', 'admin', NOW(), '', NULL, ''),
(2325, '销售退货提交',         2320, 5, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:salereturn:submit',    '#', 'admin', NOW(), '', NULL, ''),
(2326, '销售退货审核',         2320, 6, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:salereturn:audit',     '#', 'admin', NOW(), '', NULL, ''),
(2327, '销售退货全部数据',     2320, 7, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:salereturn:viewAll',   '#', 'admin', NOW(), '', NULL, '');

-- =============== 仓库角色授权 ===============
-- 仓库主管 (100): 入库审核 + 出库审核 (只读+viewAll)
INSERT INTO sys_role_menu VALUES
(100, 2200), (100, 2210), (100, 2211), (100, 2213),
(100, 2220), (100, 2221), (100, 2223);

-- 仓库专员 (101): 入库审核 + 出库审核 (查 + 审核)
INSERT INTO sys_role_menu VALUES
(101, 2200), (101, 2210), (101, 2211), (101, 2212),
(101, 2220), (101, 2221), (101, 2222);
