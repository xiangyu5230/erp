-- =====================================================================
-- 系统消息（仓库专员待审核通知）初始化脚本
-- =====================================================================

DROP TABLE IF EXISTS sys_audit_message;
CREATE TABLE sys_audit_message (
  message_id       bigint(20)   NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  user_id          bigint(20)   NOT NULL COMMENT '接收人(仓库专员 sys_user.user_id)',
  audit_type       char(1)      NOT NULL COMMENT '1入库审核 2出库审核',
  biz_type         char(1)      NOT NULL COMMENT '1采购入库 2销售退货 3调拨入库 4采购退货 5销售出库 6调拨出库',
  doc_no           varchar(32)  NOT NULL COMMENT '单据号(冗余)',
  doc_ref_type     varchar(32)  NOT NULL COMMENT 'purchase_in / sale_return / stock_transfer_in / purchase_return / sale_out / stock_transfer_out',
  doc_ref_id       bigint(20)   NOT NULL COMMENT '源单据ID',
  warehouse_id     bigint(20)   NOT NULL COMMENT '仓库ID(冗余, 用于定位keeper)',
  is_read          char(1)      NOT NULL DEFAULT '0' COMMENT '0未读 1已读',
  read_time        datetime     DEFAULT NULL COMMENT '阅读时间',
  create_time      datetime     NOT NULL COMMENT '消息创建时间',
  PRIMARY KEY (message_id),
  KEY idx_user_id (user_id),
  KEY idx_user_unread (user_id, is_read),
  KEY idx_create (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统消息(待审核通知)';
