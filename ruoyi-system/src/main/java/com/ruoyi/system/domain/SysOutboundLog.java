package com.ruoyi.system.domain;

import java.util.Date;

/**
 * 出库单操作记录 sys_outbound_log
 */
public class SysOutboundLog
{
    private Long logId;
    private Long outboundId;
    /** 动作：submit / approve / reject */
    private String action;
    /** 展示文本：提交 / 审核通过 / 审核拒绝 */
    private String actionText;
    /** 拒绝原因 */
    private String reason;
    /** 操作人用户名 */
    private String operator;
    /** 操作人昵称 */
    private String operatorName;
    /** 操作时间 */
    private Date createTime;

    public Long getLogId() { return logId; }
    public void setLogId(Long logId) { this.logId = logId; }

    public Long getOutboundId() { return outboundId; }
    public void setOutboundId(Long outboundId) { this.outboundId = outboundId; }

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
}
