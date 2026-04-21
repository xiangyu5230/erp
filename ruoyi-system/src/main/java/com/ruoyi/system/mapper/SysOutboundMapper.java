package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.SysOutbound;
import com.ruoyi.system.domain.SysOutboundItem;
import com.ruoyi.system.domain.SysOutboundLog;

public interface SysOutboundMapper
{
    List<SysOutbound> selectOutboundList(SysOutbound query);

    SysOutbound selectOutboundById(Long outboundId);

    int updateOutbound(SysOutbound outbound);

    /** 查询当前用户作为 keeper 的仓库ID列表 */
    List<Long> selectWarehouseIdsByKeeperUserId(Long userId);

    // ---------- 明细 ----------
    List<SysOutboundItem> selectItemsByOutboundId(Long outboundId);

    // ---------- 操作记录 ----------
    List<SysOutboundLog> selectLogsByOutboundId(Long outboundId);

    int insertLog(SysOutboundLog log);
}
