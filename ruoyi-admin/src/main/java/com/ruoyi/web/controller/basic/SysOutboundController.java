package com.ruoyi.web.controller.basic;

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
import com.ruoyi.system.domain.SysOutbound;
import com.ruoyi.system.service.ISysOutboundService;

/**
 * 出库审核管理
 */
@RestController
@RequestMapping("/basic/outbound")
public class SysOutboundController extends BaseController
{
    @Autowired
    private ISysOutboundService outboundService;

    @PreAuthorize("@ss.hasPermi('basic:outbound:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysOutbound query)
    {
        applyDataScope(query);
        startPage();
        List<SysOutbound> list = outboundService.selectOutboundList(query);
        return getDataTable(list);
    }

    /** 登录用户的数据范围信息（供前端控制仓库输入框是否置灰） */
    @PreAuthorize("@ss.hasPermi('basic:outbound:list')")
    @GetMapping("/scope")
    public AjaxResult scope()
    {
        Map<String, Object> data = new HashMap<>();
        boolean viewAll = SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:outbound:viewAll");
        data.put("viewAll", viewAll);
        if (!viewAll) {
            data.put("warehouseId", outboundService.selectKeeperWarehouseId(SecurityUtils.getUserId()));
        }
        return success(data);
    }

    @PreAuthorize("@ss.hasPermi('basic:outbound:query')")
    @GetMapping("/{outboundId}")
    public AjaxResult getInfo(@PathVariable Long outboundId)
    {
        SysOutbound data = outboundService.selectOutboundById(outboundId);
        if (data == null) {
            throw new ServiceException("出库单据不存在。");
        }
        ensureVisibleDoc(data);
        return success(data);
    }

    @PreAuthorize("@ss.hasPermi('basic:outbound:audit')")
    @Log(title = "出库审核", businessType = BusinessType.UPDATE)
    @PutMapping("/audit")
    public AjaxResult audit(@RequestBody AuditRequest req)
    {
        if (req == null || req.getOutboundId() == null || req.getApproved() == null) {
            return AjaxResult.error("参数缺失");
        }
        SysOutbound doc = outboundService.selectOutboundById(req.getOutboundId());
        if (doc == null) {
            throw new ServiceException("出库单据不存在。");
        }
        ensureVisibleDoc(doc);
        return toAjax(outboundService.audit(req.getOutboundId(), req.getApproved(), req.getReason()));
    }

    // ---------- 辅助 ----------

    /** 列表数据级权限：仓库专员（无 viewAll）只能看见自己担任 keeper 的仓库的数据 */
    private void applyDataScope(SysOutbound query) {
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:outbound:viewAll")) {
            return;
        }
        Long whId = outboundService.selectKeeperWarehouseId(SecurityUtils.getUserId());
        query.setWarehouseId(whId != null ? whId : -1L);
    }

    /** 详情/审核前的可见性校验 */
    private void ensureVisibleDoc(SysOutbound doc) {
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:outbound:viewAll")) return;
        Long myWh = outboundService.selectKeeperWarehouseId(SecurityUtils.getUserId());
        if (myWh == null || doc.getWarehouseId() == null || !myWh.equals(doc.getWarehouseId())) {
            throw new ServiceException("无权查看该出库单据。");
        }
    }

    public static class AuditRequest {
        private Long outboundId;
        private Boolean approved;
        private String reason;
        public Long getOutboundId() { return outboundId; }
        public void setOutboundId(Long outboundId) { this.outboundId = outboundId; }
        public Boolean getApproved() { return approved; }
        public void setApproved(Boolean approved) { this.approved = approved; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}
