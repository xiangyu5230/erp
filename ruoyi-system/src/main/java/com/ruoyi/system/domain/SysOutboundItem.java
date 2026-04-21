package com.ruoyi.system.domain;

import java.math.BigDecimal;

/**
 * 出库单明细 sys_outbound_item
 */
public class SysOutboundItem
{
    private Long itemId;
    private Long outboundId;
    private Long productId;
    private String productNo;
    private String productName;
    private String categoryName;
    private String brandName;
    private String unitName;

    /** 可用库存数量（提交时快照） */
    private BigDecimal availableQty;

    /** 出库数量 */
    private BigDecimal outQty;

    /** 备注（仅调拨出库使用） */
    private String remark;

    /** 行序 */
    private Integer sort;

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }

    public Long getOutboundId() { return outboundId; }
    public void setOutboundId(Long outboundId) { this.outboundId = outboundId; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductNo() { return productNo; }
    public void setProductNo(String productNo) { this.productNo = productNo; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getBrandName() { return brandName; }
    public void setBrandName(String brandName) { this.brandName = brandName; }

    public String getUnitName() { return unitName; }
    public void setUnitName(String unitName) { this.unitName = unitName; }

    public BigDecimal getAvailableQty() { return availableQty; }
    public void setAvailableQty(BigDecimal availableQty) { this.availableQty = availableQty; }

    public BigDecimal getOutQty() { return outQty; }
    public void setOutQty(BigDecimal outQty) { this.outQty = outQty; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public Integer getSort() { return sort; }
    public void setSort(Integer sort) { this.sort = sort; }
}
