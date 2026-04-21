package com.ruoyi.system.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 库存分布 - 仓库维度明细（查看弹窗行）
 */
public class SysStockWarehouseDetail
{
    private Long warehouseId;
    private String warehouseNo;
    private String warehouseName;
    /** 实际库存数量：审核通过的入库类单据 - 审核通过的出库类单据 */
    private BigDecimal actualQty;
    /** 可用库存数量：实际库存 - 0/1/3 状态的 采购退货/销售出库/调拨出库 */
    private BigDecimal availableQty;

    public Long getWarehouseId() { return warehouseId; }
    public void setWarehouseId(Long warehouseId) { this.warehouseId = warehouseId; }

    public String getWarehouseNo() { return warehouseNo; }
    public void setWarehouseNo(String warehouseNo) { this.warehouseNo = warehouseNo; }

    public String getWarehouseName() { return warehouseName; }
    public void setWarehouseName(String warehouseName) { this.warehouseName = warehouseName; }

    public BigDecimal getActualQty() { return actualQty; }
    public void setActualQty(BigDecimal actualQty) { this.actualQty = actualQty; }

    public BigDecimal getAvailableQty() { return availableQty; }
    public void setAvailableQty(BigDecimal availableQty) { this.availableQty = availableQty; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("warehouseId", getWarehouseId())
            .append("warehouseNo", getWarehouseNo())
            .append("warehouseName", getWarehouseName())
            .append("actualQty", getActualQty())
            .append("availableQty", getAvailableQty())
            .toString();
    }
}
