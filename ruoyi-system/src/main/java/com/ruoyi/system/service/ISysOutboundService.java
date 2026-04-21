package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysOutbound;

/**
 * 出库审核业务接口
 */
public interface ISysOutboundService
{
    /** 列表（所有出库单据） */
    List<SysOutbound> selectOutboundList(SysOutbound query);

    /** 详情：含 items + logs */
    SysOutbound selectOutboundById(Long outboundId);

    /** 审核：approved=true 通过；approved=false 拒绝，reason 必填 */
    int audit(Long outboundId, boolean approved, String reason);

    /** 根据用户ID查询其担任仓库专员的仓库ID（取首条） */
    Long selectKeeperWarehouseId(Long userId);
}
