package com.ruoyi.system.domain;

import java.util.Date;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 入库审核聚合视图 VO
 * 不对应单一数据库表，由 sys_purchase_in 等入库源表 UNION 产生
 */
public class SysInboundAudit extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 业务类型：1=采购入库 2=销售退货 3=调拨入库 */
    private String bizType;

    /** 源单据ID */
    private Long docId;

    /** 源单据号 */
    private String docNo;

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
    private Date auditTime;

    public String getBizType() { return bizType; }
    public void setBizType(String bizType) { this.bizType = bizType; }

    public Long getDocId() { return docId; }
    public void setDocId(Long docId) { this.docId = docId; }

    public String getDocNo() { return docNo; }
    public void setDocNo(String docNo) { this.docNo = docNo; }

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

    public Date getAuditTime() { return auditTime; }
    public void setAuditTime(Date auditTime) { this.auditTime = auditTime; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("bizType", getBizType())
            .append("docId", getDocId())
            .append("docNo", getDocNo())
            .append("warehouseId", getWarehouseId())
            .append("warehouseName", getWarehouseName())
            .append("kindCount", getKindCount())
            .append("status", getStatus())
            .append("createBy", getCreateBy())
            .append("createByName", getCreateByName())
            .append("createTime", getCreateTime())
            .append("auditBy", getAuditBy())
            .append("auditByName", getAuditByName())
            .append("auditTime", getAuditTime())
            .toString();
    }
}
