package com.ruoyi.system.domain;

import java.util.Date;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 采购退货操作记录 sys_purchase_return_log
 */
public class SysPurchaseReturnLog
{
    private Long logId;
    private Long returnId;
    /** 动作：submit/approve/reject */
    private String action;
    /** 动作展示文本：提交/审核通过/审核拒绝 */
    private String actionText;
    /** 拒绝原因 */
    private String reason;
    private String operator;
    private String operatorName;
    private Date createTime;

    public Long getLogId() { return logId; }
    public void setLogId(Long logId) { this.logId = logId; }

    public Long getReturnId() { return returnId; }
    public void setReturnId(Long returnId) { this.returnId = returnId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getActionText() { return actionText; }
    public void setActionText(String actionText) { this.actionText = actionText; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }

    public String getOperatorName() { return operatorName; }
    public void setOperatorName(String operatorName) { this.operatorName = operatorName; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("logId", getLogId())
            .append("returnId", getReturnId())
            .append("action", getAction())
            .append("actionText", getActionText())
            .append("reason", getReason())
            .append("operator", getOperator())
            .append("createTime", getCreateTime())
            .toString();
    }
}
