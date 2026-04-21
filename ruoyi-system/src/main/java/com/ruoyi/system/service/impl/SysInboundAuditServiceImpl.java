package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.SysInboundAudit;
import com.ruoyi.system.mapper.SysInboundAuditMapper;
import com.ruoyi.system.service.ISysInboundAuditService;
import com.ruoyi.system.service.ISysPurchaseInService;

/**
 * 入库审核业务实现：聚合查询 + 按业务类型分发
 */
@Service
public class SysInboundAuditServiceImpl implements ISysInboundAuditService
{
    public static final String BIZ_PURCHASE_IN  = "1"; // 采购入库
    public static final String BIZ_SALES_RETURN = "2"; // 销售退货（未启用）
    public static final String BIZ_TRANSFER_IN  = "3"; // 调拨入库（未启用）

    @Autowired private SysInboundAuditMapper inboundAuditMapper;
    @Autowired private ISysPurchaseInService purchaseInService;

    @Override
    public List<SysInboundAudit> selectInboundAuditList(SysInboundAudit query) {
        return inboundAuditMapper.selectInboundAuditList(query);
    }

    @Override
    public Object selectDetail(String bizType, Long docId) {
        if (BIZ_PURCHASE_IN.equals(bizType)) {
            return purchaseInService.selectPurchaseInById(docId);
        }
        throw new ServiceException("暂不支持的业务类型：" + bizType);
    }

    @Override
    public int audit(String bizType, Long docId, boolean approved, String reason) {
        if (BIZ_PURCHASE_IN.equals(bizType)) {
            return purchaseInService.audit(docId, approved, reason);
        }
        throw new ServiceException("暂不支持的业务类型：" + bizType);
    }

    @Override
    public Long selectKeeperWarehouseId(Long userId) {
        if (userId == null) return null;
        return inboundAuditMapper.selectKeeperWarehouseId(userId);
    }
}
