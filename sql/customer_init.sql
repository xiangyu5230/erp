-- 客户信息表
DROP TABLE IF EXISTS sys_customer;
CREATE TABLE sys_customer (
  customer_id      bigint(20)   NOT NULL AUTO_INCREMENT COMMENT '客户ID',
  customer_no      varchar(16)  NOT NULL COMMENT '客户编号（KH+3位顺序号）',
  customer_name    varchar(32)  NOT NULL COMMENT '客户名称',
  contact_person   varchar(32)  NOT NULL COMMENT '联系人',
  contact_phone    varchar(11)  NOT NULL COMMENT '联系电话',
  address          varchar(64)  NOT NULL COMMENT '地址',
  payment_method   varchar(16)  NOT NULL DEFAULT '付款发货' COMMENT '结账方式',
  seq_num          int          NOT NULL COMMENT '顺序号（终身不变，用于编号后缀）',
  status           char(1)      DEFAULT '0' COMMENT '状态（0启用 1禁用）',
  create_by        varchar(64)  DEFAULT '' COMMENT '创建者',
  create_time      datetime     DEFAULT NULL COMMENT '创建时间',
  update_by        varchar(64)  DEFAULT '' COMMENT '更新者',
  update_time      datetime     DEFAULT NULL COMMENT '更新时间',
  remark           varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (customer_id),
  UNIQUE KEY uk_customer_no (customer_no)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='客户信息表';

-- 菜单数据（2060 段避开已有 ID）
DELETE FROM sys_menu WHERE menu_id BETWEEN 2060 AND 2069;

-- 20 列：menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu VALUES
(2060, '客户信息',         2000, 2, 'customer', 'basic/customer/index', '', '', 1, 0, 'C', '0', '0', 'basic:customer:list',         'peoples', 'admin', NOW(), '', NULL, '客户信息菜单'),
(2061, '客户信息查询',     2060, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:customer:query',        '#', 'admin', NOW(), '', NULL, ''),
(2062, '客户信息新增',     2060, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:customer:add',          '#', 'admin', NOW(), '', NULL, ''),
(2063, '客户信息修改',     2060, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:customer:edit',         '#', 'admin', NOW(), '', NULL, ''),
(2064, '客户信息状态修改', 2060, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'basic:customer:changeStatus', '#', 'admin', NOW(), '', NULL, '');
