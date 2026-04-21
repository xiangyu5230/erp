package com.ruoyi.web.controller.basic;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.SysPurchaseIn;
import com.ruoyi.system.service.ISysPurchaseInService;

/**
 * 采购入库管理
 */
@RestController
@RequestMapping("/basic/purchasein")
public class SysPurchaseInController extends BaseController
{
    @Autowired
    private ISysPurchaseInService purchaseInService;

    @PreAuthorize("@ss.hasPermi('basic:purchasein:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysPurchaseIn query)
    {
        applyDataScope(query);
        startPage();
        List<SysPurchaseIn> list = purchaseInService.selectPurchaseInList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('basic:purchasein:query')")
    @GetMapping("/{inId}")
    public AjaxResult getInfo(@PathVariable Long inId)
    {
        SysPurchaseIn doc = purchaseInService.selectPurchaseInById(inId);
        ensureVisible(doc);
        return success(doc);
    }

    @PreAuthorize("@ss.hasPermi('basic:purchasein:add')")
    @Log(title = "采购入库", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysPurchaseIn purchaseIn)
    {
        purchaseInService.insertPurchaseIn(purchaseIn);
        return success(purchaseInService.selectPurchaseInById(purchaseIn.getInId()));
    }

    @PreAuthorize("@ss.hasPermi('basic:purchasein:edit')")
    @Log(title = "采购入库", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysPurchaseIn purchaseIn)
    {
        purchaseInService.updatePurchaseIn(purchaseIn);
        return success(purchaseInService.selectPurchaseInById(purchaseIn.getInId()));
    }

    @PreAuthorize("@ss.hasPermi('basic:purchasein:remove')")
    @Log(title = "采购入库", businessType = BusinessType.DELETE)
    @DeleteMapping("/{inId}")
    public AjaxResult remove(@PathVariable Long inId)
    {
        return toAjax(purchaseInService.deletePurchaseInById(inId));
    }

    @PreAuthorize("@ss.hasPermi('basic:purchasein:submit')")
    @Log(title = "采购入库-提交", businessType = BusinessType.UPDATE)
    @PutMapping("/submit/{inId}")
    public AjaxResult submit(@PathVariable Long inId)
    {
        return toAjax(purchaseInService.submit(inId));
    }

    @PreAuthorize("@ss.hasPermi('basic:purchasein:audit')")
    @Log(title = "采购入库-审核", businessType = BusinessType.UPDATE)
    @PutMapping("/audit")
    public AjaxResult audit(@RequestBody AuditRequest req)
    {
        if (req == null || req.getInId() == null || req.getApproved() == null) {
            return AjaxResult.error("参数缺失");
        }
        return toAjax(purchaseInService.audit(req.getInId(), req.getApproved(), req.getReason()));
    }

    // ---------- 辅助 ----------

    /** 非 viewAll 的用户，仅可查看本人发起的数据 */
    private void applyDataScope(SysPurchaseIn query) {
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:purchasein:viewAll")) {
            return;
        }
        query.setCreateBy(SecurityUtils.getUsername());
    }

    private void ensureVisible(SysPurchaseIn doc) {
        if (doc == null) return;
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:purchasein:viewAll")) return;
        if (!SecurityUtils.getUsername().equals(doc.getCreateBy())) {
            throw new com.ruoyi.common.exception.ServiceException("无权查看该采购入库单。");
        }
    }

    public static class AuditRequest {
        private Long inId;
        private Boolean approved;
        private String reason;
        public Long getInId() { return inId; }
        public void setInId(Long inId) { this.inId = inId; }
        public Boolean getApproved() { return approved; }
        public void setApproved(Boolean approved) { this.approved = approved; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}
