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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.SysPurchaseReturn;
import com.ruoyi.system.service.ISysPurchaseReturnService;

/**
 * 采购退货管理
 */
@RestController
@RequestMapping("/basic/purchasereturn")
public class SysPurchaseReturnController extends BaseController
{
    @Autowired
    private ISysPurchaseReturnService purchaseReturnService;

    @PreAuthorize("@ss.hasPermi('basic:purchasereturn:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysPurchaseReturn query)
    {
        applyDataScope(query);
        startPage();
        List<SysPurchaseReturn> list = purchaseReturnService.selectPurchaseReturnList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('basic:purchasereturn:query')")
    @GetMapping("/{returnId}")
    public AjaxResult getInfo(@PathVariable Long returnId)
    {
        SysPurchaseReturn doc = purchaseReturnService.selectPurchaseReturnById(returnId);
        ensureVisible(doc);
        return success(doc);
    }

    /** 根据关联采购入库单号反查可用于发起采购退货的快照（含可退商品列表） */
    @PreAuthorize("@ss.hasPermi('basic:purchasereturn:query')")
    @GetMapping("/inbound")
    public AjaxResult findInbound(@RequestParam("inNo") String inNo,
                                  @RequestParam(value = "excludeReturnId", required = false) Long excludeReturnId)
    {
        return success(purchaseReturnService.findInboundForReturn(inNo, excludeReturnId));
    }

    @PreAuthorize("@ss.hasPermi('basic:purchasereturn:add')")
    @Log(title = "采购退货", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysPurchaseReturn purchaseReturn)
    {
        purchaseReturnService.insertPurchaseReturn(purchaseReturn);
        return success(purchaseReturnService.selectPurchaseReturnById(purchaseReturn.getReturnId()));
    }

    @PreAuthorize("@ss.hasPermi('basic:purchasereturn:edit')")
    @Log(title = "采购退货", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysPurchaseReturn purchaseReturn)
    {
        purchaseReturnService.updatePurchaseReturn(purchaseReturn);
        return success(purchaseReturnService.selectPurchaseReturnById(purchaseReturn.getReturnId()));
    }

    @PreAuthorize("@ss.hasPermi('basic:purchasereturn:remove')")
    @Log(title = "采购退货", businessType = BusinessType.DELETE)
    @DeleteMapping("/{returnId}")
    public AjaxResult remove(@PathVariable Long returnId)
    {
        return toAjax(purchaseReturnService.deletePurchaseReturnById(returnId));
    }

    @PreAuthorize("@ss.hasPermi('basic:purchasereturn:submit')")
    @Log(title = "采购退货-提交", businessType = BusinessType.UPDATE)
    @PutMapping("/submit/{returnId}")
    public AjaxResult submit(@PathVariable Long returnId)
    {
        return toAjax(purchaseReturnService.submit(returnId));
    }

    @PreAuthorize("@ss.hasPermi('basic:purchasereturn:audit')")
    @Log(title = "采购退货-审核", businessType = BusinessType.UPDATE)
    @PutMapping("/audit")
    public AjaxResult audit(@RequestBody AuditRequest req)
    {
        if (req == null || req.getReturnId() == null || req.getApproved() == null) {
            return AjaxResult.error("参数缺失");
        }
        return toAjax(purchaseReturnService.audit(req.getReturnId(), req.getApproved(), req.getReason()));
    }

    // ---------- 辅助 ----------

    /** 非 viewAll 的用户，仅可查看本人发起的数据 */
    private void applyDataScope(SysPurchaseReturn query) {
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:purchasereturn:viewAll")) {
            return;
        }
        query.setCreateBy(SecurityUtils.getUsername());
    }

    private void ensureVisible(SysPurchaseReturn doc) {
        if (doc == null) return;
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:purchasereturn:viewAll")) return;
        if (!SecurityUtils.getUsername().equals(doc.getCreateBy())) {
            throw new com.ruoyi.common.exception.ServiceException("无权查看该采购退货单。");
        }
    }

    public static class AuditRequest {
        private Long returnId;
        private Boolean approved;
        private String reason;
        public Long getReturnId() { return returnId; }
        public void setReturnId(Long returnId) { this.returnId = returnId; }
        public Boolean getApproved() { return approved; }
        public void setApproved(Boolean approved) { this.approved = approved; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}
