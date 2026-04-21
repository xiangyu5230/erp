package com.ruoyi.web.controller.basic;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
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
import com.ruoyi.system.domain.SysSupplier;
import com.ruoyi.system.service.ISysSupplierService;

/**
 * 供应商信息
 */
@RestController
@RequestMapping("/basic/supplier")
public class SysSupplierController extends BaseController
{
    @Autowired
    private ISysSupplierService supplierService;

    @PreAuthorize("@ss.hasPermi('basic:supplier:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysSupplier supplier)
    {
        startPage();
        List<SysSupplier> list = supplierService.selectSupplierList(supplier);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('basic:supplier:query')")
    @GetMapping("/{supplierId}")
    public AjaxResult getInfo(@PathVariable Long supplierId)
    {
        return success(supplierService.selectSupplierById(supplierId));
    }

    @PreAuthorize("@ss.hasPermi('basic:supplier:add')")
    @Log(title = "供应商信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysSupplier supplier)
    {
        supplierService.insertSupplier(supplier);
        return success(supplier);
    }

    @PreAuthorize("@ss.hasPermi('basic:supplier:edit')")
    @Log(title = "供应商信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysSupplier supplier)
    {
        supplierService.updateSupplier(supplier);
        return success(supplierService.selectSupplierById(supplier.getSupplierId()));
    }

    @PreAuthorize("@ss.hasPermi('basic:supplier:changeStatus')")
    @Log(title = "供应商信息", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody SysSupplier supplier)
    {
        return toAjax(supplierService.changeStatus(supplier));
    }
}
