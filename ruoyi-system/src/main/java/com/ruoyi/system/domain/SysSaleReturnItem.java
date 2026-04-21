package com.ruoyi.system.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 销售退货明细 sys_sale_return_item
 */
public class SysSaleReturnItem
{
    private Long itemId;
    private Long returnId;
    /** 关联销售出库明细ID */
    private Long outItemId;
    private Long productId;
    private String productNo;
    private String productName;
    private String categoryName;
    private String brandName;
    private String unitName;
    /** 原销售出库数量 */
    private BigDecimal saleQty;
    /** 实际销售价（元） */
    private BigDecimal actualPrice;
    /** 原销售结算金额（元） */
    private BigDecimal saleAmount;
    /** 销退数量 */
    private BigDecimal returnQty;
    /** 销退金额（元） */
    private BigDecimal returnAmount;
    private Integer sort;

    /** 展示用：可退数量（单据×商品维度聚合；不入库） */
    private transient BigDecimal returnableQty;

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }

    public Long getReturnId() { return returnId; }
    public void setReturnId(Long returnId) { this.returnId = returnId; }

    public Long getOutItemId() { return outItemId; }
    public void setOutItemId(Long outItemId) { this.outItemId = outItemId; }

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

    public BigDecimal getSaleQty() { return saleQty; }
    public void setSaleQty(BigDecimal saleQty) { this.saleQty = saleQty; }

    public BigDecimal getActualPrice() { return actualPrice; }
    public void setActualPrice(BigDecimal actualPrice) { this.actualPrice = actualPrice; }

    public BigDecimal getSaleAmount() { return saleAmount; }
    public void setSaleAmount(BigDecimal saleAmount) { this.saleAmount = saleAmount; }

    public BigDecimal getReturnQty() { return returnQty; }
    public void setReturnQty(BigDecimal returnQty) { this.returnQty = returnQty; }

    public BigDecimal getReturnAmount() { return returnAmount; }
    public void setReturnAmount(BigDecimal returnAmount) { this.returnAmount = returnAmount; }

    public Integer getSort() { return sort; }
    public void setSort(Integer sort) { this.sort = sort; }

    public BigDecimal getReturnableQty() { return returnableQty; }
    public void setReturnableQty(BigDecimal returnableQty) { this.returnableQty = returnableQty; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("itemId", getItemId())
            .append("returnId", getReturnId())
            .append("outItemId", getOutItemId())
            .append("productId", getProductId())
            .append("productName", getProductName())
            .append("saleQty", getSaleQty())
            .append("actualPrice", getActualPrice())
            .append("returnQty", getReturnQty())
            .append("returnAmount", getReturnAmount())
            .toString();
    }
}
