package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysAuditMessage;

/**
 * 系统消息（待审核通知）服务接口
 */
public interface ISysAuditMessageService
{
    /**
     * 入库审核消息（采购入库 / 销售退货 / 调拨入库）
     * @param warehouseId 仓库ID（用于定位 keeper）
     * @param bizType 1采购入库 2销售退货 3调拨入库
     * @param docRefType 源单据类型
     * @param docRefId 源单据ID
     * @param docNo 单据号
     */
    void pushInboundAuditMessage(Long warehouseId, String bizType, String docRefType, Long docRefId, String docNo);

    /**
     * 出库审核消息（采购退货 / 销售出库 / 调拨出库）
     * @param bizType 4采购退货 5销售出库 6调拨出库
     */
    void pushOutboundAuditMessage(Long warehouseId, String bizType, String docRefType, Long docRefId, String docNo);

    /** 顶部 top N 消息 */
    List<SysAuditMessage> selectTop(Long userId, int limit);

    /** 全部消息（按时间降序） */
    List<SysAuditMessage> selectAll(Long userId);

    /** 总数 */
    int countTotal(Long userId);

    /** 未读数量 */
    int countUnread(Long userId);

    /** 批量标记为已读 */
    int markRead(Long userId, Long[] messageIds);

    /** 全部标记为已读 */
    int markAllRead(Long userId);
}
