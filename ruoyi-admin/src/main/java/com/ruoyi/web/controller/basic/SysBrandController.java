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
import com.ruoyi.system.domain.SysBrand;
import com.ruoyi.system.service.ISysBrandService;

/**
 * 商品品牌
 */
@RestController
@RequestMapping("/basic/brand")
public class SysBrandController extends BaseController
{
    @Autowired
    private ISysBrandService brandService;

    @PreAuthorize("@ss.hasPermi('basic:brand:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysBrand brand)
    {
        startPage();
        List<SysBrand> list = brandService.selectBrandList(brand);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('basic:brand:query')")
    @GetMapping("/{brandId}")
    public AjaxResult getInfo(@PathVariable Long brandId)
    {
        return success(brandService.selectBrandById(brandId));
    }

    @PreAuthorize("@ss.hasPermi('basic:brand:add')")
    @Log(title = "商品品牌", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysBrand brand)
    {
        return toAjax(brandService.insertBrand(brand));
    }

    @PreAuthorize("@ss.hasPermi('basic:brand:edit')")
    @Log(title = "商品品牌", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysBrand brand)
    {
        return toAjax(brandService.updateBrand(brand));
    }

    @PreAuthorize("@ss.hasPermi('basic:brand:changeStatus')")
    @Log(title = "商品品牌", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody SysBrand brand)
    {
        return toAjax(brandService.changeStatus(brand));
    }
}
