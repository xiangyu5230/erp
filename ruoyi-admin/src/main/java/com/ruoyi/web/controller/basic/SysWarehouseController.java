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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.domain.SysWarehouse;
import com.ruoyi.system.service.ISysWarehouseService;

/**
 * 仓库信息
 */
@RestController
@RequestMapping("/basic/warehouse")
public class SysWarehouseController extends BaseController
{
    @Autowired
    private ISysWarehouseService warehouseService;

    @PreAuthorize("@ss.hasPermi('basic:warehouse:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysWarehouse warehouse)
    {
        startPage();
        List<SysWarehouse> list = warehouseService.selectWarehouseList(warehouse);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('basic:warehouse:query')")
    @GetMapping("/{warehouseId}")
    public AjaxResult getInfo(@PathVariable Long warehouseId)
    {
        return success(warehouseService.selectWarehouseById(warehouseId));
    }

    /**
     * 仓库专员下拉：启用状态且未被其他仓库占用；修改时传入 excludeWarehouseId 保留当前占用者
     */
    @PreAuthorize("@ss.hasPermi('basic:warehouse:list')")
    @GetMapping("/keeperOptions")
    public AjaxResult keeperOptions(@RequestParam(required = false) Long excludeWarehouseId)
    {
        List<SysUser> users = warehouseService.selectKeeperOptions(excludeWarehouseId);
        return success(users);
    }

    @PreAuthorize("@ss.hasPermi('basic:warehouse:add')")
    @Log(title = "仓库信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysWarehouse warehouse)
    {
        warehouseService.insertWarehouse(warehouse);
        return success(warehouse);
    }

    @PreAuthorize("@ss.hasPermi('basic:warehouse:edit')")
    @Log(title = "仓库信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysWarehouse warehouse)
    {
        warehouseService.updateWarehouse(warehouse);
        return success(warehouseService.selectWarehouseById(warehouse.getWarehouseId()));
    }

    @PreAuthorize("@ss.hasPermi('basic:warehouse:changeStatus')")
    @Log(title = "仓库信息", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody SysWarehouse warehouse)
    {
        return toAjax(warehouseService.changeStatus(warehouse));
    }
}
