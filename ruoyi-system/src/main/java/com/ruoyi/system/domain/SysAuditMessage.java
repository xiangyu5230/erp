package com.ruoyi.system.domain;

import java.util.Date;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 系统消息（待审核通知） sys_audit_message
 */
public class SysAuditMessage
{
    /** 消息ID */
    private Long messageId;

    /** 接收人用户ID（仓库专员） */
    private Long userId;

    /** 1=入库审核 2=出库审核 */
    private String auditType;

    /** 1采购入库 2销售退货 3调拨入库 4采购退货 5销售出库 6调拨出库 */
    private String bizType;

    /** 单据号（冗余，便于展示） */
    private String docNo;

    /** 源单据类型：purchase_in/sale_return/stock_transfer_in/purchase_return/sale_out/stock_transfer_out */
    private String docRefType;

    /** 源单据ID */
    private Long docRefId;

    /** 仓库ID */
    private Long warehouseId;

    /** 0未读 1已读 */
    private String isRead;

    /** 阅读时间 */
    private Date readTime;

    /** 消息创建时间（= 单据提交时间） */
    private Date createTime;

    public Long getMessageId() { return messageId; }
    public void setMessageId(Long messageId) { this.messageId = messageId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getAuditType() { return auditType; }
    public void setAuditType(String auditType) { this.auditType = auditType; }

    public String getBizType() { return bizType; }
    public void setBizType(String bizType) { this.bizType = bizType; }

    public String getDocNo() { return docNo; }
    public void setDocNo(String docNo) { this.docNo = docNo; }

    public String getDocRefType() { return docRefType; }
    public void setDocRefType(String docRefType) { this.docRefType = docRefType; }

    public Long getDocRefId() { return docRefId; }
    public void setDocRefId(Long docRefId) { this.docRefId = docRefId; }

    public Long getWarehouseId() { return warehouseId; }
    public void setWarehouseId(Long warehouseId) { this.warehouseId = warehouseId; }

    public String getIsRead() { return isRead; }
    public void setIsRead(String isRead) { this.isRead = isRead; }

    public Date getReadTime() { return readTime; }
    public void setReadTime(Date readTime) { this.readTime = readTime; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("messageId", getMessageId())
            .append("userId", getUserId())
            .append("auditType", getAuditType())
            .append("bizType", getBizType())
            .append("docNo", getDocNo())
            .append("docRefType", getDocRefType())
            .append("docRefId", getDocRefId())
            .append("warehouseId", getWarehouseId())
            .append("isRead", getIsRead())
            .append("readTime", getReadTime())
            .append("createTime", getCreateTime())
            .toString();
    }
}
