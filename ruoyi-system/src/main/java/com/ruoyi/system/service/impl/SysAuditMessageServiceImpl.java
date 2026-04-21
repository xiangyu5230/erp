package com.ruoyi.system.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.SysAuditMessage;
import com.ruoyi.system.mapper.SysAuditMessageMapper;
import com.ruoyi.system.mapper.SysWarehouseMapper;
import com.ruoyi.system.domain.SysWarehouse;
import com.ruoyi.system.service.ISysAuditMessageService;

/**
 * 系统消息（待审核通知）服务实现
 */
@Service
public class SysAuditMessageServiceImpl implements ISysAuditMessageService
{
    public static final String AUDIT_TYPE_INBOUND  = "1"; // 入库审核
    public static final String AUDIT_TYPE_OUTBOUND = "2"; // 出库审核

    @Autowired private SysAuditMessageMapper messageMapper;
    @Autowired private SysWarehouseMapper warehouseMapper;

    @Override
    public void pushInboundAuditMessage(Long warehouseId, String bizType, String docRefType, Long docRefId, String docNo) {
        push(warehouseId, AUDIT_TYPE_INBOUND, bizType, docRefType, docRefId, docNo);
    }

    @Override
    public void pushOutboundAuditMessage(Long warehouseId, String bizType, String docRefType, Long docRefId, String docNo) {
        push(warehouseId, AUDIT_TYPE_OUTBOUND, bizType, docRefType, docRefId, docNo);
    }

    private void push(Long warehouseId, String auditType, String bizType, String docRefType, Long docRefId, String docNo) {
        if (warehouseId == null || docRefId == null) return;
        Long keeperUserId = resolveKeeperUserId(warehouseId);
        if (keeperUserId == null) return;

        SysAuditMessage msg = new SysAuditMessage();
        msg.setUserId(keeperUserId);
        msg.setAuditType(auditType);
        msg.setBizType(bizType);
        msg.setDocNo(docNo == null ? "" : docNo);
        msg.setDocRefType(docRefType);
        msg.setDocRefId(docRefId);
        msg.setWarehouseId(warehouseId);
        msg.setIsRead("0");
        msg.setCreateTime(new Date());
        messageMapper.insertAuditMessage(msg);
    }

    private Long resolveKeeperUserId(Long warehouseId) {
        SysWarehouse wh = warehouseMapper.selectWarehouseById(warehouseId);
        return wh == null ? null : wh.getKeeperUserId();
    }

    @Override
    public List<SysAuditMessage> selectTop(Long userId, int limit) {
        return messageMapper.selectTopByUserId(userId, limit);
    }

    @Override
    public List<SysAuditMessage> selectAll(Long userId) {
        return messageMapper.selectAllByUserId(userId);
    }

    @Override
    public int countTotal(Long userId) {
        return messageMapper.countByUserId(userId);
    }

    @Override
    public int countUnread(Long userId) {
        return messageMapper.countUnreadByUserId(userId);
    }

    @Override
    public int markRead(Long userId, Long[] messageIds) {
        if (messageIds == null || messageIds.length == 0) return 0;
        return messageMapper.markReadByIds(userId, messageIds);
    }

    @Override
    public int markAllRead(Long userId) {
        return messageMapper.markAllReadByUserId(userId);
    }
}
