package com.ruoyi.system.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 支出结算单 sys_payment_settle
 */
public class SysPaymentSettle extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 支出结算单ID */
    private Long settleId;

    /** 支出结算单号 */
    private String settleNo;

    /** 单据类型（0采入支出 1销退支出 2其他支出） */
    private String docType;

    /** 涉及金额（元） */
    private BigDecimal amount;

    /** 关联单据ID */
    private Long sourceDocId;

    /** 关联单据号 */
    private String sourceDocNo;

    /** 创建人昵称 */
    private String createByName;

    public Long getSettleId() { return settleId; }
    public void setSettleId(Long settleId) { this.settleId = settleId; }

    public String getSettleNo() { return settleNo; }
    public void setSettleNo(String settleNo) { this.settleNo = settleNo; }

    public String getDocType() { return docType; }
    public void setDocType(String docType) { this.docType = docType; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Long getSourceDocId() { return sourceDocId; }
    public void setSourceDocId(Long sourceDocId) { this.sourceDocId = sourceDocId; }

    public String getSourceDocNo() { return sourceDocNo; }
    public void setSourceDocNo(String sourceDocNo) { this.sourceDocNo = sourceDocNo; }

    public String getCreateByName() { return createByName; }
    public void setCreateByName(String createByName) { this.createByName = createByName; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("settleId", getSettleId())
            .append("settleNo", getSettleNo())
            .append("docType", getDocType())
            .append("amount", getAmount())
            .append("sourceDocId", getSourceDocId())
            .append("sourceDocNo", getSourceDocNo())
            .append("createBy", getCreateBy())
            .append("createByName", getCreateByName())
            .append("createTime", getCreateTime())
            .append("remark", getRemark())
            .toString();
    }
}
