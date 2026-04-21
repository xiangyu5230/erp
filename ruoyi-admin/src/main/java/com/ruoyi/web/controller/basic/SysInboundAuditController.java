package com.ruoyi.web.controller.basic;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.SysInboundAudit;
import com.ruoyi.system.service.ISysInboundAuditService;

/**
 * 入库审核管理
 */
@RestController
@RequestMapping("/basic/inboundaudit")
public class SysInboundAuditController extends BaseController
{
    @Autowired
    private ISysInboundAuditService inboundAuditService;

    @PreAuthorize("@ss.hasPermi('basic:inboundaudit:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysInboundAudit query)
    {
        applyDataScope(query);
        startPage();
        List<SysInboundAudit> list = inboundAuditService.selectInboundAuditList(query);
        return getDataTable(list);
    }

    /** 登录用户的数据范围信息（供前端控制仓库输入框是否置灰） */
    @PreAuthorize("@ss.hasPermi('basic:inboundaudit:list')")
    @GetMapping("/scope")
    public AjaxResult scope()
    {
        Map<String, Object> data = new HashMap<>();
        boolean viewAll = SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:inboundaudit:viewAll");
        data.put("viewAll", viewAll);
        if (!viewAll) {
            data.put("warehouseId", inboundAuditService.selectKeeperWarehouseId(SecurityUtils.getUserId()));
        }
        return success(data);
    }

    @PreAuthorize("@ss.hasPermi('basic:inboundaudit:query')")
    @GetMapping("/{bizType}/{docId}")
    public AjaxResult getInfo(@PathVariable String bizType, @PathVariable Long docId)
    {
        Object data = inboundAuditService.selectDetail(bizType, docId);
        if (data == null) {
            throw new ServiceException("入库单据不存在。");
        }
        ensureVisibleDoc(data);
        return success(data);
    }

    @PreAuthorize("@ss.hasPermi('basic:inboundaudit:audit')")
    @Log(title = "入库审核", businessType = BusinessType.UPDATE)
    @PutMapping("/audit")
    public AjaxResult audit(@RequestBody AuditRequest req)
    {
        if (req == null || req.getBizType() == null || req.getDocId() == null || req.getApproved() == null) {
            return AjaxResult.error("参数缺失");
        }
        Object doc = inboundAuditService.selectDetail(req.getBizType(), req.getDocId());
        if (doc == null) {
            throw new ServiceException("入库单据不存在。");
        }
        ensureVisibleDoc(doc);
        return toAjax(inboundAuditService.audit(req.getBizType(), req.getDocId(), req.getApproved(), req.getReason()));
    }

    // ---------- 辅助 ----------

    /** 列表数据级权限：仓库专员（无 viewAll）只能看见自己担任 keeper 的仓库的数据 */
    private void applyDataScope(SysInboundAudit query) {
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:inboundaudit:viewAll")) {
            return;
        }
        Long whId = inboundAuditService.selectKeeperWarehouseId(SecurityUtils.getUserId());
        query.setWarehouseId(whId != null ? whId : -1L);
    }

    /** 详情/审核前的可见性校验：基于加载出来的单据对象反射取 warehouseId */
    private void ensureVisibleDoc(Object doc) {
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:inboundaudit:viewAll")) return;
        Long myWh = inboundAuditService.selectKeeperWarehouseId(SecurityUtils.getUserId());
        if (myWh == null) {
            throw new ServiceException("无权查看该入库单据。");
        }
        Long docWh = null;
        try {
            Method m = doc.getClass().getMethod("getWarehouseId");
            Object v = m.invoke(doc);
            if (v instanceof Long) docWh = (Long) v;
        } catch (ReflectiveOperationException ignore) {}
        if (docWh == null || !myWh.equals(docWh)) {
            throw new ServiceException("无权查看该入库单据。");
        }
    }

    public static class AuditRequest {
        private String bizType;
        private Long docId;
        private Boolean approved;
        private String reason;
        public String getBizType() { return bizType; }
        public void setBizType(String bizType) { this.bizType = bizType; }
        public Long getDocId() { return docId; }
        public void setDocId(Long docId) { this.docId = docId; }
        public Boolean getApproved() { return approved; }
        public void setApproved(Boolean approved) { this.approved = approved; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}
