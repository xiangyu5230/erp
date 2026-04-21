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
import com.ruoyi.system.domain.SysSaleOut;
import com.ruoyi.system.domain.SysSaleOutItem;
import com.ruoyi.system.service.ISysSaleOutService;

/**
 * 销售出库管理
 */
@RestController
@RequestMapping("/basic/saleout")
public class SysSaleOutController extends BaseController
{
    @Autowired
    private ISysSaleOutService saleOutService;

    @PreAuthorize("@ss.hasPermi('basic:saleout:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysSaleOut query)
    {
        applyDataScope(query);
        startPage();
        List<SysSaleOut> list = saleOutService.selectSaleOutList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('basic:saleout:query')")
    @GetMapping("/{outId}")
    public AjaxResult getInfo(@PathVariable Long outId)
    {
        SysSaleOut doc = saleOutService.selectSaleOutById(outId);
        ensureVisible(doc);
        return success(doc);
    }

    /** 商品选择弹窗：返回给定仓库下可用库存 > 0 的启用商品 */
    @PreAuthorize("@ss.hasPermi('basic:saleout:query')")
    @GetMapping("/stock/products")
    public AjaxResult stockProducts(@RequestParam("warehouseId") Long warehouseId,
                                    @RequestParam(value = "keyword", required = false) String keyword,
                                    @RequestParam(value = "categoryId", required = false) Long categoryId,
                                    @RequestParam(value = "brandId", required = false) Long brandId,
                                    @RequestParam(value = "excludeOutId", required = false) Long excludeOutId)
    {
        List<SysSaleOutItem> rows = saleOutService.selectStockProducts(warehouseId, keyword, categoryId, brandId, excludeOutId);
        return success(rows);
    }

    @PreAuthorize("@ss.hasPermi('basic:saleout:add')")
    @Log(title = "销售出库", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysSaleOut saleOut)
    {
        saleOutService.insertSaleOut(saleOut);
        return success(saleOutService.selectSaleOutById(saleOut.getOutId()));
    }

    @PreAuthorize("@ss.hasPermi('basic:saleout:edit')")
    @Log(title = "销售出库", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysSaleOut saleOut)
    {
        saleOutService.updateSaleOut(saleOut);
        return success(saleOutService.selectSaleOutById(saleOut.getOutId()));
    }

    @PreAuthorize("@ss.hasPermi('basic:saleout:remove')")
    @Log(title = "销售出库", businessType = BusinessType.DELETE)
    @DeleteMapping("/{outId}")
    public AjaxResult remove(@PathVariable Long outId)
    {
        return toAjax(saleOutService.deleteSaleOutById(outId));
    }

    @PreAuthorize("@ss.hasPermi('basic:saleout:submit')")
    @Log(title = "销售出库-提交", businessType = BusinessType.UPDATE)
    @PutMapping("/submit/{outId}")
    public AjaxResult submit(@PathVariable Long outId)
    {
        return toAjax(saleOutService.submit(outId));
    }

    @PreAuthorize("@ss.hasPermi('basic:saleout:audit')")
    @Log(title = "销售出库-审核", businessType = BusinessType.UPDATE)
    @PutMapping("/audit")
    public AjaxResult audit(@RequestBody AuditRequest req)
    {
        if (req == null || req.getOutId() == null || req.getApproved() == null) {
            return AjaxResult.error("参数缺失");
        }
        return toAjax(saleOutService.audit(req.getOutId(), req.getApproved(), req.getReason()));
    }

    // ---------- 辅助 ----------

    /** 非 viewAll 的用户，仅可查看本人发起的数据 */
    private void applyDataScope(SysSaleOut query) {
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:saleout:viewAll")) {
            return;
        }
        query.setCreateBy(SecurityUtils.getUsername());
    }

    private void ensureVisible(SysSaleOut doc) {
        if (doc == null) return;
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:saleout:viewAll")) return;
        if (!SecurityUtils.getUsername().equals(doc.getCreateBy())) {
            throw new com.ruoyi.common.exception.ServiceException("无权查看该销售出库单。");
        }
    }

    public static class AuditRequest {
        private Long outId;
        private Boolean approved;
        private String reason;
        public Long getOutId() { return outId; }
        public void setOutId(Long outId) { this.outId = outId; }
        public Boolean getApproved() { return approved; }
        public void setApproved(Boolean approved) { this.approved = approved; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}
