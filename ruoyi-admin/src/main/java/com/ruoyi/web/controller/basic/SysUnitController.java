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
import com.ruoyi.system.domain.SysUnit;
import com.ruoyi.system.service.ISysUnitService;

/**
 * 商品单位
 */
@RestController
@RequestMapping("/basic/unit")
public class SysUnitController extends BaseController
{
    @Autowired
    private ISysUnitService unitService;

    @PreAuthorize("@ss.hasPermi('basic:unit:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysUnit unit)
    {
        startPage();
        List<SysUnit> list = unitService.selectUnitList(unit);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('basic:unit:query')")
    @GetMapping("/{unitId}")
    public AjaxResult getInfo(@PathVariable Long unitId)
    {
        return success(unitService.selectUnitById(unitId));
    }

    @PreAuthorize("@ss.hasPermi('basic:unit:add')")
    @Log(title = "商品单位", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysUnit unit)
    {
        return toAjax(unitService.insertUnit(unit));
    }

    @PreAuthorize("@ss.hasPermi('basic:unit:edit')")
    @Log(title = "商品单位", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysUnit unit)
    {
        return toAjax(unitService.updateUnit(unit));
    }

    @PreAuthorize("@ss.hasPermi('basic:unit:changeStatus')")
    @Log(title = "商品单位", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody SysUnit unit)
    {
        return toAjax(unitService.changeStatus(unit));
    }
}
