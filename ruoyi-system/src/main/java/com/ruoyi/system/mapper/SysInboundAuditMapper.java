package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.SysInboundAudit;

public interface SysInboundAuditMapper
{
    /** 聚合查询入库单据（当前仅 sys_purchase_in，后续 UNION ALL 销售退货/调拨入库） */
    List<SysInboundAudit> selectInboundAuditList(SysInboundAudit query);

    /** 根据用户ID查询其担任仓库专员的仓库ID（sys_warehouse.keeper_user_id） */
    Long selectKeeperWarehouseId(Long userId);
}
