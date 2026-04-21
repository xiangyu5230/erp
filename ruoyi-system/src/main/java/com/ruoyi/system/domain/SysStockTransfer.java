package com.ruoyi.system.domain;

import java.util.List;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 库存调拨单 sys_stock_transfer
 */
public class SysStockTransfer extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 库存调拨单ID */
    private Long transferId;

    /** 库存调拨单号 KD+YYYYMMDDHHMMSS+4位顺序号 */
    private String transferNo;

    /** 调出仓库ID */
    private Long outWarehouseId;
    private String outWarehouseNo;
    private String outWarehouseName;

    /** 调入仓库ID */
    private Long inWarehouseId;
    private String inWarehouseNo;
    private String inWarehouseName;

    /** 商品种类数 */
    private Integer kindCount;

    /** 审核状态（0未调拨 1待调拨 2已调拨 3无法调拨） */
    private String status;

    /** 发起人昵称 */
    private String createByName;

    /** 审核人用户名（实际操作者） */
    private String auditBy;

    /** 审核人昵称（列表展示为 调出keeper/调入keeper 拼接） */
    private String auditByName;

    /** 审核时间 */
    private java.util.Date auditTime;

    /** 明细列表 */
    private List<SysStockTransferItem> items;

    /** 操作记录 */
    private List<SysStockTransferLog> logs;

    public Long getTransferId() { return transferId; }
    public void setTransferId(Long transferId) { this.transferId = transferId; }

    public String getTransferNo() { return transferNo; }
    public void setTransferNo(String transferNo) { this.transferNo = transferNo; }

    public Long getOutWarehouseId() { return outWarehouseId; }
    public void setOutWarehouseId(Long outWarehouseId) { this.outWarehouseId = outWarehouseId; }

    public String getOutWarehouseNo() { return outWarehouseNo; }
    public void setOutWarehouseNo(String outWarehouseNo) { this.outWarehouseNo = outWarehouseNo; }

    public String getOutWarehouseName() { return outWarehouseName; }
    public void setOutWarehouseName(String outWarehouseName) { this.outWarehouseName = outWarehouseName; }

    public Long getInWarehouseId() { return inWarehouseId; }
    public void setInWarehouseId(Long inWarehouseId) { this.inWarehouseId = inWarehouseId; }

    public String getInWarehouseNo() { return inWarehouseNo; }
    public void setInWarehouseNo(String inWarehouseNo) { this.inWarehouseNo = inWarehouseNo; }

    public String getInWarehouseName() { return inWarehouseName; }
    public void setInWarehouseName(String inWarehouseName) { this.inWarehouseName = inWarehouseName; }

    public Integer getKindCount() { return kindCount; }
    public void setKindCount(Integer kindCount) { this.kindCount = kindCount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreateByName() { return createByName; }
    public void setCreateByName(String createByName) { this.createByName = createByName; }

    public String getAuditBy() { return auditBy; }
    public void setAuditBy(String auditBy) { this.auditBy = auditBy; }

    public String getAuditByName() { return auditByName; }
    public void setAuditByName(String auditByName) { this.auditByName = auditByName; }

    public java.util.Date getAuditTime() { return auditTime; }
    public void setAuditTime(java.util.Date auditTime) { this.auditTime = auditTime; }

    public List<SysStockTransferItem> getItems() { return items; }
    public void setItems(List<SysStockTransferItem> items) { this.items = items; }

    public List<SysStockTransferLog> getLogs() { return logs; }
    public void setLogs(List<SysStockTransferLog> logs) { this.logs = logs; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("transferId", getTransferId())
            .append("transferNo", getTransferNo())
            .append("outWarehouseId", getOutWarehouseId())
            .append("outWarehouseName", getOutWarehouseName())
            .append("inWarehouseId", getInWarehouseId())
            .append("inWarehouseName", getInWarehouseName())
            .append("kindCount", getKindCount())
            .append("status", getStatus())
            .append("createBy", getCreateBy())
            .append("createByName", getCreateByName())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("auditBy", getAuditBy())
            .append("auditByName", getAuditByName())
            .append("auditTime", getAuditTime())
            .toString();
    }
}
