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
import com.ruoyi.system.domain.SysSaleReturn;
import com.ruoyi.system.service.ISysSaleReturnService;

/**
 * 销售退货管理
 */
@RestController
@RequestMapping("/basic/salereturn")
public class SysSaleReturnController extends BaseController
{
    @Autowired
    private ISysSaleReturnService saleReturnService;

    @PreAuthorize("@ss.hasPermi('basic:salereturn:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysSaleReturn query)
    {
        applyDataScope(query);
        startPage();
        List<SysSaleReturn> list = saleReturnService.selectSaleReturnList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('basic:salereturn:query')")
    @GetMapping("/{returnId}")
    public AjaxResult getInfo(@PathVariable Long returnId)
    {
        SysSaleReturn doc = saleReturnService.selectSaleReturnById(returnId);
        ensureVisible(doc);
        return success(doc);
    }

    /** 根据关联销售出库单号反查可用于发起销售退货的快照（含可退商品列表） */
    @PreAuthorize("@ss.hasPermi('basic:salereturn:query')")
    @GetMapping("/outbound")
    public AjaxResult findOutbound(@RequestParam("outNo") String outNo,
                                   @RequestParam(value = "excludeReturnId", required = false) Long excludeReturnId)
    {
        return success(saleReturnService.findOutboundForReturn(outNo, excludeReturnId));
    }

    @PreAuthorize("@ss.hasPermi('basic:salereturn:add')")
    @Log(title = "销售退货", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysSaleReturn saleReturn)
    {
        saleReturnService.insertSaleReturn(saleReturn);
        return success(saleReturnService.selectSaleReturnById(saleReturn.getReturnId()));
    }

    @PreAuthorize("@ss.hasPermi('basic:salereturn:edit')")
    @Log(title = "销售退货", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysSaleReturn saleReturn)
    {
        saleReturnService.updateSaleReturn(saleReturn);
        return success(saleReturnService.selectSaleReturnById(saleReturn.getReturnId()));
    }

    @PreAuthorize("@ss.hasPermi('basic:salereturn:remove')")
    @Log(title = "销售退货", businessType = BusinessType.DELETE)
    @DeleteMapping("/{returnId}")
    public AjaxResult remove(@PathVariable Long returnId)
    {
        return toAjax(saleReturnService.deleteSaleReturnById(returnId));
    }

    @PreAuthorize("@ss.hasPermi('basic:salereturn:submit')")
    @Log(title = "销售退货-提交", businessType = BusinessType.UPDATE)
    @PutMapping("/submit/{returnId}")
    public AjaxResult submit(@PathVariable Long returnId)
    {
        return toAjax(saleReturnService.submit(returnId));
    }

    @PreAuthorize("@ss.hasPermi('basic:salereturn:audit')")
    @Log(title = "销售退货-审核", businessType = BusinessType.UPDATE)
    @PutMapping("/audit")
    public AjaxResult audit(@RequestBody AuditRequest req)
    {
        if (req == null || req.getReturnId() == null || req.getApproved() == null) {
            return AjaxResult.error("参数缺失");
        }
        return toAjax(saleReturnService.audit(req.getReturnId(), req.getApproved(), req.getReason()));
    }

    // ---------- 辅助 ----------

    /** 非 viewAll 的用户，仅可查看本人发起的数据 */
    private void applyDataScope(SysSaleReturn query) {
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:salereturn:viewAll")) {
            return;
        }
        query.setCreateBy(SecurityUtils.getUsername());
    }

    private void ensureVisible(SysSaleReturn doc) {
        if (doc == null) return;
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:salereturn:viewAll")) return;
        if (!SecurityUtils.getUsername().equals(doc.getCreateBy())) {
            throw new com.ruoyi.common.exception.ServiceException("无权查看该销售退货单。");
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
