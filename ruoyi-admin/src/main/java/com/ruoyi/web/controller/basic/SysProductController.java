package com.ruoyi.web.controller.basic;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.domain.SysProduct;
import com.ruoyi.system.service.ISysProductService;

/**
 * 商品管理
 */
@RestController
@RequestMapping("/basic/product")
public class SysProductController extends BaseController
{
    @Autowired
    private ISysProductService productService;

    @PreAuthorize("@ss.hasPermi('basic:product:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysProduct product)
    {
        startPage();
        List<SysProduct> list = productService.selectProductList(product);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('basic:product:query')")
    @GetMapping("/{productId}")
    public AjaxResult getInfo(@PathVariable Long productId)
    {
        return success(productService.selectProductById(productId));
    }

    @PreAuthorize("@ss.hasPermi('basic:product:add')")
    @Log(title = "商品管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysProduct product)
    {
        productService.insertProduct(product);
        return success(product);
    }

    @PreAuthorize("@ss.hasPermi('basic:product:edit')")
    @Log(title = "商品管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysProduct product)
    {
        productService.updateProduct(product);
        return success(productService.selectProductById(product.getProductId()));
    }

    @PreAuthorize("@ss.hasPermi('basic:product:changeStatus')")
    @Log(title = "商品管理", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody SysProduct product)
    {
        return toAjax(productService.changeStatus(product));
    }

    @PreAuthorize("@ss.hasPermi('basic:product:import')")
    @Log(title = "商品管理", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file) throws Exception
    {
        ExcelUtil<SysProduct> util = new ExcelUtil<SysProduct>(SysProduct.class);
        List<SysProduct> list = util.importExcel(file.getInputStream());
        int count = productService.importProduct(list);
        return success("成功导入 " + count + " 条商品数据。");
    }

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<SysProduct> util = new ExcelUtil<SysProduct>(SysProduct.class);
        util.importTemplateExcel(response, "商品批量导入模板");
    }
}
