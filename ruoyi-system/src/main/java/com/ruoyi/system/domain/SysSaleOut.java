package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.List;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 销售出库单 sys_sale_out
 */
public class SysSaleOut extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 销售出库单ID */
    private Long outId;

    /** 销售出库单号 */
    private String outNo;

    /** 仓库ID */
    private Long warehouseId;

    /** 仓库编号 */
    private String warehouseNo;

    /** 仓库名称 */
    private String warehouseName;

    /** 客户ID */
    private Long customerId;

    /** 客户编号 */
    private String customerNo;

    /** 客户名称 */
    private String customerName;

    /** 商品种类数 */
    private Integer kindCount;

    /** 销售结算总金额 */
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
    private List<SysSaleOutItem> items;

    /** 操作记录 */
    private List<SysSaleOutLog> logs;

    public Long getOutId() { return outId; }
    public void setOutId(Long outId) { this.outId = outId; }

    public String getOutNo() { return outNo; }
    public void setOutNo(String outNo) { this.outNo = outNo; }

    public Long getWarehouseId() { return warehouseId; }
    public void setWarehouseId(Long warehouseId) { this.warehouseId = warehouseId; }

    public String getWarehouseNo() { return warehouseNo; }
    public void setWarehouseNo(String warehouseNo) { this.warehouseNo = warehouseNo; }

    public String getWarehouseName() { return warehouseName; }
    public void setWarehouseName(String warehouseName) { this.warehouseName = warehouseName; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getCustomerNo() { return customerNo; }
    public void setCustomerNo(String customerNo) { this.customerNo = customerNo; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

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

    public List<SysSaleOutItem> getItems() { return items; }
    public void setItems(List<SysSaleOutItem> items) { this.items = items; }

    public List<SysSaleOutLog> getLogs() { return logs; }
    public void setLogs(List<SysSaleOutLog> logs) { this.logs = logs; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("outId", getOutId())
            .append("outNo", getOutNo())
            .append("warehouseId", getWarehouseId())
            .append("warehouseName", getWarehouseName())
            .append("customerId", getCustomerId())
            .append("customerName", getCustomerName())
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
