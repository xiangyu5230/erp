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
import com.ruoyi.system.domain.SysStockTransfer;
import com.ruoyi.system.domain.SysStockTransferItem;
import com.ruoyi.system.service.ISysStockTransferService;

/**
 * 库存调拨管理
 */
@RestController
@RequestMapping("/basic/stocktransfer")
public class SysStockTransferController extends BaseController
{
    @Autowired
    private ISysStockTransferService stockTransferService;

    @PreAuthorize("@ss.hasPermi('basic:stocktransfer:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysStockTransfer query)
    {
        applyDataScope(query);
        startPage();
        List<SysStockTransfer> list = stockTransferService.selectStockTransferList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('basic:stocktransfer:query')")
    @GetMapping("/{transferId}")
    public AjaxResult getInfo(@PathVariable Long transferId)
    {
        SysStockTransfer doc = stockTransferService.selectStockTransferById(transferId);
        ensureVisible(doc);
        return success(doc);
    }

    /** 按调出仓库列出可用库存 > 0 的商品（新增/修改弹窗的商品选择） */
    @PreAuthorize("@ss.hasPermi('basic:stocktransfer:query')")
    @GetMapping("/stockProducts")
    public AjaxResult listStockProducts(@RequestParam("warehouseId") Long warehouseId,
                                        @RequestParam(value = "excludeTransferId", required = false) Long excludeTransferId,
                                        @RequestParam(value = "productKeyword", required = false) String productKeyword,
                                        @RequestParam(value = "categoryName", required = false) String categoryName,
                                        @RequestParam(value = "brandName", required = false) String brandName)
    {
        List<SysStockTransferItem> rows = stockTransferService.listStockProducts(
                warehouseId, excludeTransferId, productKeyword, categoryName, brandName);
        return success(rows);
    }

    @PreAuthorize("@ss.hasPermi('basic:stocktransfer:add')")
    @Log(title = "库存调拨", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysStockTransfer stockTransfer)
    {
        stockTransferService.insertStockTransfer(stockTransfer);
        return success(stockTransferService.selectStockTransferById(stockTransfer.getTransferId()));
    }

    @PreAuthorize("@ss.hasPermi('basic:stocktransfer:edit')")
    @Log(title = "库存调拨", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysStockTransfer stockTransfer)
    {
        stockTransferService.updateStockTransfer(stockTransfer);
        return success(stockTransferService.selectStockTransferById(stockTransfer.getTransferId()));
    }

    @PreAuthorize("@ss.hasPermi('basic:stocktransfer:remove')")
    @Log(title = "库存调拨", businessType = BusinessType.DELETE)
    @DeleteMapping("/{transferId}")
    public AjaxResult remove(@PathVariable Long transferId)
    {
        return toAjax(stockTransferService.deleteStockTransferById(transferId));
    }

    @PreAuthorize("@ss.hasPermi('basic:stocktransfer:submit')")
    @Log(title = "库存调拨-提交", businessType = BusinessType.UPDATE)
    @PutMapping("/submit/{transferId}")
    public AjaxResult submit(@PathVariable Long transferId)
    {
        return toAjax(stockTransferService.submit(transferId));
    }

    @PreAuthorize("@ss.hasPermi('basic:stocktransfer:audit')")
    @Log(title = "库存调拨-审核", businessType = BusinessType.UPDATE)
    @PutMapping("/audit")
    public AjaxResult audit(@RequestBody AuditRequest req)
    {
        if (req == null || req.getTransferId() == null || req.getApproved() == null) {
            return AjaxResult.error("参数缺失");
        }
        return toAjax(stockTransferService.audit(req.getTransferId(), req.getApproved(), req.getReason()));
    }

    // ---------- 辅助 ----------

    /** 非 viewAll 的用户，仅可查看本人发起的数据 */
    private void applyDataScope(SysStockTransfer query) {
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:stocktransfer:viewAll")) {
            return;
        }
        query.setCreateBy(SecurityUtils.getUsername());
    }

    private void ensureVisible(SysStockTransfer doc) {
        if (doc == null) return;
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:stocktransfer:viewAll")) return;
        if (!SecurityUtils.getUsername().equals(doc.getCreateBy())) {
            throw new com.ruoyi.common.exception.ServiceException("无权查看该库存调拨单。");
        }
    }

    public static class AuditRequest {
        private Long transferId;
        private Boolean approved;
        private String reason;
        public Long getTransferId() { return transferId; }
        public void setTransferId(Long transferId) { this.transferId = transferId; }
        public Boolean getApproved() { return approved; }
        public void setApproved(Boolean approved) { this.approved = approved; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}
