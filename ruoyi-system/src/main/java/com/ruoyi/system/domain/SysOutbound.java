package com.ruoyi.system.domain;

import java.util.List;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 出库单 sys_outbound
 */
public class SysOutbound extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 出库单ID */
    private Long outboundId;

    /** 出库单号 */
    private String outboundNo;

    /** 业务类型：1采购退货 2销售出库 3调拨出库 */
    private String bizType;

    /** 仓库ID */
    private Long warehouseId;

    /** 仓库编号 */
    private String warehouseNo;

    /** 仓库名称 */
    private String warehouseName;

    /** 商品种类数 */
    private Integer kindCount;

    /** 审核状态（1待审核 2审核通过 3审核拒绝） */
    private String status;

    /** 发起人昵称 */
    private String createByName;

    /** 审核人用户名 */
    private String auditBy;

    /** 审核人昵称 */
    private String auditByName;

    /** 审核时间 */
    private java.util.Date auditTime;

    /** 明细列表 */
    private List<SysOutboundItem> items;

    /** 操作记录 */
    private List<SysOutboundLog> logs;

    /** 数据权限过滤：仓库ID集合（非查询入参，由后端注入） */
    private List<Long> warehouseIds;

    public Long getOutboundId() { return outboundId; }
    public void setOutboundId(Long outboundId) { this.outboundId = outboundId; }

    public String getOutboundNo() { return outboundNo; }
    public void setOutboundNo(String outboundNo) { this.outboundNo = outboundNo; }

    public String getBizType() { return bizType; }
    public void setBizType(String bizType) { this.bizType = bizType; }

    public Long getWarehouseId() { return warehouseId; }
    public void setWarehouseId(Long warehouseId) { this.warehouseId = warehouseId; }

    public String getWarehouseNo() { return warehouseNo; }
    public void setWarehouseNo(String warehouseNo) { this.warehouseNo = warehouseNo; }

    public String getWarehouseName() { return warehouseName; }
    public void setWarehouseName(String warehouseName) { this.warehouseName = warehouseName; }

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

    public List<SysOutboundItem> getItems() { return items; }
    public void setItems(List<SysOutboundItem> items) { this.items = items; }

    public List<SysOutboundLog> getLogs() { return logs; }
    public void setLogs(List<SysOutboundLog> logs) { this.logs = logs; }

    public List<Long> getWarehouseIds() { return warehouseIds; }
    public void setWarehouseIds(List<Long> warehouseIds) { this.warehouseIds = warehouseIds; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("outboundId", getOutboundId())
            .append("outboundNo", getOutboundNo())
            .append("bizType", getBizType())
            .append("warehouseId", getWarehouseId())
            .append("warehouseName", getWarehouseName())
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
