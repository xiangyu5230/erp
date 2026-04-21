package com.ruoyi.web.controller.stock;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.system.domain.SysStockDistribution;
import com.ruoyi.system.domain.SysStockWarehouseDetail;
import com.ruoyi.system.service.ISysStockService;

/**
 * 库存分布
 */
@RestController
@RequestMapping("/stock/distribution")
public class SysStockController extends BaseController
{
    @Autowired
    private ISysStockService stockService;

    /** 商品维度列表 */
    @PreAuthorize("@ss.hasPermi('stock:distribution:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysStockDistribution query)
    {
        startPage();
        List<SysStockDistribution> list = stockService.selectStockProductList(query);
        return getDataTable(list);
    }

    /** 某商品在各仓库的实际/可用库存明细 */
    @PreAuthorize("@ss.hasPermi('stock:distribution:query')")
    @GetMapping("/warehouse/{productId}")
    public AjaxResult listWarehouseStock(@PathVariable Long productId)
    {
        List<SysStockWarehouseDetail> list = stockService.selectWarehouseStockByProduct(productId);
        return success(list);
    }

    /** 查询条件下拉项：列表中存在数据所对应的分类/品牌 */
    @PreAuthorize("@ss.hasPermi('stock:distribution:list')")
    @GetMapping("/filterOptions")
    public AjaxResult filterOptions()
    {
        return success(stockService.selectFilterOptions());
    }
}
