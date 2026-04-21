package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.List;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 采购入库单 sys_purchase_in
 */
public class SysPurchaseIn extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 采购入库单ID */
    private Long inId;

    /** 采购入库单号 */
    private String inNo;

    /** 仓库ID */
    private Long warehouseId;

    /** 仓库编号 */
    private String warehouseNo;

    /** 仓库名称 */
    private String warehouseName;

    /** 供应商ID */
    private Long supplierId;

    /** 供应商编号 */
    private String supplierNo;

    /** 供应商名称 */
    private String supplierName;

    /** 商品种类数 */
    private Integer kindCount;

    /** 采购结算总金额 */
    private BigDecimal totalAmount;

    /** 审核状态（0待提交 1待审核 2审核通过 3审核拒绝） */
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
    private List<SysPurchaseInItem> items;

    /** 操作记录 */
    private List<SysPurchaseInLog> logs;

    public Long getInId() { return inId; }
    public void setInId(Long inId) { this.inId = inId; }

    public String getInNo() { return inNo; }
    public void setInNo(String inNo) { this.inNo = inNo; }

    public Long getWarehouseId() { return warehouseId; }
    public void setWarehouseId(Long warehouseId) { this.warehouseId = warehouseId; }

    public String getWarehouseNo() { return warehouseNo; }
    public void setWarehouseNo(String warehouseNo) { this.warehouseNo = warehouseNo; }

    public String getWarehouseName() { return warehouseName; }
    public void setWarehouseName(String warehouseName) { this.warehouseName = warehouseName; }

    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }

    public String getSupplierNo() { return supplierNo; }
    public void setSupplierNo(String supplierNo) { this.supplierNo = supplierNo; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public Integer getKindCount() { return kindCount; }
    public void setKindCount(Integer kindCount) { this.kindCount = kindCount; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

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

    public List<SysPurchaseInItem> getItems() { return items; }
    public void setItems(List<SysPurchaseInItem> items) { this.items = items; }

    public List<SysPurchaseInLog> getLogs() { return logs; }
    public void setLogs(List<SysPurchaseInLog> logs) { this.logs = logs; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("inId", getInId())
            .append("inNo", getInNo())
            .append("warehouseId", getWarehouseId())
            .append("warehouseName", getWarehouseName())
            .append("supplierId", getSupplierId())
            .append("supplierName", getSupplierName())
            .append("kindCount", getKindCount())
            .append("totalAmount", getTotalAmount())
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
