package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysInboundAudit;

public interface ISysInboundAuditService
{
    /** 列表（聚合入库单据） */
    List<SysInboundAudit> selectInboundAuditList(SysInboundAudit query);

    /** 查看详情：按 bizType 分发到底层 service，返回包含 items/logs 的单据对象 */
    Object selectDetail(String bizType, Long docId);

    /** 审核：按 bizType 分发到底层 audit 方法 */
    int audit(String bizType, Long docId, boolean approved, String reason);

    /** 根据用户ID查询其担任仓库专员的仓库ID */
    Long selectKeeperWarehouseId(Long userId);
}
