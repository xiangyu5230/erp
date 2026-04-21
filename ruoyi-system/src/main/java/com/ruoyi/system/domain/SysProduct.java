package com.ruoyi.system.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.Type;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 商品 sys_product
 */
public class SysProduct extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 商品ID */
    private Long productId;

    /** 商品编号（自动生成） */
    @Excel(name = "商品编号", type = Type.EXPORT)
    private String productNo;

    /** 商品名称 */
    @Excel(name = "商品名称")
    private String productName;

    /** 分类ID */
    private Long categoryId;

    /** 分类名称（导入使用；列表 JOIN 显示） */
    @Excel(name = "商品分类")
    private String categoryName;

    /** 品牌ID */
    private Long brandId;

    /** 品牌名称（导入使用；列表 JOIN 显示） */
    @Excel(name = "商品品牌")
    private String brandName;

    /** 单位ID */
    private Long unitId;

    /** 单位名称（导入使用；列表 JOIN 显示） */
    @Excel(name = "商品单位")
    private String unitName;

    /** 建议采购价 */
    @Excel(name = "建议采购价（元）")
    private BigDecimal purchasePrice;

    /** 建议销售价 */
    @Excel(name = "建议销售价（元）")
    private BigDecimal salePrice;

    /** 商品图片URL */
    private String imageUrl;

    /** 顺序号（固定不变，用于编号后缀） */
    private Integer seqNum;

    /** 状态（0启用 1禁用） */
    private String status;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductNo() { return productNo; }
    public void setProductNo(String productNo) { this.productNo = productNo; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public Long getBrandId() { return brandId; }
    public void setBrandId(Long brandId) { this.brandId = brandId; }

    public String getBrandName() { return brandName; }
    public void setBrandName(String brandName) { this.brandName = brandName; }

    public Long getUnitId() { return unitId; }
    public void setUnitId(Long unitId) { this.unitId = unitId; }

    public String getUnitName() { return unitName; }
    public void setUnitName(String unitName) { this.unitName = unitName; }

    public BigDecimal getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(BigDecimal purchasePrice) { this.purchasePrice = purchasePrice; }

    public BigDecimal getSalePrice() { return salePrice; }
    public void setSalePrice(BigDecimal salePrice) { this.salePrice = salePrice; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Integer getSeqNum() { return seqNum; }
    public void setSeqNum(Integer seqNum) { this.seqNum = seqNum; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("productId", getProductId())
            .append("productNo", getProductNo())
            .append("productName", getProductName())
            .append("categoryId", getCategoryId())
            .append("categoryName", getCategoryName())
            .append("brandId", getBrandId())
            .append("brandName", getBrandName())
            .append("unitId", getUnitId())
            .append("unitName", getUnitName())
            .append("purchasePrice", getPurchasePrice())
            .append("salePrice", getSalePrice())
            .append("imageUrl", getImageUrl())
            .append("seqNum", getSeqNum())
            .append("status", getStatus())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
