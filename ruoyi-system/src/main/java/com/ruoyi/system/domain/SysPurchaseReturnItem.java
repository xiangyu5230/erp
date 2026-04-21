package com.ruoyi.system.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 采购退货明细 sys_purchase_return_item
 */
public class SysPurchaseReturnItem
{
    private Long itemId;
    private Long returnId;
    /** 关联采购入库明细ID */
    private Long inItemId;
    private Long productId;
    private String productNo;
    private String productName;
    private String categoryName;
    private String brandName;
    private String unitName;
    /** 原采购入库数量 */
    private BigDecimal inQty;
    /** 实际采购价（元） */
    private BigDecimal actualPrice;
    /** 原采购结算金额（元） */
    private BigDecimal purchaseAmount;
    /** 采退数量 */
    private BigDecimal returnQty;
    /** 采退金额（元） */
    private BigDecimal returnAmount;
    private Integer sort;

    /** 展示用：可用库存数量（仓库×商品维度聚合；不入库） */
    private transient BigDecimal availableQty;
    /** 展示用：可退数量（单据×商品维度聚合；不入库） */
    private transient BigDecimal returnableQty;

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }

    public Long getReturnId() { return returnId; }
    public void setReturnId(Long returnId) { this.returnId = returnId; }

    public Long getInItemId() { return inItemId; }
    public void setInItemId(Long inItemId) { this.inItemId = inItemId; }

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

    public BigDecimal getInQty() { return inQty; }
    public void setInQty(BigDecimal inQty) { this.inQty = inQty; }

    public BigDecimal getActualPrice() { return actualPrice; }
    public void setActualPrice(BigDecimal actualPrice) { this.actualPrice = actualPrice; }

    public BigDecimal getPurchaseAmount() { return purchaseAmount; }
    public void setPurchaseAmount(BigDecimal purchaseAmount) { this.purchaseAmount = purchaseAmount; }

    public BigDecimal getReturnQty() { return returnQty; }
    public void setReturnQty(BigDecimal returnQty) { this.returnQty = returnQty; }

    public BigDecimal getReturnAmount() { return returnAmount; }
    public void setReturnAmount(BigDecimal returnAmount) { this.returnAmount = returnAmount; }

    public Integer getSort() { return sort; }
    public void setSort(Integer sort) { this.sort = sort; }

    public BigDecimal getAvailableQty() { return availableQty; }
    public void setAvailableQty(BigDecimal availableQty) { this.availableQty = availableQty; }

    public BigDecimal getReturnableQty() { return returnableQty; }
    public void setReturnableQty(BigDecimal returnableQty) { this.returnableQty = returnableQty; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("itemId", getItemId())
            .append("returnId", getReturnId())
            .append("inItemId", getInItemId())
            .append("productId", getProductId())
            .append("productName", getProductName())
            .append("inQty", getInQty())
            .append("actualPrice", getActualPrice())
            .append("returnQty", getReturnQty())
            .append("returnAmount", getReturnAmount())
            .toString();
    }
}
