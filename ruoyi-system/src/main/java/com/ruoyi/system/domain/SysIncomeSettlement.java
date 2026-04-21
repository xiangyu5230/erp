package com.ruoyi.system.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 收入结算单 sys_income_settlement
 */
public class SysIncomeSettlement extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 单据类型：销出收入 */
    public static final String BILL_TYPE_SALES_OUT = "sales_out";

    /** 单据类型：采退收入 */
    public static final String BILL_TYPE_PURCHASE_RETURN = "purchase_return";

    /** 收入结算单ID */
    private Long settlementId;

    /** 收入结算单号 */
    private String settlementNo;

    /** 单据类型（sales_out 销出收入 / purchase_return 采退收入） */
    private String billType;

    /** 涉及金额（元） */
    private BigDecimal amount;

    /** 关联单据ID */
    private Long relatedBillId;

    /** 关联单据号 */
    private String relatedBillNo;

    public Long getSettlementId() { return settlementId; }
    public void setSettlementId(Long settlementId) { this.settlementId = settlementId; }

    public String getSettlementNo() { return settlementNo; }
    public void setSettlementNo(String settlementNo) { this.settlementNo = settlementNo; }

    public String getBillType() { return billType; }
    public void setBillType(String billType) { this.billType = billType; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Long getRelatedBillId() { return relatedBillId; }
    public void setRelatedBillId(Long relatedBillId) { this.relatedBillId = relatedBillId; }

    public String getRelatedBillNo() { return relatedBillNo; }
    public void setRelatedBillNo(String relatedBillNo) { this.relatedBillNo = relatedBillNo; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("settlementId", getSettlementId())
            .append("settlementNo", getSettlementNo())
            .append("billType", getBillType())
            .append("amount", getAmount())
            .append("relatedBillId", getRelatedBillId())
            .append("relatedBillNo", getRelatedBillNo())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
